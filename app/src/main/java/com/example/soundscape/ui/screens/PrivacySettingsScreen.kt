package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.AppSettings
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun PrivacySettingsScreen(
    appSettings: AppSettings,
    onUpdatePrivacySettings: (Boolean, Boolean, Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("DATA & PRIVACY", "Privacy Settings", onNavigateBack)

            ChapterLabel("01", "Sharing & visibility")
            Spacer(Modifier.height(10.dp))

            SettingsSwitchItem("Public listening activity", appSettings.publicListeningActivity) {
                onUpdatePrivacySettings(it, appSettings.personalizedRecs, appSettings.analytics)
            }
            SettingsSwitchItem("Personalized recommendations", appSettings.personalizedRecs) {
                onUpdatePrivacySettings(appSettings.publicListeningActivity, it, appSettings.analytics)
            }
            SettingsSwitchItem("Analytics & crash reporting", appSettings.analytics) {
                onUpdatePrivacySettings(appSettings.publicListeningActivity, appSettings.personalizedRecs, it)
            }

            Spacer(Modifier.height(24.dp))
            ChapterLabel("02", "Your data footprint")
            Spacer(Modifier.height(12.dp))

            Text(
                "Soundscape respects your privacy. All your listening records, playlists, and preferences are stored locally on your device.",
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
