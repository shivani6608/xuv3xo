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

@Composable
fun DashboardScreen(vehicle: Vehicle, onEdit: () -> Unit) {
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
        DashboardCard("Odometer", "${vehicle.currentOdometer} km")
        DashboardCard("Last measured mileage", "No fuel records yet")
        DashboardCard("Monthly expenses", "Expense tracking is not available yet")
        DashboardCard("Maintenance and reminders", "Maintenance tracking is not available yet")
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
