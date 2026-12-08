package com.sravan.xuv3xo.feature.fuel

import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

fun fuelDate(date: Long): String = Instant.ofEpochMilli(date).atZone(ZoneOffset.UTC).toLocalDate().toString()
fun litres(millilitres: Long): String = BigDecimal.valueOf(millilitres, 3).stripTrailingZeros().toPlainString()
fun rupees(paise: Long): String = BigDecimal.valueOf(paise, 2).toPlainString()
fun mileage(value: Double): String = String.format(Locale.getDefault(), "%.2f km/L", value)
fun costPerKm(value: Double): String = String.format(Locale.getDefault(), "₹%.2f/km", value)
