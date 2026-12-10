package com.example.kksl.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    // Auth Flow
    object Onboarding : Screen("onboarding")
    object RegisterPhone : Screen("register_phone")
    object RegisterPin : Screen("register_pin")
    object RegisterBiometrics : Screen("register_biometrics")
    object LoginPhone : Screen("login_phone")
    object LoginPin : Screen("login_pin")

    // Bottom Navigation Main Flow
    object Home : Screen("home")
    object Chama : Screen("chama")
    object AIVoice : Screen("ai_voice")
    object Rewards : Screen("rewards")
    object Settings : Screen("settings")

    // Sub Screens
    object Leaderboard : Screen("leaderboard")
}

sealed class BottomBarItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val emoji: String
) {
    object Home : BottomBarItem(Screen.Home.route, "Home", Icons.Default.Home, "🏠")
    object Chama : BottomBarItem(Screen.Chama.route, "Chama", Icons.Default.Groups, "👥")
    object AIVoice : BottomBarItem(Screen.AIVoice.route, "AI Assistant", Icons.Default.Mic, "🎙️")
    object Rewards : BottomBarItem(Screen.Rewards.route, "Rewards", Icons.Default.Star, "⭐")
    object Settings : BottomBarItem(Screen.Settings.route, "Settings", Icons.Default.Settings, "⚙️")
}

val bottomNavItems = listOf(
    BottomBarItem.Home,
    BottomBarItem.Chama,
    BottomBarItem.AIVoice,
    BottomBarItem.Rewards,
    BottomBarItem.Settings
)
