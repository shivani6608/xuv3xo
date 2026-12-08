package com.sravan.xuv3xo.domain.usecase

import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import javax.inject.Inject

data class VehicleInput(
    val registration: String,
    val purchaseDate: String,
    val odometer: String,
)

data class ValidatedVehicleInput(
    val registration: String?,
    val purchaseDate: Long?,
    val odometer: Long,
)

sealed interface VehicleValidation {
    data class Valid(val input: ValidatedVehicleInput) : VehicleValidation
    data class Invalid(val message: String) : VehicleValidation
}

class ValidateVehicle @Inject constructor() {
    fun validate(input: VehicleInput): VehicleValidation {
        val odometerText = input.odometer.trim()
        val odometer = odometerText.toLongOrNull()
        if (odometerText.isEmpty() || odometerText.any { it !in '0'..'9' } || odometer == null) {
            return VehicleValidation.Invalid("Enter a valid non-negative odometer reading in kilometres.")
        }
        val dateText = input.purchaseDate.trim()
        val date = if (dateText.isEmpty()) null else {
            try {
                LocalDate.parse(dateText, DateTimeFormatter.ISO_LOCAL_DATE.withResolverStyle(ResolverStyle.STRICT))
            } catch (_: DateTimeException) {
                return VehicleValidation.Invalid("Enter a valid purchase date in YYYY-MM-DD format.")
            }
        }
        if (date != null && date > LocalDate.now(ZoneOffset.UTC)) {
            return VehicleValidation.Invalid("Purchase date cannot be in the future.")
        }
        val epoch = try {
            date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        } catch (_: ArithmeticException) {
            return VehicleValidation.Invalid("Purchase date is outside the supported range.")
        }
        return VehicleValidation.Valid(
            ValidatedVehicleInput(input.registration.trim().ifEmpty { null }, epoch, odometer),
        )
    }
}
