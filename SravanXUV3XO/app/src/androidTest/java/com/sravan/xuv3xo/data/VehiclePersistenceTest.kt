package com.sravan.xuv3xo.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sravan.xuv3xo.data.local.AppDatabase
import com.sravan.xuv3xo.data.repository.RoomVehicleRepository
import com.sravan.xuv3xo.domain.model.Vehicle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VehiclePersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "vehicle-persistence-test.db"

    @After
    fun cleanup() { context.deleteDatabase(name) }

    @Test
    fun profileSurvivesReopeningAndCanBeUpdated() = runBlocking {
        val vehicle = Vehicle(registrationNumber = null, purchaseDate = null, currentOdometer = 12, createdAt = 123)
        val db = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        val repository = RoomVehicleRepository(db)
        assertNull(repository.observeVehicle().first())
        repository.saveVehicle(vehicle)
        repository.saveVehicle(vehicle.copy(currentOdometer = 25))
        db.close()
        val reopened = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        try {
            assertEquals(vehicle.copy(currentOdometer = 25), RoomVehicleRepository(reopened).observeVehicle().first())
        } finally {
            reopened.close()
        }
    }
}
