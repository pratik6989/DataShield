package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platform: String,
    val title: String,
    val detail: String,
    val severity: String,
    val source: String,
    val strikeNumber: Int,
    val actionTaken: String,
    val deliveryStatus: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val resolved: Boolean = false,
)

@Immutable
@Entity(tableName = "monitored_accounts")
data class MonitoredAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platformName: String,
    val packageName: String,
    val category: String,
    val identifier: String = "",
    val isEnabled: Boolean = true,
    val lastAlertAtMillis: Long = 0L,
    val breachCount: Int = 0,
)
