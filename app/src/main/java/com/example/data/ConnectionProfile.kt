package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "connection_profiles")
data class ConnectionProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val ipAddress: String,
    val port: Int,
    val isLastUsed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
