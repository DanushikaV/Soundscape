package com.example.soundscape.model

import java.util.UUID

data class HistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val songId: String,
    val playedAt: Long = System.currentTimeMillis()
)
