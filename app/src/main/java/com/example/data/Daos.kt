package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {
    @Query("SELECT * FROM incidents ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<IncidentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(incident: IncidentEntity): Long

    @Query("UPDATE incidents SET actionTaken = :actionTaken, deliveryStatus = :deliveryStatus WHERE id = :id")
    suspend fun updateDispatch(id: Long, actionTaken: String, deliveryStatus: String)

    @Query("UPDATE incidents SET resolved = 1 WHERE id = :id")
    suspend fun markResolved(id: Long)

    @Query("UPDATE incidents SET resolved = 1 WHERE resolved = 0")
    suspend fun markAllResolved()

    @Query("DELETE FROM incidents")
    suspend fun clearAll()

    @Query("DELETE FROM incidents WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MonitoredAccountDao {
    @Query("SELECT * FROM monitored_accounts ORDER BY isEnabled DESC, platformName ASC")
    fun observeAll(): Flow<List<MonitoredAccountEntity>>

    @Query("SELECT * FROM monitored_accounts WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<MonitoredAccountEntity>

    @Query("SELECT COUNT(*) FROM monitored_accounts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<MonitoredAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: MonitoredAccountEntity): Long

    @Update
    suspend fun update(account: MonitoredAccountEntity)

    @Query("UPDATE monitored_accounts SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE monitored_accounts SET lastAlertAtMillis = :timestamp WHERE LOWER(platformName) = LOWER(:platformName)")
    suspend fun touchLastAlert(platformName: String, timestamp: Long)

    @Delete
    suspend fun delete(account: MonitoredAccountEntity)
}
