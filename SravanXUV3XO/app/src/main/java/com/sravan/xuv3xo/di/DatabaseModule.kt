package com.sravan.xuv3xo.di

import android.content.Context
import androidx.room.Room
import com.sravan.xuv3xo.data.local.AppDatabase
import com.sravan.xuv3xo.data.repository.RoomVehicleRepository
import com.sravan.xuv3xo.data.repository.RoomFuelRepository
import com.sravan.xuv3xo.domain.repository.FuelRepository
import com.sravan.xuv3xo.domain.repository.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "garage.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun vehicleRepository(repository: RoomVehicleRepository): VehicleRepository

    @Binds
    @Singleton
    abstract fun fuelRepository(repository: RoomFuelRepository): FuelRepository
}
