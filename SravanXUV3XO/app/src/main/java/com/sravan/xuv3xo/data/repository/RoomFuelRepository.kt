package com.sravan.xuv3xo.data.repository

import androidx.room.withTransaction
import com.sravan.xuv3xo.data.local.AppDatabase
import com.sravan.xuv3xo.data.local.FuelEntryEntity
import com.sravan.xuv3xo.domain.model.FuelEntry
import com.sravan.xuv3xo.domain.repository.FuelRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.map

class RoomFuelRepository @Inject constructor(private val database: AppDatabase) : FuelRepository {
    override fun observeEntries() = database.fuelDao().observeAll().map { entries -> entries.map { it.toModel() } }

    override suspend fun save(entry: FuelEntry, isNew: Boolean) {
        database.withTransaction {
            val dao = database.fuelDao()
            val existing = dao.all()
            if (!isNew && existing.none { it.id == entry.id }) {
                throw IllegalArgumentException("This fuel entry no longer exists.")
            }
            val all = (existing.filterNot { it.id == entry.id }.map { it.toModel() } + entry)
                .sortedWith(compareBy<FuelEntry> { it.date }.thenBy { it.odometer }.thenBy { it.id })
            if (all.zipWithNext().any { (a, b) -> a.odometer >= b.odometer }) {
                throw IllegalArgumentException("Odometer readings must increase with the fuel dates; duplicate readings are not allowed.")
            }
            try {
                all.fold(0L) { sum, item -> Math.addExact(sum, item.millilitres) }
                all.fold(0L) { sum, item -> Math.addExact(sum, item.totalPaise) }
            } catch (_: ArithmeticException) {
                throw IllegalArgumentException("The fuel totals are too large to store.")
            }
            if (isNew) dao.insert(entry.toEntity()) else if (dao.update(entry.toEntity()) != 1) {
                throw IllegalArgumentException("This fuel entry no longer exists.")
            }
        }
    }

    override suspend fun delete(id: String) {
        if (database.fuelDao().delete(id) != 1) throw IllegalArgumentException("This fuel entry no longer exists.")
    }
}

private fun FuelEntryEntity.toModel() = FuelEntry(
    id, date, odometer, millilitres, pricePerLitrePaise, totalPaise, isFullTank, station, notes,
)

private fun FuelEntry.toEntity() = FuelEntryEntity(
    id, date, odometer, millilitres, pricePerLitrePaise, totalPaise, isFullTank, station, notes,
)
