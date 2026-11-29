package com.example.ui.components

import java.util.UUID

data class CoachMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val text: String,
    val imageUris: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
