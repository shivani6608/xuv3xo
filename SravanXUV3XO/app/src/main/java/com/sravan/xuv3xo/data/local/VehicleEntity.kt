package com.sravan.xuv3xo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: Int = 1,
    val make: String,
    val model: String,
    val variant: String,
    val fuelType: String,
    val transmission: String,
    val color: String,
    val registrationNumber: String?,
    val purchaseDate: Long?,
    val currentOdometer: Long,
    val createdAt: Long,
)
