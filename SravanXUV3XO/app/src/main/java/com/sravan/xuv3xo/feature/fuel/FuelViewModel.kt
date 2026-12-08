package com.sravan.xuv3xo.feature.fuel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sravan.xuv3xo.domain.model.FuelEntry
import com.sravan.xuv3xo.domain.repository.FuelRepository
import com.sravan.xuv3xo.domain.usecase.FuelInput
import com.sravan.xuv3xo.domain.usecase.FuelCalculations
import com.sravan.xuv3xo.domain.usecase.FuelMonth
import com.sravan.xuv3xo.domain.usecase.FuelValidation
import com.sravan.xuv3xo.domain.usecase.MileageMeasurement
import com.sravan.xuv3xo.domain.usecase.ValidateFuel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FuelState {
    data object Loading : FuelState
    data class Ready(
        val entries: List<FuelEntry>,
        val measurements: List<MileageMeasurement>,
        val averageMileage: Double?,
        val months: List<FuelMonth>,
        val latestOdometer: Long?,
    ) : FuelState
    data class Error(val message: String) : FuelState
}

data class FuelOperation(val busy: Boolean = false, val error: String? = null)

@HiltViewModel
class FuelViewModel @Inject constructor(
    private val repository: FuelRepository,
    private val validator: ValidateFuel,
) : ViewModel() {
    val state: StateFlow<FuelState> = repository.observeEntries()
        .map<List<FuelEntry>, FuelState> { entries ->
            val measurements = FuelCalculations.mileage(entries)
            FuelState.Ready(
                entries = entries,
                measurements = measurements,
                averageMileage = FuelCalculations.averageMileage(measurements),
                months = FuelCalculations.monthly(entries),
                latestOdometer = entries.maxOfOrNull { it.odometer },
            )
        }
        .catch { emit(FuelState.Error("Unable to read fuel records. Restart the app and try again.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FuelState.Loading)

    private val mutableOperation = MutableStateFlow(FuelOperation())
    val operation = mutableOperation.asStateFlow()

    fun clearError() { mutableOperation.value = FuelOperation() }

    fun save(input: FuelInput, entry: FuelEntry?, onSaved: () -> Unit) {
        if (mutableOperation.value.busy) return
        when (val result = validator.validate(input, entry?.id)) {
            is FuelValidation.Invalid -> mutableOperation.value = FuelOperation(error = result.message)
            is FuelValidation.Valid -> runOperation(onSaved) {
                repository.save(result.entry, isNew = entry == null)
            }
        }
    }

    fun delete(entry: FuelEntry, onDeleted: () -> Unit) {
        if (!mutableOperation.value.busy) runOperation(onDeleted) { repository.delete(entry.id) }
    }

    private fun runOperation(onSuccess: () -> Unit, operation: suspend () -> Unit) {
        mutableOperation.value = FuelOperation(busy = true)
        viewModelScope.launch {
            try {
                operation()
                mutableOperation.value = FuelOperation()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                mutableOperation.value = FuelOperation(error = e.message ?: "Invalid fuel record.")
            } catch (e: Exception) {
                mutableOperation.value = FuelOperation(error = "Unable to update fuel records. Please try again.")
            }
        }
    }
}
