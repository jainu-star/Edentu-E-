package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.BottomNavBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageAssistantScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.theme.EdentuTheme
import com.example.ui.viewmodel.EdentuViewModel
import com.example.ui.viewmodel.EdentuViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EdentuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: EdentuViewModel = viewModel(
                        factory = EdentuViewModelFactory(application)
                    )
                    val currentScreen by viewModel.currentScreen.collectAsState()

                    Scaffold(
                        bottomBar = {
                            if (currentScreen != "admin") {
                                BottomNavBar(
                                    currentScreen = currentScreen,
                                    onScreenSelected = { screen ->
                                        viewModel.navigateTo(screen)
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            when (currentScreen.lowercase()) {
                                "home" -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigate = { route -> viewModel.navigateTo(route) }
                                )
                                "chat" -> AiChatScreen(
                                    viewModel = viewModel,
                                    onNavigate = { route -> viewModel.navigateTo(route) }
                                )
                                "study" -> StudyScreen(
                                    viewModel = viewModel
                                )
                                "practice" -> PracticeScreen(
                                    viewModel = viewModel
                                )
                                "image_ai", "imageassistant" -> ImageAssistantScreen(
                                    viewModel = viewModel,
                                    onNavigate = { route -> viewModel.navigateTo(route) }
                                )
                                "profile" -> ProfileScreen(
                                    viewModel = viewModel,
                                    onNavigate = { route -> viewModel.navigateTo(route) }
                                )
                                "admin", "admindashboard" -> AdminDashboardScreen(
                                    viewModel = viewModel,
                                    onBack = { viewModel.navigateTo("home") }
                                )
                                else -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigate = { route -> viewModel.navigateTo(route) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
