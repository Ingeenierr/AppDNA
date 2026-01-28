package com.example.appdna.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.appdna.database.dao.AppAnalysisDao
import com.example.appdna.database.entity.AppAnalysisEntity

@Database(
    entities = [AppAnalysisEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appAnalysisDao(): AppAnalysisDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_dna_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}