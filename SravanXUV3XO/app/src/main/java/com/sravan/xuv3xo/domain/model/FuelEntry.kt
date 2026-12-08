package com.sravan.xuv3xo.domain.model

data class FuelEntry(
    val id: String,
    val date: Long,
    val odometer: Long,
    val millilitres: Long,
    val pricePerLitrePaise: Long,
    val totalPaise: Long,
    val isFullTank: Boolean,
    val station: String?,
    val notes: String?,
)
