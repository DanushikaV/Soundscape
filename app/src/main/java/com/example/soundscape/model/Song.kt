package com.example.soundscape.model

import java.util.UUID

data class Song(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val artist: String,
    val album: String,
    val genre: String = "Pop",
    val favorite: Boolean = false,
    val audioResId: Int? = null,
    val coverResId: Int? = null,
    val addedTimestamp: Long = System.currentTimeMillis()
)
