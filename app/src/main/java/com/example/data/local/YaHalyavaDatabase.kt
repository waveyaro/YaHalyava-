package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AdPlacementEntity
import com.example.data.model.DealEntity

@Database(
    entities = [DealEntity::class, AdPlacementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class YaHalyavaDatabase : RoomDatabase() {
    abstract fun dealDao(): DealDao
    abstract fun adPlacementDao(): AdPlacementDao

    companion object {
        @Volatile
        private var INSTANCE: YaHalyavaDatabase? = null

        fun getInstance(context: Context): YaHalyavaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YaHalyavaDatabase::class.java,
                    "yahalyava_portal.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
