package com.example.appdna.database.dao

import androidx.room.*
import com.example.appdna.database.entity.AppAnalysisEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppAnalysisDao {
    @Query("SELECT * FROM app_analysis ORDER BY analysisTimestamp DESC")
    fun getAllAnalyses(): Flow<List<AppAnalysisEntity>>
    
    @Query("SELECT * FROM app_analysis WHERE packageName = :packageName ORDER BY analysisTimestamp DESC LIMIT 1")
    fun getLatestAnalysisForPackage(packageName: String): Flow<AppAnalysisEntity?>
    
    @Query("SELECT * FROM app_analysis WHERE packageName = :packageName ORDER BY analysisTimestamp DESC")
    fun getAnalysesForPackage(packageName: String): Flow<List<AppAnalysisEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(analysis: AppAnalysisEntity)
    
    @Update
    suspend fun updateAnalysis(analysis: AppAnalysisEntity)
    
    @Delete
    suspend fun deleteAnalysis(analysis: AppAnalysisEntity)
    
    @Query("DELETE FROM app_analysis WHERE packageName = :packageName")
    suspend fun deleteAnalysesForPackage(packageName: String)
    
    @Query("DELETE FROM app_analysis")
    suspend fun deleteAllAnalyses()
}