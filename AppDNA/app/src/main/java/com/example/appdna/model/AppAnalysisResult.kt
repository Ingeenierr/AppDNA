package com.example.appdna.model

data class AppAnalysisResult(
    val packageName: String,
    val appName: String,
    val usageTimeMs: Long = 0,
    val batteryUsagePercent: Float = 0.0f,
    val networkUsageBytes: Long = 0,
    val efficiencyScore: Int = 0, // Score from 0-100
    val analysisTimestamp: Long = System.currentTimeMillis(),
    val permissions: List<String> = emptyList(),
    val versionName: String? = null,
    val versionCode: Int? = null
)