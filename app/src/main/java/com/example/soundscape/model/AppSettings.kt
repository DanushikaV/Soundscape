package com.example.soundscape.model

data class AppSettings(
    val notifications: Boolean = true,
    val highQualityAudio: Boolean = false,
    val isDarkMode: Boolean = false,
    val isPremium: Boolean = false,
    val publicListeningActivity: Boolean = true,
    val personalizedRecs: Boolean = true,
    val analytics: Boolean = false
)
