package com.starboyzind.hazripro.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AttendanceEntity::class,
        AdvanceEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HazriDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: HazriDatabase? = null

        fun getInstance(context: Context): HazriDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HazriDatabase::class.java,
                    "hazri_pro_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
