package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HistorySurpriseEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ChronicleDatabase : RoomDatabase() {
    abstract fun historySurpriseDao(): HistorySurpriseDao

    companion object {
        @Volatile
        private var INSTANCE: ChronicleDatabase? = null

        fun getInstance(context: Context): ChronicleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChronicleDatabase::class.java,
                    "chronicle_archive.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
