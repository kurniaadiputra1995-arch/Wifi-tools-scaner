package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,
    val title: String,
    val summary: String,
    val detailJson: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS"
)

@Entity(tableName = "device_aliases")
data class DeviceAliasEntity(
    @PrimaryKey val ip: String,
    val mac: String = "",
    val customName: String,
    val category: String = "OTHER",
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
