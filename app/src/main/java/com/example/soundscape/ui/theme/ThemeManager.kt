package com.example.soundscape.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// UN:LOGICAL-inspired blue visual novel palette
var Ink by mutableStateOf(Color(0xFF17283D))
    private set
var Wine by mutableStateOf(Color(0xFF315C85))
    private set
var DeepWine by mutableStateOf(Color(0xFF172F4D))
    private set
var Rose by mutableStateOf(Color(0xFF6E9FCB))
    private set
var PaleRose by mutableStateOf(Color(0xFFD6E7F5))
    private set
var Parchment by mutableStateOf(Color(0xFFEAF2FA))
    private set
var Paper by mutableStateOf(Color(0xFFF7FAFE))
    private set
var Gold by mutableStateOf(Color(0xFFB7CDE3))
    private set
var Muted by mutableStateOf(Color(0xFF788FA8))
    private set
var Line by mutableStateOf(Color(0xFFC6D7E8))
    private set
var White by mutableStateOf(Color(0xFFFFFFFF))
    private set

var isDarkMode by mutableStateOf(false)
    private set

fun updateThemeMode(dark: Boolean) {
    isDarkMode = dark
    if (dark) {
        Ink = Color(0xFFF7FAFE)
        Wine = Color(0xFFB7CDE3)
        DeepWine = Color(0xFFEAF2FA)
        Rose = Color(0xFF6E9FCB)
        PaleRose = Color(0xFF172F4D)
        Parchment = Color(0xFF0B111A)
        Paper = Color(0xFF131D2B)
        Gold = Color(0xFF315C85)
        Muted = Color(0xFF788FA8)
        Line = Color(0xFF2A3F54)
        White = Color(0xFF0B111A)
    } else {
        Ink = Color(0xFF17283D)
        Wine = Color(0xFF315C85)
        DeepWine = Color(0xFF172F4D)
        Rose = Color(0xFF6E9FCB)
        PaleRose = Color(0xFFD6E7F5)
        Parchment = Color(0xFFEAF2FA)
        Paper = Color(0xFFF7FAFE)
        Gold = Color(0xFFB7CDE3)
        Muted = Color(0xFF788FA8)
        Line = Color(0xFFC6D7E8)
        White = Color(0xFFFFFFFF)
    }
}
