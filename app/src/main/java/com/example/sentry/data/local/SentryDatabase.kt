package com.example.sentry.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BreachCheckEntity::class], version = 1, exportSchema = false)
abstract class SentryDatabase : RoomDatabase() {
    abstract fun breachCheckDao(): BreachCheckDao

    companion object {
        @Volatile private var instance: SentryDatabase? = null

        fun get(context: Context): SentryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SentryDatabase::class.java,
                    "sentry.db"
                ).build().also { instance = it }
            }
    }
}
