package com.example.appdna.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_analysis")
data class AppAnalysisEntity(
    @PrimaryKey val id: String, // Composite key from package name and timestamp
    val packageName: String,
    val appName: String,
    val usageTimeMs: Long = 0,
    val batteryUsagePercent: Float = 0.0f,
    val networkUsageBytes: Long = 0,
    val efficiencyScore: Int = 0, // Score from 0-100
    val analysisTimestamp: Long = System.currentTimeMillis(),
    val permissions: String = "", // Stored as JSON string
    val versionName: String? = null,
    val versionCode: Int? = null
)