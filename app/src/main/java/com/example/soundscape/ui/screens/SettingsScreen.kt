package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.soundscape.model.AppSettings
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun SettingsScreen(
    appSettings: AppSettings,
    onNavigateBack: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onUpdateNotifications: (Boolean) -> Unit,
    onUpdateHighQuality: (Boolean) -> Unit,
    onUpdateDarkMode: (Boolean) -> Unit,
    onLogOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        OtomeConfirmationDialog(
            title = "Log Out",
            message = "Are you sure you want to log out of your Soundscape session?",
            confirmButtonText = "LOG OUT",
            onConfirm = onLogOut,
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showDeleteDialog) {
        OtomeConfirmationDialog(
            title = "Delete Local Account",
            message = "This action will reset your saved songs, playlists, favorites, and profile details locally. This action cannot be undone.",
            confirmButtonText = "DELETE DATA",
            onConfirm = onDeleteAccount,
            onDismiss = { showDeleteDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("SYSTEM SETTINGS", "Settings", onNavigateBack)

            ChapterLabel("01", "Listening preferences")
            Spacer(Modifier.height(10.dp))

            SettingsSwitchItem("Notifications", appSettings.notifications, onUpdateNotifications)
            SettingsSwitchItem("High quality audio", appSettings.highQualityAudio, onUpdateHighQuality)
            SettingsSwitchItem("Dark mode", appSettings.isDarkMode, onUpdateDarkMode)

            Spacer(Modifier.height(22.dp))

            ChapterLabel("02", "Membership")
            Spacer(Modifier.height(10.dp))

            SettingsButtonItem("Subscription plan", onNavigateToSubscription)
            SettingsButtonItem("Privacy settings", onNavigateToPrivacy)

            Spacer(Modifier.height(22.dp))

            ChapterLabel("03", "Support")
            Spacer(Modifier.height(10.dp))

            SettingsButtonItem("Help & support", onNavigateToSupport)

            Spacer(Modifier.height(22.dp))

            ActionButton("LOG OUT", container = DeepWine) {
                showLogoutDialog = true
            }
            Spacer(Modifier.height(9.dp))
            ActionButton("DELETE ACCOUNT", container = Paper, content = Rose) {
                showDeleteDialog = true
            }
        }
    }
}
