package com.sravan.xuv3xo.domain.usecase

import com.sravan.xuv3xo.domain.model.FuelEntry
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID
import javax.inject.Inject

data class FuelInput(
    val date: String,
    val odometer: String,
    val litres: String,
    val pricePerLitre: String,
    val fullTank: Boolean,
    val station: String,
    val notes: String,
)

sealed interface FuelValidation {
    data class Valid(val entry: FuelEntry) : FuelValidation
    data class Invalid(val message: String) : FuelValidation
}

class ValidateFuel @Inject constructor() {
    fun validate(input: FuelInput, id: String? = null): FuelValidation {
        val date = try {
            LocalDate.parse(input.date.trim())
        } catch (_: DateTimeException) {
            return FuelValidation.Invalid("Enter a valid date in YYYY-MM-DD format.")
        }
        if (date > LocalDate.now(ZoneOffset.UTC)) return FuelValidation.Invalid("Fuel date cannot be in the future.")
        val epoch = try {
            date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        } catch (_: ArithmeticException) {
            return FuelValidation.Invalid("Fuel date is outside the supported range.")
        }
        val odometer = input.odometer.trim().let { text ->
            if (text.isEmpty() || text.any { it !in '0'..'9' }) null else text.toLongOrNull()
        } ?: return FuelValidation.Invalid("Enter a valid non-negative odometer reading.")
        val millilitres = scaledPositive(input.litres, 3)
            ?: return FuelValidation.Invalid("Enter litres greater than zero, with at most three decimal places.")
        val price = scaledPositive(input.pricePerLitre, 2)
            ?: return FuelValidation.Invalid("Enter a price greater than zero, with at most two decimal places.")
        val total = try {
            BigDecimal.valueOf(millilitres).multiply(BigDecimal.valueOf(price))
                .divide(BigDecimal.valueOf(1000), 0, RoundingMode.HALF_UP).longValueExact()
        } catch (_: ArithmeticException) {
            return FuelValidation.Invalid("Fuel amount is too large.")
        }
        if (total <= 0) return FuelValidation.Invalid("Fuel amount must be at least one paise.")
        return FuelValidation.Valid(
            FuelEntry(
                id = id ?: UUID.randomUUID().toString(),
                date = epoch,
                odometer = odometer,
                millilitres = millilitres,
                pricePerLitrePaise = price,
                totalPaise = total,
                isFullTank = input.fullTank,
                station = input.station.trim().ifEmpty { null },
                notes = input.notes.trim().ifEmpty { null },
            ),
        )
    }

    private fun scaledPositive(text: String, scale: Int): Long? {
        val value = text.trim()
        if (!value.matches(Regex("[0-9]+(\\.[0-9]{1,$scale})?"))) return null
        return try {
            BigDecimal(value).movePointRight(scale).longValueExact().takeIf { it > 0 }
        } catch (_: ArithmeticException) {
            null
        }
    }
}
