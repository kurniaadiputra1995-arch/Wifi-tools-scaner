package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allHistory: Flow<List<ScanHistoryEntity>> = appDao.getAllHistory()
    val allAliases: Flow<List<DeviceAliasEntity>> = appDao.getAllAliases()

    suspend fun saveHistory(
        type: String,
        title: String,
        summary: String,
        detailJson: String = "",
        status: String = "SUCCESS"
    ) {
        appDao.insertHistory(
            ScanHistoryEntity(
                type = type,
                title = title,
                summary = summary,
                detailJson = detailJson,
                status = status
            )
        )
    }

    suspend fun deleteHistory(id: Int) = appDao.deleteHistoryById(id)

    suspend fun clearHistory() = appDao.clearAllHistory()

    suspend fun saveAlias(ip: String, mac: String, customName: String, category: String, notes: String) {
        appDao.insertOrUpdateAlias(
            DeviceAliasEntity(
                ip = ip,
                mac = mac,
                customName = customName,
                category = category,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getAliasForIp(ip: String): DeviceAliasEntity? = appDao.getAliasByIp(ip)

    suspend fun deleteAlias(ip: String) = appDao.deleteAliasByIp(ip)
}
