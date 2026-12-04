package com.example.soundscape.model

import java.util.UUID

data class Song(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val artist: String,
    val album: String,
    val favorite: Boolean = false,
    val audioUrl: String = "",
    val addedTimestamp: Long = System.currentTimeMillis()
)
