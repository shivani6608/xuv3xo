package com.sravan.xuv3xo.domain.model

data class Vehicle(
    val make: String = "Mahindra",
    val model: String = "XUV 3XO",
    val variant: String = "REVX A",
    val fuelType: String = "Petrol",
    val transmission: String = "Manual",
    val color: String = "Tango Red",
    val registrationNumber: String?,
    val purchaseDate: Long?,
    val currentOdometer: Long,
    val createdAt: Long,
)
