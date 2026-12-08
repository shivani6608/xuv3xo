package com.sravan.xuv3xo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [VehicleEntity::class, FuelEntryEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun fuelDao(): FuelDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `fuel_entries` (
                        `id` TEXT NOT NULL, `date` INTEGER NOT NULL, `odometer` INTEGER NOT NULL,
                        `millilitres` INTEGER NOT NULL, `pricePerLitrePaise` INTEGER NOT NULL,
                        `totalPaise` INTEGER NOT NULL, `isFullTank` INTEGER NOT NULL,
                        `station` TEXT, `notes` TEXT, PRIMARY KEY(`id`))""",
                )
            }
        }
    }
}
