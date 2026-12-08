package com.sravan.xuv3xo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sravan.xuv3xo.core.design.XuvTheme
import com.sravan.xuv3xo.core.navigation.GarageApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XuvTheme { GarageApp() } }
    }
}
