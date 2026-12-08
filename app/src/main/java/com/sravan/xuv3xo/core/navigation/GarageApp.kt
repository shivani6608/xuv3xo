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
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            DashboardScreen(vehicle, onEdit = {
                                viewModel.clearError()
                                navController.navigate("profile")
                            })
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
