package com.example.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.util.SecurityUtils
import com.example.domain.model.BlockedApp
import com.example.domain.model.BlockedWebsite
import com.example.domain.model.FocusSession
import com.example.domain.model.GuardianRequest
import com.example.domain.repository.AppBlockRepository
import com.example.domain.repository.FocusRepository
import com.example.domain.repository.GuardianRepository
import com.example.domain.repository.WebsiteBlockRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class DashboardViewModel(
    private val focusRepository: FocusRepository,
    private val appBlockRepository: AppBlockRepository,
    private val websiteBlockRepository: WebsiteBlockRepository,
    private val guardianRepository: GuardianRepository
) : ViewModel() {

    // 1. Focus State
    val allFocusSessions = focusRepository.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSession = MutableStateFlow<FocusSession?>(null)
    val activeSession: StateFlow<FocusSession?> = _activeSession.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private var timerJob: Job? = null

    // 2. Blocked Apps State
    val allBlockedApps = appBlockRepository.getAllBlockedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Blocked Websites State
    val allBlockedWebsites = websiteBlockRepository.getAllBlockedWebsites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _adultContentShieldActive = MutableStateFlow(true)
    val adultContentShieldActive: StateFlow<Boolean> = _adultContentShieldActive.asStateFlow()

    // 4. Guardian Requests State
    val guardianRequests = guardianRepository.getAllRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _guardianBypassStatus = MutableSharedFlow<Pair<Boolean, String>>()
    val guardianBypassStatus = _guardianBypassStatus.asSharedFlow()

    init {
        // Find any unfinished session on start and resume ticker
        viewModelScope.launch {
            allFocusSessions.collectLatest { sessions ->
                val unfinished = sessions.find { !it.completed && it.endTime > System.currentTimeMillis() }
                if (unfinished != null && _activeSession.value == null) {
                    _activeSession.value = unfinished
                    startTimerTicker(unfinished)
                }
            }
        }
        
        // Auto-populate some default blocked apps if list is empty to provide immediate user guidance
        viewModelScope.launch {
            allBlockedApps.collectLatest { list ->
                if (list.isEmpty()) {
                    val defaults = listOf(
                        BlockedApp("com.instagram.android", "Instagram", true, "Social"),
                        BlockedApp("com.zhiliaoapp.musically", "TikTok", true, "Social"),
                        BlockedApp("com.google.android.youtube", "YouTube", true, "Entertainment"),
                        BlockedApp("com.twitter.android", "Twitter", true, "Social")
                    )
                    appBlockRepository.saveApps(defaults)
                }
            }
        }
    }

    fun startFocusSession(minutes: Int, type: String, notes: String) {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val startTime = System.currentTimeMillis()
            val endTime = startTime + (minutes * 60 * 1000)
            val session = FocusSession(
                id = id,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = minutes,
                completed = false,
                type = type,
                notes = notes
            )
            focusRepository.saveSession(session)
            _activeSession.value = session
            startTimerTicker(session)
        }
    }

    fun stopActiveSession(completed: Boolean) {
        timerJob?.cancel()
        val session = _activeSession.value ?: return
        viewModelScope.launch {
            val updated = session.copy(
                endTime = System.currentTimeMillis(),
                completed = completed
            )
            focusRepository.updateSession(updated)
            _activeSession.value = null
            _remainingSeconds.value = 0L
        }
    }

    private fun startTimerTicker(session: FocusSession) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val current = System.currentTimeMillis()
                val remaining = (session.endTime - current) / 1000
                if (remaining <= 0) {
                    _remainingSeconds.value = 0
                    stopActiveSession(completed = true)
                    break
                } else {
                    _remainingSeconds.value = remaining
                }
                delay(1000)
            }
        }
    }

    // Blocked App actions
    fun addBlockedApp(packageName: String, appName: String, category: String) {
        viewModelScope.launch {
            val app = BlockedApp(packageName, appName, true, category)
            appBlockRepository.saveApp(app)
        }
    }

    fun toggleBlockedApp(packageName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            appBlockRepository.setBlockedStatus(packageName, isBlocked)
        }
    }

    fun removeBlockedApp(app: BlockedApp) {
        viewModelScope.launch {
            appBlockRepository.removeApp(app)
        }
    }

    // Blocked Website actions
    fun addBlockedWebsite(domain: String, isAdult: Boolean) {
        viewModelScope.launch {
            val website = BlockedWebsite(
                domain = domain,
                isAdult = isAdult,
                isCustomBlocked = true,
                dateAdded = System.currentTimeMillis()
            )
            websiteBlockRepository.saveWebsite(website)
        }
    }

    fun removeBlockedWebsite(website: BlockedWebsite) {
        viewModelScope.launch {
            websiteBlockRepository.removeWebsite(website)
        }
    }

    fun toggleAdultContentShield(active: Boolean) {
        _adultContentShieldActive.value = active
    }

    // Guardian Actions
    fun requestBypass(reason: String, requestedApp: String, durationMinutes: Int, userId: String) {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val timestamp = System.currentTimeMillis()
            val deviceId = "DEVICE-DEMO-2026"
            val token = SecurityUtils.generateBypassToken(
                userId = userId,
                deviceId = deviceId,
                targetApp = requestedApp,
                durationMinutes = durationMinutes,
                timestamp = timestamp
            )
            val request = GuardianRequest(
                id = id,
                timestamp = timestamp,
                reason = reason,
                requestedApp = requestedApp,
                durationMinutes = durationMinutes,
                token = token,
                status = "PENDING",
                deviceId = deviceId,
                userId = userId
            )
            guardianRepository.createRequest(request)
        }
    }

    fun verifyBypassToken(token: String, requestedApp: String) {
        viewModelScope.launch {
            val success = guardianRepository.verifyAndApplyBypassToken(token, requestedApp)
            if (success) {
                appBlockRepository.setBlockedStatus(requestedApp, false)
                _guardianBypassStatus.emit(Pair(true, "Token applied successfully! App block has been temporarily bypassed."))
            } else {
                _guardianBypassStatus.emit(Pair(false, "Invalid, expired, or non-matching bypass token."))
            }
        }
    }

    companion object {
        fun provideFactory(
            focusRepository: FocusRepository,
            appBlockRepository: AppBlockRepository,
            websiteBlockRepository: WebsiteBlockRepository,
            guardianRepository: GuardianRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(
                    focusRepository,
                    appBlockRepository,
                    websiteBlockRepository,
                    guardianRepository
                ) as T
            }
        }
    }
}
