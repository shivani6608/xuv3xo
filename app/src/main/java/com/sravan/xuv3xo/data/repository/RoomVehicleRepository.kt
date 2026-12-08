package com.sravan.xuv3xo.data.repository

import androidx.room.withTransaction
import com.sravan.xuv3xo.data.local.AppDatabase
import com.sravan.xuv3xo.data.local.VehicleEntity
import com.sravan.xuv3xo.domain.model.Vehicle
import com.sravan.xuv3xo.domain.repository.VehicleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomVehicleRepository @Inject constructor(
    private val database: AppDatabase,
) : VehicleRepository {
    override fun observeVehicle(): Flow<Vehicle?> = database.vehicleDao().observeVehicle().map { entity ->
        entity?.let {
            Vehicle(
                make = it.make, model = it.model, variant = it.variant, fuelType = it.fuelType,
                transmission = it.transmission, color = it.color, registrationNumber = it.registrationNumber,
                purchaseDate = it.purchaseDate, currentOdometer = it.currentOdometer, createdAt = it.createdAt,
            )
        }
    }

    override suspend fun saveVehicle(vehicle: Vehicle) {
        val entity = VehicleEntity(
            make = vehicle.make, model = vehicle.model, variant = vehicle.variant, fuelType = vehicle.fuelType,
            transmission = vehicle.transmission, color = vehicle.color, registrationNumber = vehicle.registrationNumber,
            purchaseDate = vehicle.purchaseDate, currentOdometer = vehicle.currentOdometer, createdAt = vehicle.createdAt,
        )
        database.withTransaction {
            val dao = database.vehicleDao()
            if (dao.insert(entity) == -1L) dao.update(entity)
        }
    }
}
