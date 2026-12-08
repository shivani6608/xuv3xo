package com.sravan.xuv3xo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fuel_entries")
data class FuelEntryEntity(
    @PrimaryKey val id: String,
    val date: Long,
    val odometer: Long,
    val millilitres: Long,
    val pricePerLitrePaise: Long,
    val totalPaise: Long,
    val isFullTank: Boolean,
    val station: String?,
    val notes: String?,
)
