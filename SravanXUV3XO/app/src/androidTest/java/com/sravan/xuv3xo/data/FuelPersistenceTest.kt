package com.sravan.xuv3xo.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sravan.xuv3xo.data.local.AppDatabase
import com.sravan.xuv3xo.data.repository.RoomFuelRepository
import com.sravan.xuv3xo.domain.model.FuelEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FuelPersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "fuel-migration-test.db"

    @After
    fun cleanup() { context.deleteDatabase(name) }

    @Test
    fun migrationPreservesVehicleAndFuelCrudValidatesOdometer() = runBlocking {
        val path = context.getDatabasePath(name)
        path.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            old.execSQL("""CREATE TABLE vehicles (
                id INTEGER NOT NULL PRIMARY KEY, make TEXT NOT NULL, model TEXT NOT NULL,
                variant TEXT NOT NULL, fuelType TEXT NOT NULL, transmission TEXT NOT NULL,
                color TEXT NOT NULL, registrationNumber TEXT, purchaseDate INTEGER,
                currentOdometer INTEGER NOT NULL, createdAt INTEGER NOT NULL)""")
            old.execSQL("""INSERT INTO vehicles VALUES
                (1, 'Mahindra', 'XUV 3XO', 'REVX A', 'Petrol', 'Manual', 'Tango Red', NULL, NULL, 1000, 123)""")
            old.version = 1
        }
        val database = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(AppDatabase.MIGRATION_1_2).build()
        try {
            assertEquals(1000L, database.vehicleDao().observeVehicle().first()!!.currentOdometer)
            val repository = RoomFuelRepository(database)
            val first = FuelEntry("1", 1, 1000, 30_000, 10_000, 300_000, true, null, null)
            val second = first.copy(id = "2", date = 2, odometer = 1400)
            repository.save(first, true)
            repository.save(second, true)
            try {
                repository.save(second.copy(odometer = 900), false)
                fail("A decreasing odometer should be rejected")
            } catch (_: IllegalArgumentException) {
                assertEquals(second, repository.observeEntries().first().last())
            }
            repository.save(second.copy(odometer = 1450), false)
            repository.delete(first.id)
            assertEquals(1450L, repository.observeEntries().first().single().odometer)
            database.close()
            val reopened = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_1_2).build()
            try {
                assertEquals(1450L, RoomFuelRepository(reopened).observeEntries().first().single().odometer)
                assertTrue(reopened.vehicleDao().observeVehicle().first() != null)
            } finally {
                reopened.close()
            }
        } finally {
            if (database.isOpen) database.close()
        }
    }
}
