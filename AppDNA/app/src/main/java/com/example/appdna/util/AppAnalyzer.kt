package com.example.appdna.util

import android.app.AppOpsManager
import android.app.Application
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Process
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import com.example.appdna.model.AppAnalysisResult
import java.io.File

class AppAnalyzer(private val application: Application) {
    
    private val packageManager = application.packageManager
    private val usageStatsManager = application.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val connectivityManager = application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val telephonyManager = application.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    
    fun analyzeAllInstalledApps(): List<AppAnalysisResult> {
        val results = mutableListOf<AppAnalysisResult>()
        
        try {
            val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            
            for (packageInfo in packages) {
                // Skip system apps if desired, or include all
                if (packageInfo.packageName == application.packageName) continue // Skip our own app
                
                val appName = packageInfo.applicationInfo.loadLabel(packageManager).toString()
                
                // Get usage stats if permission is granted
                val usageTime = if (hasUsageStatsPermission()) {
                    getUsageTimeForPackage(packageInfo.packageName)
                } else {
                    0L
                }
                
                // Get permissions for the app
                val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
                
                // Get network usage stats if permission allows
                val networkUsage = if (hasNetworkStatsPermission()) {
                    getNetworkUsageForPackage(packageInfo.packageName)
                } else {
                    0L
                }
                
                // Calculate efficiency score (0-100)
                val efficiencyScore = calculateEfficiencyScore(usageTime, networkUsage, permissions)
                
                val result = AppAnalysisResult(
                    packageName = packageInfo.packageName,
                    appName = appName,
                    usageTimeMs = usageTime,
                    batteryUsagePercent = 0.0f, // We'll get this later if possible
                    networkUsageBytes = networkUsage,
                    efficiencyScore = efficiencyScore,
                    analysisTimestamp = System.currentTimeMillis(),
                    permissions = permissions,
                    versionName = packageInfo.versionName,
                    versionCode = packageInfo.versionCode
                )
                
                results.add(result)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return results
    }
    
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun getUsageTimeForPackage(packageName: String): Long {
        try {
            val endTime = System.currentTimeMillis()
            val startTime = endTime - (7 * 24 * 60 * 60 * 1000L) // Last 7 days
            
            val usageStatsList = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startTime,
                endTime
            )
            
            if (usageStatsList != null) {
                var totalTime: Long = 0
                for (usageStats in usageStatsList) {
                    if (usageStats.packageName == packageName) {
                        totalTime += usageStats.totalTimeInForeground
                    }
                }
                return totalTime
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0L
    }
    
    private fun getNetworkUsageForPackage(packageName: String): Long {
        try {
            val uid = packageManager.getApplicationInfo(packageName, 0).uid
            
            // Get total received and transmitted bytes for the app
            val rxBytes = android.net.TrafficStats.getUidRxBytes(uid)
            val txBytes = android.net.TrafficStats.getUidTxBytes(uid)
            
            return if (rxBytes >= 0 && txBytes >= 0) {
                rxBytes + txBytes
            } else {
                0L
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return 0L
        }
    }
    
    private fun calculateEfficiencyScore(usageTime: Long, networkUsage: Long, permissions: List<String>): Int {
        // This is a simple algorithm - in a real app, you might want more sophisticated logic
        var score = 100
        
        // Deduct points for excessive usage time (more than 2 hours daily average over 7 days)
        val dailyAverageUsage = usageTime / 7
        if (dailyAverageUsage > 2 * 60 * 60 * 1000L) { // More than 2 hours per day
            score -= ((dailyAverageUsage - 2 * 60 * 60 * 1000L) / (60 * 60 * 1000L)).toInt() * 5
        }
        
        // Deduct points for high network usage (more than 100MB daily average)
        val dailyAverageNetwork = networkUsage / 7
        if (dailyAverageNetwork > 100 * 1024 * 1024L) { // More than 100MB per day
            score -= ((dailyAverageNetwork - 100 * 1024 * 1024L) / (10 * 1024 * 1024L)).toInt() * 2
        }
        
        // Deduct points for sensitive permissions
        val sensitivePermissions = listOf(
            "android.permission.CAMERA",
            "android.permission.RECORD_AUDIO", 
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.READ_CONTACTS",
            "android.permission.READ_SMS",
            "android.permission.READ_CALL_LOG"
        )
        
        val sensitivePermCount = permissions.count { perm -> 
            sensitivePermissions.any { sensitivePerm -> 
                perm.contains(sensitivePerm) 
            } 
        }
        
        score -= sensitivePermCount * 10
        
        // Ensure score stays between 0 and 100
        return score.coerceIn(0, 100)
    }
    
    private fun hasUsageStatsPermission(): Boolean {
        val appOps = application.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), application.packageName)
        } else {
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), application.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }
    
    private fun hasNetworkStatsPermission(): Boolean {
        // NetworkStatsManager requires special permissions
        return application.checkSelfPermission(android.Manifest.permission.PACKAGE_USAGE_STATS) == PackageManager.PERMISSION_GRANTED
    }
}