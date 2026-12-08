package com.sravan.xuv3xo.domain.usecase

import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateFuelTest {
    private val validator = ValidateFuel()
    private val input = FuelInput("2024-01-01", "1234", "12.345", "100.25", true, " Station ", " Note ")

    @Test
    fun `money is rounded to paise and input is normalized`() {
        val entry = (validator.validate(input, "id") as FuelValidation.Valid).entry
        assertEquals(12_345L, entry.millilitres)
        assertEquals(10_025L, entry.pricePerLitrePaise)
        assertEquals(123_759L, entry.totalPaise)
        assertEquals("Station", entry.station)
        assertEquals("id", entry.id)
    }

    @Test
    fun `rejects invalid quantities, price, dates and odometer`() {
        val invalid = listOf(
            input.copy(odometer = "-1"),
            input.copy(litres = "0"),
            input.copy(litres = "1.2345"),
            input.copy(pricePerLitre = "1.001"),
            input.copy(pricePerLitre = "99999999999999999999999"),
            input.copy(date = "2024-02-30"),
            input.copy(date = LocalDate.now(ZoneOffset.UTC).plusDays(1).toString()),
        )
        invalid.forEach { assertTrue(validator.validate(it) is FuelValidation.Invalid) }
    }
}
