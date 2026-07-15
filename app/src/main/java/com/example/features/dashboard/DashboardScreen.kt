package com.example.features.dashboard

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BlockedApp
import com.example.domain.model.BlockedWebsite
import com.example.domain.model.FocusSession
import com.example.domain.model.GuardianRequest
import com.example.domain.model.User
import com.example.features.auth.AuthViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: User,
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Live state bindings from ViewModel
    val activeSession by dashboardViewModel.activeSession.collectAsState()
    val remainingSeconds by dashboardViewModel.remainingSeconds.collectAsState()
    val allBlockedApps by dashboardViewModel.allBlockedApps.collectAsState()
    val allBlockedWebsites by dashboardViewModel.allBlockedWebsites.collectAsState()
    val adultContentShieldActive by dashboardViewModel.adultContentShieldActive.collectAsState()
    val guardianRequests by dashboardViewModel.guardianRequests.collectAsState()

    // 4 Workstation Tabs
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("FOCUS SHIELD", "APP BLOCKS", "WEB FILTER", "GUARDIAN")

    // Listen for bypass status emissions
    LaunchedEffect(key1 = dashboardViewModel) {
        dashboardViewModel.guardianBypassStatus.collectLatest { (success, message) ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Long,
                withDismissAction = true
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF09090B), // Deep Cosmic Obsidian
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top atmospheric cyber gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF06B6D4).copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                // 1. Cyber-secure Top Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NO ESCAPE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 3.sp
                            ),
                            color = Color(0xFF06B6D4)
                        )
                        Text(
                            text = "HIGH INTEGRITY CORE GUARD ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.sp
                            ),
                            color = Color(0xFF10B981) // Secure Green Accent
                        )
                    }

                    // Profile avatar badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF18181B))
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (user.displayName ?: user.email).take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // 2. High-integrity Workstation Navigation Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF06B6D4),
                            height = 3.dp
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                        letterSpacing = 1.sp
                                    )
                                )
                            },
                            selectedContentColor = Color(0xFF06B6D4),
                            unselectedContentColor = Color(0xFF71717A)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Render Tab workstation views
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        0 -> FocusTimerView(
                            activeSession = activeSession,
                            remainingSeconds = remainingSeconds,
                            onStartSession = { minutes, type, notes ->
                                dashboardViewModel.startFocusSession(minutes, type, notes)
                            },
                            onStopSession = { completed ->
                                dashboardViewModel.stopActiveSession(completed)
                            }
                        )
                        1 -> AppBlocksView(
                            blockedApps = allBlockedApps,
                            onAddApp = { packageName, appName, category ->
                                dashboardViewModel.addBlockedApp(packageName, appName, category)
                            },
                            onToggleApp = { packageName, isBlocked ->
                                dashboardViewModel.toggleBlockedApp(packageName, isBlocked)
                            },
                            onRemoveApp = { app ->
                                dashboardViewModel.removeBlockedApp(app)
                            }
                        )
                        2 -> WebFilterView(
                            blockedWebsites = allBlockedWebsites,
                            shieldActive = adultContentShieldActive,
                            onAddWebsite = { domain, isAdult ->
                                dashboardViewModel.addBlockedWebsite(domain, isAdult)
                            },
                            onRemoveWebsite = { website ->
                                dashboardViewModel.removeBlockedWebsite(website)
                            },
                            onToggleShield = { active ->
                                dashboardViewModel.toggleAdultContentShield(active)
                            }
                        )
                        3 -> GuardianGateView(
                            guardianRequests = guardianRequests,
                            user = user,
                            onSendRequest = { reason, appPackage, duration ->
                                dashboardViewModel.requestBypass(reason, appPackage, duration, user.uid)
                            },
                            onVerifyToken = { token, appPackage ->
                                dashboardViewModel.verifyBypassToken(token, appPackage)
                            }
                        )
                    }
                }

                // 4. Secure Gateway Connection Footer
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF10B981), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Authenticated as ${user.email.substringBefore("@")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA1A1AA)
                            )
                        }

                        IconButton(
                            onClick = {
                                authViewModel.signOut()
                                onSignOut()
                            },
                            modifier = Modifier.size(24.dp).testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Sign Out",
                                tint = Color(0xFFEF4444)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 0: FOCUS TIMER SHIELD VIEW
// ==========================================
@Composable
fun FocusTimerView(
    activeSession: FocusSession?,
    remainingSeconds: Long,
    onStartSession: (Int, String, String) -> Unit,
    onStopSession: (Boolean) -> Unit
) {
    if (activeSession != null) {
        // Render Active Session Ticker
        val totalSeconds = activeSession.durationMinutes * 60
        val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
        val animatedProgress by animateFloatAsState(targetValue = progress, label = "timer_progress")

        val minText = "%02d".format(remainingSeconds / 60)
        val secText = "%02d".format(remainingSeconds % 60)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(220.dp)
            ) {
                // Ambient cyan pulse backglow
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .background(Color(0xFF06B6D4).copy(alpha = 0.03f), CircleShape)
                )

                // Outer progress dial
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    color = Color(0xFF06B6D4),
                    strokeWidth = 6.dp,
                    modifier = Modifier.size(200.dp),
                    trackColor = Color(0xFF27272A)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$minText:$secText",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeSession.type.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = Color(0xFF06B6D4),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "FORTRESS MODE ACTIVE",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "All configured apps and adult services are strictly locked. No bypass permitted without a verified guardian signature token.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA1A1AA),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Stop button (acts as local override or self-regulation checkpoint)
            Button(
                onClick = { onStopSession(false) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFEF4444)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("stop_session_button")
            ) {
                Text(
                    text = "FORCE DISMANTLE GUARD",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    } else {
        // Render Create Session Form
        var duration by remember { mutableFloatStateOf(30f) }
        var type by remember { mutableStateOf("Deep Work") }
        var notes by remember { mutableStateOf("") }

        val categories = listOf("Deep Work", "Coding", "Study", "Meditation")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Configure Shield Command",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Duration Slider
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Session Duration",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${duration.toInt()} Minutes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF06B6D4),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = duration,
                        onValueChange = { duration = it },
                        valueRange = 5f..180f,
                        steps = 35,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF06B6D4),
                            activeTrackColor = Color(0xFF06B6D4),
                            inactiveTrackColor = Color(0xFF27272A)
                        )
                    )

                    // Quick select presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15f, 30f, 60f, 120f).forEach { preset ->
                            OutlinedButton(
                                onClick = { duration = preset },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (duration == preset) Color(0xFF06B6D4) else Color(0xFF71717A)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (duration == preset) Color(0xFF06B6D4) else Color(0xFF27272A)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("${preset.toInt()}m", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Task Type Selector
            Text(
                text = "Focus Activity",
                style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 1.sp),
                color = Color(0xFF71717A),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = type == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color(0xFF06B6D4).copy(alpha = 0.1f) else Color(0xFF18181B))
                            .border(
                                1.dp,
                                if (isSelected) Color(0xFF06B6D4) else Color(0xFF27272A),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { type = cat }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color(0xFF06B6D4) else Color(0xFFA1A1AA),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Intent / Focus Statement
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("What is your absolute focus intent?") },
                placeholder = { Text("e.g. Finish writing secure dashboard tests") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF06B6D4),
                    unfocusedBorderColor = Color(0xFF27272A),
                    focusedLabelColor = Color(0xFF06B6D4),
                    unfocusedLabelColor = Color(0xFF71717A)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("focus_intent_input")
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Activate Button
            Button(
                onClick = { onStartSession(duration.toInt(), type, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_session_button")
            ) {
                Icon(Icons.Default.Lock, contentDescription = "Secure Lock")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LAUNCH IMMERSIVE SHIELD",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = Color.Black
                    )
                )
            }
        }
    }
}

// ==========================================
// TAB 1: APP BLOCKS VIEW
// ==========================================
@Composable
fun AppBlocksView(
    blockedApps: List<BlockedApp>,
    onAddApp: (String, String, String) -> Unit,
    onToggleApp: (String, Boolean) -> Unit,
    onRemoveApp: (BlockedApp) -> Unit
) {
    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Social") }

    val categories = listOf("Social", "Entertainment", "Games", "Utility")

    Column(modifier = Modifier.fillMaxSize()) {
        // App Registry Title
        Text(
            text = "App Block Fortress",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Registry Form Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "REGISTER NEW APP TARGET",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color(0xFF06B6D4),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = appName,
                        onValueChange = { appName = it },
                        label = { Text("App Name") },
                        placeholder = { Text("e.g. TikTok") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4),
                            unfocusedBorderColor = Color(0xFF27272A),
                            focusedLabelColor = Color(0xFF06B6D4),
                            unfocusedLabelColor = Color(0xFF71717A)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("app_name_input")
                    )

                    OutlinedTextField(
                        value = packageName,
                        onValueChange = { packageName = it },
                        label = { Text("Package Name") },
                        placeholder = { Text("com.tiktok.android") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4),
                            unfocusedBorderColor = Color(0xFF27272A),
                            focusedLabelColor = Color(0xFF06B6D4),
                            unfocusedLabelColor = Color(0xFF71717A)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("package_name_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF71717A),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    categories.forEach { cat ->
                        val selected = category == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) Color(0xFF06B6D4).copy(alpha = 0.15f) else Color(0xFF09090B))
                                .border(
                                    1.dp,
                                    if (selected) Color(0xFF06B6D4) else Color(0xFF27272A),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (selected) Color(0xFF06B6D4) else Color(0xFFA1A1AA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (appName.isNotBlank() && packageName.isNotBlank()) {
                            onAddApp(packageName.trim(), appName.trim(), category)
                            appName = ""
                            packageName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_app_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add app to blocks", tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADD APP TO FORTRESS", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Blocked Apps list
        Text(
            text = "Active App Shields (${blockedApps.size})",
            style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 1.sp),
            color = Color(0xFF71717A),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (blockedApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF18181B), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "No Blocked Apps",
                        tint = Color(0xFF71717A),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No App Rules Loaded", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Add dynamic packages above to test blockers.", fontSize = 11.sp, color = Color(0xFF71717A))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(blockedApps) { app ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF06B6D4).copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = app.category.uppercase(),
                                            color = Color(0xFF06B6D4),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Text(
                                    text = app.packageName,
                                    fontSize = 11.sp,
                                    color = Color(0xFF71717A)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = app.isBlocked,
                                    onCheckedChange = { onToggleApp(app.packageName, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF06B6D4),
                                        checkedTrackColor = Color(0xFF06B6D4).copy(alpha = 0.3f),
                                        uncheckedThumbColor = Color(0xFF71717A),
                                        uncheckedTrackColor = Color(0xFF27272A)
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { onRemoveApp(app) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete app",
                                        tint = Color(0xFFEF4444).copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 2: WEB FILTER SANCTUARY VIEW
// ==========================================
@Composable
fun WebFilterView(
    blockedWebsites: List<BlockedWebsite>,
    shieldActive: Boolean,
    onAddWebsite: (String, Boolean) -> Unit,
    onRemoveWebsite: (BlockedWebsite) -> Unit,
    onToggleShield: (Boolean) -> Unit
) {
    var domain by remember { mutableStateOf("") }
    var isAdult by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Core Web Shield Card (Master Toggle)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    BorderStroke(
                        1.dp,
                        if (shieldActive) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFF27272A)
                    ),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Shield Active",
                            tint = if (shieldActive) Color(0xFF10B981) else Color(0xFF71717A),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Adult Content Filter",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dynamic heuristic DNS filtering blocks known high-risk adult, gambling, and violent sites instantly.",
                        fontSize = 11.sp,
                        color = Color(0xFFA1A1AA)
                    )
                }

                Switch(
                    checked = shieldActive,
                    onCheckedChange = onToggleShield,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF10B981),
                        checkedTrackColor = Color(0xFF10B981).copy(alpha = 0.3f),
                        uncheckedThumbColor = Color(0xFF71717A),
                        uncheckedTrackColor = Color(0xFF27272A)
                    ),
                    modifier = Modifier.testTag("adult_shield_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add Web Rule Form
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "CUSTOM WEB BLACKLIST",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color(0xFF06B6D4),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("Web Domain or URL") },
                    placeholder = { Text("e.g. facebook.com") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color(0xFF27272A),
                        focusedLabelColor = Color(0xFF06B6D4),
                        unfocusedLabelColor = Color(0xFF71717A)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("website_domain_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isAdult,
                        onCheckedChange = { isAdult = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFFEF4444),
                            uncheckedColor = Color(0xFF27272A)
                        )
                    )
                    Text(
                        text = "Mark as High-risk / Mature Category",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (domain.isNotBlank()) {
                            onAddWebsite(domain.trim(), isAdult)
                            domain = ""
                            isAdult = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_website_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add web rule", tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADD DOMAIN RESTRICTION", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Website rules list
        Text(
            text = "Active Domain Restrictions (${blockedWebsites.size})",
            style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 1.sp),
            color = Color(0xFF71717A),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (blockedWebsites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF18181B), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "No custom rules",
                        tint = Color(0xFF71717A),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No Custom Web Restraints", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("All requests will resolve freely.", fontSize = 11.sp, color = Color(0xFF71717A))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(blockedWebsites) { web ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = web.domain,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (web.isAdult) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFEF4444).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "HIGH RISK",
                                                color = Color(0xFFEF4444),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Custom Blacklist • Added ${android.text.format.DateFormat.format("MMM dd, yyyy", web.dateAdded)}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF71717A)
                                )
                            }

                            IconButton(
                                onClick = { onRemoveWebsite(web) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete website rule",
                                    tint = Color(0xFFEF4444).copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 3: GUARDIAN GATE BYPASS VIEW
// ==========================================
@Composable
fun GuardianGateView(
    guardianRequests: List<GuardianRequest>,
    user: User,
    onSendRequest: (String, String, Int) -> Unit,
    onVerifyToken: (String, String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var reason by remember { mutableStateOf("") }
    var targetApp by remember { mutableStateOf("") }
    var durationMinutes by remember { mutableStateOf("15") }

    var verificationToken by remember { mutableStateOf("") }
    var verificationApp by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Guardian Bypass Protocols",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Information Callout Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Deep Slate Blue
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Security Alert",
                    tint = Color(0xFF06B6D4),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "HOW BYPASS PROTOCOLS WORK",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF06B6D4)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "No Escape uses secure HmacSHA256 signature tokens. 1) Request a bypass; 2) Share the cryptographic token with a guardian; 3) Guardians approve by returning the token; 4) Enter and verify the token to unlock.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Create Request Form
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "INITIATE CRYPTOGRAPHIC REQUEST",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color(0xFF06B6D4),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = targetApp,
                    onValueChange = { targetApp = it },
                    label = { Text("App Package to Bypass") },
                    placeholder = { Text("e.g. com.instagram.android") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color(0xFF27272A),
                        focusedLabelColor = Color(0xFF06B6D4),
                        unfocusedLabelColor = Color(0xFF71717A)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("request_app_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it },
                        label = { Text("Duration (min)") },
                        placeholder = { Text("15") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4),
                            unfocusedBorderColor = Color(0xFF27272A),
                            focusedLabelColor = Color(0xFF06B6D4),
                            unfocusedLabelColor = Color(0xFF71717A)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("request_duration_input")
                    )

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for bypass") },
                        placeholder = { Text("Urgent team reply") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4),
                            unfocusedBorderColor = Color(0xFF27272A),
                            focusedLabelColor = Color(0xFF06B6D4),
                            unfocusedLabelColor = Color(0xFF71717A)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(2f).testTag("request_reason_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val durationVal = durationMinutes.toIntOrNull() ?: 15
                        if (targetApp.isNotBlank() && reason.isNotBlank()) {
                            onSendRequest(reason.trim(), targetApp.trim(), durationVal)
                            reason = ""
                            targetApp = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("send_request_button")
                ) {
                    Text("TRANSMIT BYPASS REQUEST", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Verify Token Form
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "APPLY SECURE OVERRIDE TOKEN",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color(0xFF10B981),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = verificationApp,
                    onValueChange = { verificationApp = it },
                    label = { Text("Target App Package") },
                    placeholder = { Text("com.instagram.android") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF10B981),
                        unfocusedBorderColor = Color(0xFF27272A),
                        focusedLabelColor = Color(0xFF10B981),
                        unfocusedLabelColor = Color(0xFF71717A)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("verify_app_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = verificationToken,
                    onValueChange = { verificationToken = it },
                    label = { Text("Bypass Token (NE-XXXX-XXXX)") },
                    placeholder = { Text("NE-AF45-BC9E") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF10B981),
                        unfocusedBorderColor = Color(0xFF27272A),
                        focusedLabelColor = Color(0xFF10B981),
                        unfocusedLabelColor = Color(0xFF71717A)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("verify_token_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (verificationToken.isNotBlank() && verificationApp.isNotBlank()) {
                            onVerifyToken(verificationToken.trim(), verificationApp.trim())
                            verificationToken = ""
                            verificationApp = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("verify_token_button")
                ) {
                    Text("VERIFY & DEREGISTER BLOCK", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // History lists
        Text(
            text = "Active Token Signatures (${guardianRequests.size})",
            style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 1.sp),
            color = Color(0xFF71717A),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (guardianRequests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color(0xFF18181B), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No bypass codes generated yet.",
                    color = Color(0xFF71717A),
                    fontSize = 11.sp
                )
            }
        } else {
            guardianRequests.reversed().forEach { req ->
                val badgeColor = when (req.status) {
                    "PENDING" -> Color(0xFFF59E0B)
                    "APPROVED" -> Color(0xFF10B981)
                    else -> Color(0xFFEF4444)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = req.requestedApp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = req.status,
                                        color = badgeColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = "${req.durationMinutes} min",
                                fontSize = 11.sp,
                                color = Color(0xFF71717A)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Reason: \"${req.reason}\"",
                            fontSize = 11.sp,
                            color = Color(0xFFA1A1AA)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // High-contrast, easy copy-paste signature strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF09090B), RoundedCornerShape(6.dp))
                                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = req.token,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF06B6D4),
                                    letterSpacing = 1.sp
                                )
                            )

                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(req.token))
                                    Toast.makeText(context, "Copied Token to Clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy token",
                                    tint = Color(0xFF06B6D4),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
