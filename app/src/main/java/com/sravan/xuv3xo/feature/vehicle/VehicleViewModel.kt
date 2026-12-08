package com.sravan.xuv3xo.feature.vehicle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sravan.xuv3xo.domain.model.Vehicle
import com.sravan.xuv3xo.domain.repository.VehicleRepository
import com.sravan.xuv3xo.domain.usecase.ValidateVehicle
import com.sravan.xuv3xo.domain.usecase.VehicleInput
import com.sravan.xuv3xo.domain.usecase.VehicleValidation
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

sealed interface ProfileState {
    data object Loading : ProfileState
    data class Ready(val vehicle: Vehicle?) : ProfileState
    data class Error(val message: String) : ProfileState
}

data class SaveState(val saving: Boolean = false, val error: String? = null)

@HiltViewModel
class VehicleViewModel @Inject constructor(
    private val repository: VehicleRepository,
    private val validateVehicle: ValidateVehicle,
) : ViewModel() {
    val profile: StateFlow<ProfileState> = repository.observeVehicle()
        .map<Vehicle?, ProfileState> { ProfileState.Ready(it) }
        .catch { emit(ProfileState.Error("Unable to read the vehicle profile. Restart the app and try again.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileState.Loading)

    private val mutableSaveState = MutableStateFlow(SaveState())
    val saveState: StateFlow<SaveState> = mutableSaveState.asStateFlow()

    fun clearError() {
        mutableSaveState.value = SaveState()
    }

    fun save(input: VehicleInput, existing: Vehicle?, onSaved: () -> Unit) {
        if (mutableSaveState.value.saving) return
        when (val result = validateVehicle.validate(input)) {
            is VehicleValidation.Invalid -> mutableSaveState.value = SaveState(error = result.message)
            is VehicleValidation.Valid -> {
                mutableSaveState.value = SaveState(saving = true)
                viewModelScope.launch {
                    try {
                        val values = result.input
                        val vehicle = (existing ?: Vehicle(
                            registrationNumber = null,
                            purchaseDate = null,
                            currentOdometer = values.odometer,
                            createdAt = System.currentTimeMillis(),
                        )).copy(
                            registrationNumber = values.registration,
                            purchaseDate = values.purchaseDate,
                            currentOdometer = values.odometer,
                        )
                        repository.saveVehicle(vehicle)
                        mutableSaveState.value = SaveState()
                        onSaved()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        mutableSaveState.value = SaveState(error = "Unable to save the profile. Please try again.")
                    }
                }
            }
        }
    }
}
