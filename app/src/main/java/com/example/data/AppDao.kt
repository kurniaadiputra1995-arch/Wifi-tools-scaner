package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Scan History Operations
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ScanHistoryEntity>>

    @Query("SELECT * FROM scan_history WHERE type = :type ORDER BY timestamp DESC")
    fun getHistoryByType(type: String): Flow<List<ScanHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ScanHistoryEntity)

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Int)

    @Query("DELETE FROM scan_history")
    suspend fun clearAllHistory()

    // Device Alias Operations
    @Query("SELECT * FROM device_aliases ORDER BY updatedAt DESC")
    fun getAllAliases(): Flow<List<DeviceAliasEntity>>

    @Query("SELECT * FROM device_aliases WHERE ip = :ip LIMIT 1")
    suspend fun getAliasByIp(ip: String): DeviceAliasEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAlias(alias: DeviceAliasEntity)

    @Query("DELETE FROM device_aliases WHERE ip = :ip")
    suspend fun deleteAliasByIp(ip: String)
}
