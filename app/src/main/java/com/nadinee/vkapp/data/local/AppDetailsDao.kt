package com.nadinee.vkapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDetailsDao {

    // Возвращаем Flow, чтобы UI автоматически обновлялся при изменении БД
    @Query("SELECT * FROM app_details WHERE id = :id")
    fun getAppDetails(id: String): Flow<AppDetailsEntity?>

    @Query("UPDATE app_details SET isInWishlist = :isInWishlist WHERE id = :id")
    suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean)

    // Понадобится для сохранения данных, пришедших из сети, в БД
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertAppDetails(entity: AppDetailsEntity)
}