package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AnnouncementEntity::class,
        MonthOverrideEntity::class,
        SourceStatusEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LafiaDatabase : RoomDatabase() {
    abstract fun dao(): LafiaDao

    companion object {
        @Volatile
        private var instance: LafiaDatabase? = null

        fun getInstance(context: Context): LafiaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LafiaDatabase::class.java,
                    "lafia_clean.db",
                ).build().also { instance = it }
            }
        }
    }
}
