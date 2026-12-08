package com.sravan.xuv3xo.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sravan.xuv3xo.domain.model.Vehicle
import com.sravan.xuv3xo.feature.fuel.FuelState
import com.sravan.xuv3xo.feature.fuel.mileage
import com.sravan.xuv3xo.feature.fuel.rupees
import java.time.YearMonth
import java.time.ZoneOffset

@Composable
fun DashboardScreen(vehicle: Vehicle, fuelState: FuelState, onFuel: () -> Unit, onEdit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR GARAGE", style = MaterialTheme.typography.labelLarge)
                Text("${vehicle.make} ${vehicle.model}", style = MaterialTheme.typography.headlineMedium)
                Text("${vehicle.variant} · ${vehicle.fuelType} · ${vehicle.transmission} · ${vehicle.color}")
                vehicle.registrationNumber?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
            }
        }
        val ready = fuelState as? FuelState.Ready
        val odometer = maxOf(vehicle.currentOdometer, ready?.latestOdometer ?: vehicle.currentOdometer)
        DashboardCard("Odometer", "$odometer km")
        DashboardCard("Last measured mileage", when (fuelState) {
            FuelState.Loading -> "Loading…"
            is FuelState.Error -> "Unable to load fuel records"
            is FuelState.Ready -> fuelState.measurements.lastOrNull()?.let { mileage(it.kmPerLitre) } ?: "Not enough full tanks"
        })
        DashboardCard("Fuel this month", when (fuelState) {
            FuelState.Loading -> "Loading…"
            is FuelState.Error -> "Unable to load fuel records"
            is FuelState.Ready -> {
                val month = fuelState.months.firstOrNull { it.month == YearMonth.now(ZoneOffset.UTC) }
                month?.let { "₹${rupees(it.totalPaise)}" } ?: "No fuel recorded this month"
            }
        })
        DashboardCard("Monthly expenses", "Expense tracking is not available yet")
        DashboardCard("Maintenance and reminders", "Maintenance tracking is not available yet")
        OutlinedButton(onClick = onFuel, modifier = Modifier.fillMaxWidth()) { Text("Fuel and mileage") }
        OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Edit vehicle profile") }
    }
}

@Composable
private fun DashboardCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
