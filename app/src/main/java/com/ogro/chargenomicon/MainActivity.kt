package com.ogro.chargenomicon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ogro.chargenomicon.ui.MainScreen
import com.ogro.chargenomicon.ui.theme.ChargeNomiconTheme
import com.ogro.chargenomicon.viewmodel.BatteryInfo
import com.ogro.chargenomicon.viewmodel.MainScreenModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            ChargeNomiconTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: MainScreenModel = viewModel()) {
    val batteryInfo: BatteryInfo by viewModel.powerInfo.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            // Apply padding equal to the system bars (status bar, navigation bar)
            .windowInsetsPadding(WindowInsets.systemBars)
    ) { paddingValues ->
        MainScreen(modifier = Modifier.padding(paddingValues), batteryInfo = batteryInfo)
    }
}
