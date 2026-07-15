package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.features.auth.AuthUiState
import com.example.features.auth.AuthViewModel
import com.example.features.auth.LoginScreen
import com.example.features.dashboard.DashboardScreen
import com.example.features.dashboard.DashboardViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Retrieve NoEscapeApplication context and repository
        val app = application as NoEscapeApplication
        val authRepository = app.authRepository
        
        // Initialize AuthViewModel via Custom Provider Factory
        val authViewModel = ViewModelProvider(
            this, 
            AuthViewModel.provideFactory(authRepository)
        )[AuthViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val currentUserState by authViewModel.currentUser.collectAsState(initial = null)
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFF09090B)
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // 1. Splash Route (Validates initial session and triggers route navigation)
                        composable("splash") {
                            SplashScreen(
                                onNavigate = {
                                    val target = if (currentUserState != null) "dashboard" else "auth"
                                    navController.navigate(target) {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Auth Gateway Route
                        composable("auth") {
                            LoginScreen(
                                viewModel = authViewModel,
                                onAuthSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 3. Central Application Dashboard Route
                        composable("dashboard") {
                            val user = currentUserState
                            if (user != null) {
                                val app = application as NoEscapeApplication
                                val dashboardViewModel = ViewModelProvider(
                                    this@MainActivity,
                                    DashboardViewModel.provideFactory(
                                        app.focusRepository,
                                        app.appBlockRepository,
                                        app.websiteBlockRepository,
                                        app.guardianRepository
                                    )
                                )[DashboardViewModel::class.java]

                                DashboardScreen(
                                    user = user,
                                    authViewModel = authViewModel,
                                    dashboardViewModel = dashboardViewModel,
                                    onSignOut = {
                                        navController.navigate("auth") {
                                            popUpTo("dashboard") { inclusive = true }
                                        }
                                    }
                                )
                            } else {
                                // Redirect fallback if session terminates abruptly
                                LaunchedEffect(Unit) {
                                    navController.navigate("auth") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Elegant temporary lock animation delay representing corporate secure boot
    LaunchedEffect(Unit) {
        delay(1200)
        onNavigate()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09090B)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "No Escape Shield Guard",
                tint = Color(0xFF06B6D4),
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "NO ESCAPE",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator(
                color = Color(0xFF06B6D4),
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
