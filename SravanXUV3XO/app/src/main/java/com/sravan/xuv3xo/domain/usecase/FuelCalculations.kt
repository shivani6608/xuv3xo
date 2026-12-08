package com.sravan.xuv3xo.domain.usecase

import com.sravan.xuv3xo.domain.model.FuelEntry
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset

data class MileageMeasurement(val date: Long, val distanceKm: Long, val millilitres: Long, val totalPaise: Long) {
    val kmPerLitre: Double get() = distanceKm.toDouble() * 1000 / millilitres
    val rupeesPerKm: Double get() = totalPaise.toDouble() / 100 / distanceKm
}

data class FuelMonth(val month: YearMonth, val millilitres: Long, val totalPaise: Long)

object FuelCalculations {
    fun mileage(entries: List<FuelEntry>): List<MileageMeasurement> {
        val ordered = entries.sortedWith(compareBy<FuelEntry> { it.date }.thenBy { it.odometer }.thenBy { it.id })
        val result = mutableListOf<MileageMeasurement>()
        var start: FuelEntry? = null
        var millilitres = 0L
        var totalPaise = 0L
        var previousOdometer: Long? = null
        for (entry in ordered) {
            if (entry.millilitres <= 0 || entry.odometer < 0 ||
                (previousOdometer != null && entry.odometer <= previousOdometer)
            ) {
                start = null
                millilitres = 0
                totalPaise = 0
                previousOdometer = entry.odometer
                continue
            }
            previousOdometer = entry.odometer
            val beginning = start
            if (beginning != null) {
                millilitres = Math.addExact(millilitres, entry.millilitres)
                totalPaise = Math.addExact(totalPaise, entry.totalPaise)
                if (entry.isFullTank) {
                    result += MileageMeasurement(entry.date, entry.odometer - beginning.odometer, millilitres, totalPaise)
                }
            }
            if (entry.isFullTank) {
                start = entry
                millilitres = 0
                totalPaise = 0
            }
        }
        return result
    }

    fun averageMileage(measurements: List<MileageMeasurement>): Double? {
        if (measurements.isEmpty()) return null
        val distance = measurements.sumOf { it.distanceKm.toDouble() }
        val litres = measurements.sumOf { it.millilitres.toDouble() } / 1000
        return distance / litres
    }

    fun monthly(entries: List<FuelEntry>): List<FuelMonth> = entries
        .groupBy { YearMonth.from(Instant.ofEpochMilli(it.date).atZone(ZoneOffset.UTC)) }
        .map { (month, values) ->
            FuelMonth(month, values.sumOf { it.millilitres }, values.sumOf { it.totalPaise })
        }
        .sortedByDescending { it.month }
}
