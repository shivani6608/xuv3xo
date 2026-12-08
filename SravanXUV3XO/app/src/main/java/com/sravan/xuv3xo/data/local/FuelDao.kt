package com.sravan.xuv3xo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelDao {
    @Query("SELECT * FROM fuel_entries ORDER BY date, odometer, id")
    fun observeAll(): Flow<List<FuelEntryEntity>>

    @Query("SELECT * FROM fuel_entries ORDER BY date, odometer, id")
    suspend fun all(): List<FuelEntryEntity>

    @Insert
    suspend fun insert(entry: FuelEntryEntity)

    @Update
    suspend fun update(entry: FuelEntryEntity): Int

    @Query("DELETE FROM fuel_entries WHERE id = :id")
    suspend fun delete(id: String): Int
}
