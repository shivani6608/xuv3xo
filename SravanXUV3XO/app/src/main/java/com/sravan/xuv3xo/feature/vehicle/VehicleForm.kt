package com.sravan.xuv3xo.feature.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sravan.xuv3xo.domain.model.Vehicle
import com.sravan.xuv3xo.domain.usecase.VehicleInput
import java.time.Instant
import java.time.ZoneOffset

@Composable
fun VehicleForm(
    vehicle: Vehicle?,
    saveState: SaveState,
    onSave: (VehicleInput) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    var registration by rememberSaveable { mutableStateOf(vehicle?.registrationNumber.orEmpty()) }
    var date by rememberSaveable {
        mutableStateOf(vehicle?.purchaseDate?.let {
            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
        }.orEmpty())
    }
    var odometer by rememberSaveable { mutableStateOf(vehicle?.currentOdometer?.toString().orEmpty()) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            if (vehicle == null) "Set up your garage" else "Edit vehicle profile",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text("Mahindra XUV 3XO · REVX A", style = MaterialTheme.typography.titleLarge)
        Text("Petrol · Manual · Tango Red")
        Text("Your information stays on this device. Enter your current odometer; the other details are optional.")
        OutlinedTextField(
            value = registration, onValueChange = { registration = it }, label = { Text("Registration number (optional)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        OutlinedTextField(
            value = date, onValueChange = { date = it }, label = { Text("Purchase date (YYYY-MM-DD, optional)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        OutlinedTextField(
            value = odometer, onValueChange = { odometer = it }, label = { Text("Current odometer (km)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        saveState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { onSave(VehicleInput(registration, date, odometer)) },
            enabled = !saveState.saving,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) { Text(if (saveState.saving) "Saving…" else "Save profile") }
        if (onCancel != null) {
            TextButton(onClick = onCancel, enabled = !saveState.saving) { Text("Cancel") }
        }
    }
}
