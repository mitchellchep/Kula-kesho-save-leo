package com.example.kksl.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kksl.ui.screens.auth.LoginPhoneScreen
import com.example.kksl.ui.screens.auth.LoginPinScreen
import com.example.kksl.ui.screens.auth.OnboardingScreen
import com.example.kksl.ui.screens.auth.RegisterBiometricsScreen
import com.example.kksl.ui.screens.auth.RegisterPhoneScreen
import com.example.kksl.ui.screens.auth.RegisterPinScreen
import com.example.kksl.ui.screens.main.AIVoiceScreen
import com.example.kksl.ui.screens.main.ChamaScreen
import com.example.kksl.ui.screens.main.HomeScreen
import com.example.kksl.ui.screens.main.LeaderboardScreen
import com.example.kksl.ui.screens.main.RewardsScreen
import com.example.kksl.ui.screens.main.SettingsScreen
import com.example.kksl.ui.viewmodel.MainViewModel

@Composable
fun KeshoNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Onboarding.route,
        modifier = modifier
    ) {
        // Page 1: Onboarding / Welcome
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToRegister = { navController.navigate(Screen.RegisterPhone.route) },
                onNavigateToLogin = { navController.navigate(Screen.LoginPhone.route) }
            )
        }

        // Page 2: Step 1 of 3 - User Name & M-Pesa Phone
        composable(Screen.RegisterPhone.route) {
            RegisterPhoneScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateNext = { navController.navigate(Screen.RegisterPin.route) }
            )
        }

        // Page 3: Step 2 of 3 - Create PIN
        composable(Screen.RegisterPin.route) {
            RegisterPinScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateNext = { navController.navigate(Screen.RegisterBiometrics.route) }
            )
        }

        // Page 4: Step 3 of 3 - Biometrics
        composable(Screen.RegisterBiometrics.route) {
            RegisterBiometricsScreen(
                viewModel = viewModel,
                onNavigateNext = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Page 5: Quick Log In
        composable(Screen.LoginPhone.route) {
            LoginPhoneScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPin = { navController.navigate(Screen.LoginPin.route) },
                onNavigateToBiometricsLogin = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Page 6: PIN Login
        composable(Screen.LoginPin.route) {
            LoginPinScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Page 7: Home Dashboard
        composable(Screen.Home.route) {
            HomeScreen(viewModel = viewModel)
        }

        // Page 8: Chama (Group Savings)
        composable(Screen.Chama.route) {
            ChamaScreen(viewModel = viewModel)
        }

        // Page 9: AI Assistant
        composable(Screen.AIVoice.route) {
            AIVoiceScreen(viewModel = viewModel)
        }

        // Page 10: Rewards & Goals
        composable(Screen.Rewards.route) {
            RewardsScreen(
                viewModel = viewModel,
                onNavigateToLeaderboard = { navController.navigate(Screen.Leaderboard.route) }
            )
        }

        // Page 11: Settings
        composable(Screen.Settings.route) {
            SettingsScreen(viewModel = viewModel)
        }

        // Page 12: Community Leaderboard
        composable(Screen.Leaderboard.route) {
            LeaderboardScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
