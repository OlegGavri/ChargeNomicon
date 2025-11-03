package com.ogro.chargenomicon.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ogro.chargenomicon.R
import com.ogro.chargenomicon.viewmodel.BatteryInfo
import java.text.NumberFormat
import kotlin.time.Duration

private const val TAG = "MainScreen"

class DisplayValue<T> {
    constructor(name: String, value: T?) {
        val formatter = NumberFormat.getInstance()

        this.name = name
        this.value = when(value) {
            null -> {
                "N/A"
            }
            is Number -> formatter.format(value)
            is Duration -> formatDurationToHhMm(value)
            else -> value.toString()
        }
    }

    val name: String
    val value: String
}

fun formatDurationToHhMm(duration: Duration): String {
    // 1. Ensure the duration is non-negative for standard time display.
    val absoluteDuration = duration.absoluteValue

    // 2. Use toComponents to get hours and minutes within that hour.
    var hours = 0
    var minutes = 0

    absoluteDuration.toComponents { h, m, _, _ ->
        hours = h.toInt()
        minutes = m
    }

    // 3. Use String.format or standard string interpolation for two-digit formatting.
    // %02d ensures the integer is printed with at least two digits, padding with zero if needed.
    return String.format("%02d:%02d", hours, minutes)
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    batteryInfo: BatteryInfo
) {
    val timeToChargeTitle = stringResource(R.string.time_to_charge)
    val remainBatteryCapacityTitle = stringResource(R.string.remain_battery_capacity)
    val batteryCapacityTitle = stringResource(R.string.battery_capacity)
    val instantaneousBatteryCurrent = stringResource(R.string.instantaneous_battery_current)
    val averageBatteryCurrent = stringResource(R.string.average_battery_current)
    val temperatureTitle = stringResource(R.string.temperature)
    val voltageTitle = stringResource(R.string.voltage)
    val batteryHealthStatus = stringResource(R.string.battery_health)
    val batteryStatus = stringResource(R.string.battery_status)

    Column(modifier = modifier.fillMaxSize()) {
        val displayValues = remember(batteryInfo) {
            batteryInfo.run {
                listOf(
                    DisplayValue(timeToChargeTitle, computeChargeTimeRemaining),
                    DisplayValue(remainBatteryCapacityTitle, batteryCapacity),
                    DisplayValue(batteryCapacityTitle, chargeCounter_uAh),
                    DisplayValue(instantaneousBatteryCurrent, currentNow_uA),
                    DisplayValue(averageBatteryCurrent, currentAverage_uA),
                    DisplayValue(temperatureTitle, temperature),
                    DisplayValue(voltageTitle, voltage),
                    DisplayValue(batteryHealthStatus, batteryHealth),
                    DisplayValue(batteryStatus, batteryChargingStatus),
                )
            }
        }

        TwoColumnRowBool("Charging", batteryInfo.isCharging)

        displayValues.forEachIndexed { index, displayValue ->
            val backgroundColor = if(index % 2 == 0) {
                Color.LightGray
            } else {
                Color.White
            }

            TwoColumnRow(
                keyName = displayValue.name,
                value = displayValue.value,
                modifier = Modifier.background(backgroundColor)
            )
        }
    }
}

@Composable
fun TwoColumnRow(
    keyName: String, // e.g., "Email Address"
    value: String,   // e.g., "user@example.com"
    modifier: Modifier = Modifier
) {
    // A Row occupies the full width of its parent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        // --- Left Column (Value) ---
        Text(
            text = keyName,
            // 1. Give the left column a weight of 2 (it takes 2/3 of the available space)
            modifier = Modifier.weight(2f),
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            fontWeight = MaterialTheme.typography.titleLarge.fontWeight
        )

        Spacer(modifier = Modifier.width(8.dp)) // Optional: Add space between columns

        // --- Right Column (Value Name) ---
        Text(
            text = value,
            // 2. Give the right column a weight of 1 (it takes 1/3 of the available space)
            modifier = Modifier.weight(1f),
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            fontWeight = MaterialTheme.typography.titleLarge.fontWeight,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun TwoColumnRowBool(
    keyName: String,
    value: Boolean,
    modifier: Modifier = Modifier
) {
    // A Row occupies the full width of its parent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        // --- Left Column (Value) ---
        Text(
            text = keyName,
            // 1. Give the left column a weight of 2 (it takes 2/3 of the available space)
            modifier = Modifier.weight(1f),
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            fontWeight = MaterialTheme.typography.titleLarge.fontWeight
        )

        Spacer(modifier = Modifier.width(8.dp)) // Optional: Add space between columns

        // --- Right Column (Value) ---
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            LedIndicator(
                value
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    val batteryInfo = BatteryInfo()
    MainScreen(batteryInfo = batteryInfo)
}
