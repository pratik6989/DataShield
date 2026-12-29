package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [IncidentEntity::class, MonitoredAccountEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class DataGuardDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
    abstract fun monitoredAccountDao(): MonitoredAccountDao

    companion object {
        @Volatile
        private var instance: DataGuardDatabase? = null

        fun getInstance(context: Context): DataGuardDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DataGuardDatabase::class.java,
                    "dataguard_local.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }

        val defaultPlatforms = listOf(
            MonitoredAccountEntity(
                platformName = "Google / Gmail",
                packageName = "com.google.android.gm",
                category = "Email & Account",
            ),
            MonitoredAccountEntity(
                platformName = "WhatsApp",
                packageName = "com.whatsapp",
                category = "Messaging",
            ),
            MonitoredAccountEntity(
                platformName = "Instagram",
                packageName = "com.instagram.android",
                category = "Social",
            ),
            MonitoredAccountEntity(
                platformName = "Facebook",
                packageName = "com.facebook.katana",
                category = "Social",
            ),
            MonitoredAccountEntity(
                platformName = "X / Twitter",
                packageName = "com.twitter.android",
                category = "Social",
            ),
            MonitoredAccountEntity(
                platformName = "Outlook",
                packageName = "com.microsoft.office.outlook",
                category = "Email & Account",
            ),
            MonitoredAccountEntity(
                platformName = "Telegram",
                packageName = "org.telegram.messenger",
                category = "Messaging",
            ),
            MonitoredAccountEntity(
                platformName = "Banking / Finance",
                packageName = "",
                category = "Finance",
            ),
        )
    }
}
