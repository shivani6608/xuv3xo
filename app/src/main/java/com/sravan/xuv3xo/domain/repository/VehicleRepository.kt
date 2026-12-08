package com.sravan.xuv3xo.domain.repository

import com.sravan.xuv3xo.domain.model.Vehicle
import kotlinx.coroutines.flow.Flow

interface VehicleRepository {
    fun observeVehicle(): Flow<Vehicle?>
    suspend fun saveVehicle(vehicle: Vehicle)
}
