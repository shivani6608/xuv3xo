package com.sravan.xuv3xo.domain.usecase

import com.sravan.xuv3xo.domain.model.FuelEntry
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelCalculationsTest {
    private fun entry(id: String, date: String, odometer: Long, ml: Long, full: Boolean, paise: Long = ml * 10) =
        FuelEntry(id, LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), odometer, ml, 10_000, paise, full, null, null)

    @Test
    fun `partial refills are included between full tanks but the initial full tank is excluded`() {
        val entries = listOf(
            entry("1", "2024-01-01", 1000, 35_000, true),
            entry("2", "2024-01-05", 1100, 10_000, false),
            entry("3", "2024-02-01", 1420, 20_000, true),
        )
        val measurement = FuelCalculations.mileage(entries.reversed()).single()
        assertEquals(14.0, measurement.kmPerLitre, 0.0001)
        assertEquals(30_000L, measurement.millilitres)
        assertEquals(300_000L, measurement.totalPaise)
        assertEquals(3000.0 / 420, measurement.rupeesPerKm, 0.0001)
    }

    @Test
    fun `partial refills and a single full tank do not yield a measurement`() {
        val result = FuelCalculations.mileage(listOf(
            entry("1", "2024-01-01", 100, 10_000, false),
            entry("2", "2024-01-02", 200, 30_000, true),
            entry("3", "2024-01-03", 300, 10_000, false),
        ))
        assertTrue(result.isEmpty())
        assertNull(FuelCalculations.averageMileage(result))
    }

    @Test
    fun `invalid odometer breaks the interval rather than reporting false mileage`() {
        val result = FuelCalculations.mileage(listOf(
            entry("1", "2024-01-01", 1000, 30_000, true),
            entry("2", "2024-01-02", 900, 10_000, false),
            entry("3", "2024-01-03", 1200, 30_000, true),
        ))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `average is weighted by distance and fuel and monthly totals are grouped in utc`() {
        val records = listOf(
            entry("1", "2024-01-01", 1000, 30_000, true),
            entry("2", "2024-01-02", 1300, 20_000, true),
            entry("3", "2024-02-01", 1400, 20_000, true),
        )
        val measurements = FuelCalculations.mileage(records)
        assertEquals(10.0, FuelCalculations.averageMileage(measurements)!!, 0.0001)
        val months = FuelCalculations.monthly(records)
        assertEquals("2024-02", months[0].month.toString())
        assertEquals(50_000L, months[1].millilitres)
        assertEquals(500_000L, months[1].totalPaise)
    }
}
