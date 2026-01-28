package com.example.appdna.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdna.database.AppDatabase
import com.example.appdna.repository.AppAnalysisRepository
import com.example.appdna.database.entity.AppAnalysisEntity
import com.example.appdna.util.AppAnalyzer
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppAnalysisViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppAnalysisRepository
    private val appAnalyzer: AppAnalyzer
    
    init {
        val dao = AppDatabase.getDatabase(application).appAnalysisDao()
        repository = AppAnalysisRepository(dao)
        appAnalyzer = AppAnalyzer(application)
    }
    
    private val _uiState = MutableStateFlow(AppAnalysisUiState())
    val uiState = _uiState.asStateFlow()
    
    fun loadAllAnalyses() {
        viewModelScope.launch {
            repository.getAllAnalyses().collect { analyses ->
                _uiState.value = _uiState.value.copy(
                    analyses = analyses,
                    isLoading = false
                )
            }
        }
    }
    
    fun loadAnalysisForPackage(packageName: String) {
        viewModelScope.launch {
            repository.getAnalysesForPackage(packageName).collect { analyses ->
                _uiState.value = _uiState.value.copy(
                    selectedPackageAnalyses = analyses
                )
            }
        }
    }
    
    fun analyzeInstalledApps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val results = appAnalyzer.analyzeAllInstalledApps()
                
                // Convert results to entities and save to database
                results.forEach { result ->
                    val entity = AppAnalysisEntity(
                        id = "${result.packageName}-${result.analysisTimestamp}",
                        packageName = result.packageName,
                        appName = result.appName,
                        usageTimeMs = result.usageTimeMs,
                        batteryUsagePercent = result.batteryUsagePercent,
                        networkUsageBytes = result.networkUsageBytes,
                        efficiencyScore = result.efficiencyScore,
                        analysisTimestamp = result.analysisTimestamp,
                        permissions = result.permissions.joinToString(","),
                        versionName = result.versionName,
                        versionCode = result.versionCode
                    )
                    
                    repository.insertAnalysis(entity)
                }
                
                _uiState.value = _uiState.value.copy(
                    analyses = results.map { result ->
                        AppAnalysisEntity(
                            id = "${result.packageName}-${result.analysisTimestamp}",
                            packageName = result.packageName,
                            appName = result.appName,
                            usageTimeMs = result.usageTimeMs,
                            batteryUsagePercent = result.batteryUsagePercent,
                            networkUsageBytes = result.networkUsageBytes,
                            efficiencyScore = result.efficiencyScore,
                            analysisTimestamp = result.analysisTimestamp,
                            permissions = result.permissions.joinToString(","),
                            versionName = result.versionName,
                            versionCode = result.versionCode
                        )
                    },
                    isLoading = false,
                    lastAnalysisTimestamp = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    fun deleteAllAnalyses() {
        viewModelScope.launch {
            repository.deleteAllAnalyses()
            _uiState.value = _uiState.value.copy(analyses = emptyList())
        }
    }
}

data class AppAnalysisUiState(
    val analyses: List<AppAnalysisEntity> = emptyList(),
    val selectedPackageAnalyses: List<AppAnalysisEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastAnalysisTimestamp: Long? = null
)