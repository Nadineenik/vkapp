package com.nadinee.vkapp.domain.repository

import com.nadinee.vkapp.domain.model.DomainAppInfo
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    suspend fun getApps(): List<DomainAppInfo>
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>
    fun observeAppDetails(id: String): Flow<DomainAppInfo?>
    suspend fun toggleWishlist(id: String)
    suspend fun saveAppDetailsToDb(app: DomainAppInfo)
}
