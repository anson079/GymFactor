package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gym_notes")
data class GymNoteEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val checklistItemsJson: String = "", // formatted checklist
    val updatedAt: Long = System.currentTimeMillis()
)
