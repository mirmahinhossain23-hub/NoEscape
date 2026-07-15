package com.example

import android.app.Application
import com.example.core.database.AppDatabase
import com.example.data.repository.AppBlockRepositoryImpl
import com.example.data.repository.FocusRepositoryImpl
import com.example.data.repository.GuardianRepositoryImpl
import com.example.data.repository.WebsiteBlockRepositoryImpl
import com.example.domain.repository.AppBlockRepository
import com.example.domain.repository.FocusRepository
import com.example.domain.repository.GuardianRepository
import com.example.domain.repository.WebsiteBlockRepository

import com.example.data.repository.AuthRepositoryImpl
import com.example.domain.repository.AuthRepository

/**
 * Custom Application class for No Escape.
 * Performs initialization of local Room database and repositories for simple, high-performance constructor injection.
 */
class NoEscapeApplication : Application() {

    // Database instance initialized lazily
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    // Repository instances using simple constructor injection
    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(this)
    }

    val focusRepository: FocusRepository by lazy {
        FocusRepositoryImpl(database.focusSessionDao())
    }

    val appBlockRepository: AppBlockRepository by lazy {
        AppBlockRepositoryImpl(database.blockedAppDao())
    }

    val websiteBlockRepository: WebsiteBlockRepository by lazy {
        WebsiteBlockRepositoryImpl(database.blockedWebsiteDao())
    }

    val guardianRepository: GuardianRepository by lazy {
        GuardianRepositoryImpl(database.guardianRequestDao())
    }

    override fun onCreate() {
        super.onCreate()
    }
}
