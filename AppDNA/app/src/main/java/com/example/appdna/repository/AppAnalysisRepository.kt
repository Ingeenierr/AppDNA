package com.example.appdna.repository

import com.example.appdna.database.dao.AppAnalysisDao
import com.example.appdna.database.entity.AppAnalysisEntity
import kotlinx.coroutines.flow.Flow

class AppAnalysisRepository(private val appAnalysisDao: AppAnalysisDao) {
    
    fun getAllAnalyses(): Flow<List<AppAnalysisEntity>> {
        return appAnalysisDao.getAllAnalyses()
    }
    
    fun getLatestAnalysisForPackage(packageName: String): Flow<AppAnalysisEntity?> {
        return appAnalysisDao.getLatestAnalysisForPackage(packageName)
    }
    
    fun getAnalysesForPackage(packageName: String): Flow<List<AppAnalysisEntity>> {
        return appAnalysisDao.getAnalysesForPackage(packageName)
    }
    
    suspend fun insertAnalysis(analysis: AppAnalysisEntity) {
        appAnalysisDao.insertAnalysis(analysis)
    }
    
    suspend fun updateAnalysis(analysis: AppAnalysisEntity) {
        appAnalysisDao.updateAnalysis(analysis)
    }
    
    suspend fun deleteAnalysis(analysis: AppAnalysisEntity) {
        appAnalysisDao.deleteAnalysis(analysis)
    }
    
    suspend fun deleteAnalysesForPackage(packageName: String) {
        appAnalysisDao.deleteAnalysesForPackage(packageName)
    }
    
    suspend fun deleteAllAnalyses() {
        appAnalysisDao.deleteAllAnalyses()
    }
}