package com.sravan.xuv3xo.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sravan.xuv3xo.feature.dashboard.DashboardScreen
import com.sravan.xuv3xo.feature.fuel.FuelForm
import com.sravan.xuv3xo.feature.fuel.FuelScreen
import com.sravan.xuv3xo.feature.fuel.FuelState
import com.sravan.xuv3xo.feature.fuel.FuelViewModel
import com.sravan.xuv3xo.feature.vehicle.ProfileState
import com.sravan.xuv3xo.feature.vehicle.VehicleForm
import com.sravan.xuv3xo.feature.vehicle.VehicleViewModel

@Composable
fun GarageApp(viewModel: VehicleViewModel = hiltViewModel()) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (val state = profile) {
            ProfileState.Loading -> Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is ProfileState.Error -> Text(state.message, modifier = Modifier.padding(24.dp))
            is ProfileState.Ready -> {
                val vehicle = state.vehicle
                if (vehicle == null) {
                    VehicleForm(null, saveState, onSave = { viewModel.save(it, null) {} })
                } else {
                    val navController = rememberNavController()
                    val fuelViewModel: FuelViewModel = hiltViewModel()
                    val fuelState by fuelViewModel.state.collectAsStateWithLifecycle()
                    val fuelOperation by fuelViewModel.operation.collectAsStateWithLifecycle()
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            DashboardScreen(vehicle, fuelState, onFuel = {
                                fuelViewModel.clearError()
                                navController.navigate("fuel")
                            }, onEdit = {
                                viewModel.clearError()
                                navController.navigate("profile")
                            })
                        }
                        composable("fuel") {
                            FuelScreen(
                                state = fuelState,
                                operation = fuelOperation,
                                onAdd = { fuelViewModel.clearError(); navController.navigate("fuel/add") },
                                onEdit = { fuelViewModel.clearError(); navController.navigate("fuel/edit/${it.id}") },
                                onDelete = { fuelViewModel.delete(it) {} },
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("fuel/add") {
                            FuelForm(null, fuelOperation, onSave = {
                                fuelViewModel.save(it, null) { navController.popBackStack() }
                            }, onCancel = { navController.popBackStack() })
                        }
                        composable("fuel/edit/{id}") { backStackEntry ->
                            val entries = (fuelState as? FuelState.Ready)?.entries
                            val entry = entries?.find { it.id == backStackEntry.arguments?.getString("id") }
                            if (entry == null) {
                                Text(
                                    if (fuelState is FuelState.Loading) "Loading fuel record…" else "Fuel entry is unavailable. Go back and try again.",
                                    modifier = Modifier.padding(24.dp),
                                )
                            } else {
                                FuelForm(entry, fuelOperation, onSave = {
                                    fuelViewModel.save(it, entry) { navController.popBackStack() }
                                }, onCancel = { navController.popBackStack() })
                            }
                        }
                        composable("profile") {
                            VehicleForm(vehicle, saveState, onSave = { input ->
                                viewModel.save(input, vehicle) { navController.popBackStack() }
                            }, onCancel = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
