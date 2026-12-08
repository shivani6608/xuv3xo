package com.sravan.xuv3xo.feature.fuel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sravan.xuv3xo.domain.model.FuelEntry
import com.sravan.xuv3xo.domain.usecase.FuelInput
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun FuelForm(entry: FuelEntry?, operation: FuelOperation, onSave: (FuelInput) -> Unit, onCancel: () -> Unit) {
    var date by rememberSaveable(entry?.id) { mutableStateOf(entry?.date?.let(::fuelDate) ?: LocalDate.now(ZoneOffset.UTC).toString()) }
    var odometer by rememberSaveable(entry?.id) { mutableStateOf(entry?.odometer?.toString().orEmpty()) }
    var quantity by rememberSaveable(entry?.id) { mutableStateOf(entry?.millilitres?.let(::litres).orEmpty()) }
    var price by rememberSaveable(entry?.id) { mutableStateOf(entry?.pricePerLitrePaise?.let(::rupees).orEmpty()) }
    var full by rememberSaveable(entry?.id) { mutableStateOf(entry?.isFullTank ?: false) }
    var station by rememberSaveable(entry?.id) { mutableStateOf(entry?.station.orEmpty()) }
    var notes by rememberSaveable(entry?.id) { mutableStateOf(entry?.notes.orEmpty()) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(if (entry == null) "Add fuel" else "Edit fuel", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(odometer, { odometer = it }, label = { Text("Odometer (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(quantity, { quantity = it }, label = { Text("Litres") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(price, { price = it }, label = { Text("Price per litre (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(
            modifier = Modifier.fillMaxWidth().toggleable(value = full, role = Role.Checkbox, onValueChange = { full = it }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = full, onCheckedChange = null)
            Text("Filled to full tank")
        }
        OutlinedTextField(station, { station = it }, label = { Text("Fuel station (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(notes, { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
        Text("Total is calculated from litres and price. Use a full tank only when the tank was actually filled.")
        operation.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { onSave(FuelInput(date, odometer, quantity, price, full, station, notes)) }, enabled = !operation.busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (operation.busy) "Saving…" else "Save fuel")
        }
        TextButton(onClick = onCancel, enabled = !operation.busy) { Text("Cancel") }
    }
}
