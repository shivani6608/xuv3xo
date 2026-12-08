package com.sravan.xuv3xo.feature.fuel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sravan.xuv3xo.domain.model.FuelEntry

@Composable
fun FuelScreen(
    state: FuelState,
    operation: FuelOperation,
    onAdd: () -> Unit,
    onEdit: (FuelEntry) -> Unit,
    onDelete: (FuelEntry) -> Unit,
    onBack: () -> Unit,
) {
    var deleting by remember { mutableStateOf<FuelEntry?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Fuel & mileage", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onAdd, enabled = !operation.busy, modifier = Modifier.fillMaxWidth()) { Text("Add fuel") }
        when (state) {
            FuelState.Loading -> Text("Loading fuel records…")
            is FuelState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
            is FuelState.Ready -> {
                val entries = state.entries
                val measurements = state.measurements
                val average = state.averageMileage
                Text("Last measured mileage: ${measurements.lastOrNull()?.let { mileage(it.kmPerLitre) } ?: "Not enough full tanks"}")
                Text("Long-term average: ${average?.let(::mileage) ?: "Not enough full tanks"}")
                Text("Last measured fuel cost: ${measurements.lastOrNull()?.let { costPerKm(it.rupeesPerKm) } ?: "Not enough full tanks"}")
                Text("Mileage is measured between full tanks, including partial refills in between.")
                if (measurements.isNotEmpty()) {
                    Text("Mileage history", style = MaterialTheme.typography.titleLarge)
                    val max = measurements.maxOf { it.kmPerLitre }
                    measurements.takeLast(6).forEach {
                        ChartBar("${fuelDate(it.date)} · ${mileage(it.kmPerLitre)}", it.kmPerLitre / max)
                    }
                }
                val months = state.months
                if (months.isNotEmpty()) {
                    Text("Monthly fuel report", style = MaterialTheme.typography.titleLarge)
                    val max = months.maxOf { it.totalPaise }.toDouble()
                    months.forEach {
                        ChartBar("${it.month} · ₹${rupees(it.totalPaise)} · ${litres(it.millilitres)} L", it.totalPaise / max)
                    }
                }
                Text("Fuel history", style = MaterialTheme.typography.titleLarge)
                if (entries.isEmpty()) Text("No fuel records yet.")
                entries.asReversed().forEach { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${fuelDate(entry.date)} · ${entry.odometer} km", style = MaterialTheme.typography.titleMedium)
                            Text("${litres(entry.millilitres)} L · ₹${rupees(entry.pricePerLitrePaise)}/L · ₹${rupees(entry.totalPaise)}")
                            Text(if (entry.isFullTank) "Full tank" else "Partial refill")
                            entry.station?.let { Text("Station: $it") }
                            entry.notes?.let { Text("Notes: $it") }
                            Row {
                                TextButton(onClick = { onEdit(entry) }, enabled = !operation.busy) { Text("Edit") }
                                TextButton(onClick = { deleting = entry }, enabled = !operation.busy) { Text("Delete") }
                            }
                        }
                    }
                }
            }
        }
        operation.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = onBack, enabled = !operation.busy, modifier = Modifier.fillMaxWidth()) { Text("Back to dashboard") }
    }
    deleting?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete fuel entry?") },
            text = { Text("This permanently removes the entry and recalculates mileage.") },
            confirmButton = {
                TextButton(onClick = { deleting = null; onDelete(entry) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ChartBar(label: String, fraction: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Box(
            Modifier.fillMaxWidth(fraction.toFloat().coerceIn(0.02f, 1f))
                .height(8.dp).background(MaterialTheme.colorScheme.primary),
        )
    }
}
