package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey
    val id: String,
    val username: String,
    val avatarInitials: String,
    val level: String = "Athletic Pro",
    val statusText: String = "Crushed Push Day",
    val isOnline: Boolean = false,
    val streakDays: Int = 12
)
