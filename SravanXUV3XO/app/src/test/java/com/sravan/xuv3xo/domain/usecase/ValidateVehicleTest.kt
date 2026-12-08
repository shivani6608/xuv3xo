package com.sravan.xuv3xo.domain.usecase

import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateVehicleTest {
    private val validator = ValidateVehicle()

    @Test
    fun `accepts optional fields and zero odometer`() {
        val result = validator.validate(VehicleInput("  ", "", "0")) as VehicleValidation.Valid
        assertEquals(ValidatedVehicleInput(null, null, 0), result.input)
    }

    @Test
    fun `normalizes registration and converts purchase date at utc midnight`() {
        val result = validator.validate(VehicleInput("  TS 01 AB 1234  ", "2024-02-29", "1234")) as VehicleValidation.Valid
        assertEquals("TS 01 AB 1234", result.input.registration)
        assertEquals(LocalDate.of(2024, 2, 29).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), result.input.purchaseDate)
        assertEquals(1234L, result.input.odometer)
    }

    @Test
    fun `rejects invalid odometer readings`() {
        for (value in listOf("", "-1", "1.5", "+1", "999999999999999999999999")) {
            assertTrue(value, validator.validate(VehicleInput("", "", value)) is VehicleValidation.Invalid)
        }
    }

    @Test
    fun `rejects impossible and future dates`() {
        for (date in listOf("2023-02-29", "2024-13-01", "01-01-2024", LocalDate.now(ZoneOffset.UTC).plusDays(1).toString())) {
            assertTrue(date, validator.validate(VehicleInput("", date, "1")) is VehicleValidation.Invalid)
        }
    }
}
