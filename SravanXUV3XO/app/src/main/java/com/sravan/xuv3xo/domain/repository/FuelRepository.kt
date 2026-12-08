package com.sravan.xuv3xo.domain.repository

import com.sravan.xuv3xo.domain.model.FuelEntry
import kotlinx.coroutines.flow.Flow

interface FuelRepository {
    fun observeEntries(): Flow<List<FuelEntry>>
    suspend fun save(entry: FuelEntry, isNew: Boolean)
    suspend fun delete(id: String)
}
