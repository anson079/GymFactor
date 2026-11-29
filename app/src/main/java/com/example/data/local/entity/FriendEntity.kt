package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey
    val id: String,
    val username: String = "",
    val userId: String = id,
    val displayName: String = username,
    val avatarInitials: String = "",
    val level: String = "Athlete",
    val statusText: String = "",
    val isOnline: Boolean = false,
    val streakDays: Int = 0
)
