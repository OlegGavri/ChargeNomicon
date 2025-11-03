package com.ogro.chargenomicon.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.BatteryManager.BATTERY_HEALTH_COLD
import android.os.BatteryManager.BATTERY_HEALTH_DEAD
import android.os.BatteryManager.BATTERY_HEALTH_GOOD
import android.os.BatteryManager.BATTERY_HEALTH_OVERHEAT
import android.os.BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE
import android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN
import android.os.BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE
import android.os.BatteryManager.EXTRA_STATUS
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

enum class BatteryHealth(val value: Int) {
    Unknown(BATTERY_HEALTH_UNKNOWN),
    Good(BATTERY_HEALTH_GOOD),
    Overheat(BATTERY_HEALTH_OVERHEAT),
    Dead(BATTERY_HEALTH_DEAD),
    Overvoltage(BATTERY_HEALTH_OVER_VOLTAGE),
    UnspecifiedFailury(BATTERY_HEALTH_UNSPECIFIED_FAILURE),
    Cold(BATTERY_HEALTH_COLD);

    companion object {
        fun fromInt(value: Int): BatteryHealth? {
            return entries.find { it.value == value }
        }
    }
}

enum class BatteryChargingStatus(val value: Int) {
    Unknown(BatteryManager.BATTERY_STATUS_UNKNOWN),
    Charging(BatteryManager.BATTERY_STATUS_CHARGING),
    Discharging(BatteryManager.BATTERY_STATUS_DISCHARGING),
    NotCharging(BatteryManager.BATTERY_STATUS_NOT_CHARGING),
    Full(BatteryManager.BATTERY_STATUS_FULL);

    companion object {
        fun fromInt(value: Int): BatteryChargingStatus? {
            return entries.find { it.value == value }
        }
    }
}

@Suppress("PropertyName")
data class BatteryInfo(
    val computeChargeTimeRemaining: Duration? = null,

    val isCharging: Boolean = false,

    // Total battery capacity(uAh)
    val chargeCounter_uAh: Int = -1,

    // Charge current(uA)
    val currentNow_uA: Int = -1,

    // Remain battery capacity(%)
    val batteryCapacity: Int = -1,

    val currentAverage_uA: Int = -1,

    val temperature: Float? = null,
    val voltage: Float? = null,

    val batteryHealth: BatteryHealth? = null,
    val batteryChargingStatus: BatteryChargingStatus? = null
)

class MainScreenModel(application: Application) : AndroidViewModel(application) {
    @Suppress("PrivatePropertyName")
    private val TAG = "MainScreenModel"
    @Suppress("PrivatePropertyName")
    private val POLLING_INTERVAL_MS = 1000L

    private val appContext = application.applicationContext

    private val _powerInfo = MutableStateFlow(BatteryInfo())

    /**
     * Public properties
     */
    val powerInfo: StateFlow<BatteryInfo> = _powerInfo.asStateFlow()


    init {
        startBatteryPolling()
    }

    @Suppress("LocalVariableName")
    private fun startBatteryPolling() {
        Log.i(TAG, "Start battery polling")
        viewModelScope.launch(Dispatchers.IO) {
            val batteryManager = appContext.getSystemService(
                Context.BATTERY_SERVICE
            ) as BatteryManager

            while(isActive) {
                val computeChargeTimeRemaining_ms = batteryManager.computeChargeTimeRemaining()
                val computeChargeTime = if(computeChargeTimeRemaining_ms != -1L) {
                    computeChargeTimeRemaining_ms.milliseconds
                } else {
                    null
                }
                val isCharging = batteryManager.isCharging

                // Battery capacity in uAh
                val chargeCounter_uAh = batteryManager.getIntProperty(
                    BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER
                )

                val currentNow_uA = batteryManager.getIntProperty(
                    BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
                )

                val currentAverage_uA = batteryManager.getIntProperty(
                    BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE
                )


                val batteryCapacity = batteryManager.getIntProperty(
                    BatteryManager.BATTERY_PROPERTY_CAPACITY
                )

                // Temperature and voltage
                val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                val batteryStatus = appContext.registerReceiver(null, filter)

                var temperature: Float? = null
                var voltageVolts: Float? = null
                var batteryHealth: BatteryHealth? = null
                var batteryChargingStatus: BatteryChargingStatus? = null

                if(batteryStatus != null) {
                    val temperatureRaw = batteryStatus.getIntExtra(
                        BatteryManager.EXTRA_TEMPERATURE, 0
                    )

                    // In Celsius
                    temperature = temperatureRaw.toFloat() / 10.0f

                    val voltageRaw = batteryStatus.getIntExtra(
                        BatteryManager.EXTRA_VOLTAGE, 0
                    )
                    voltageVolts = voltageRaw.toFloat() / 1000.0f

                    val batteryHealthRaw = batteryStatus.getIntExtra(
                        BatteryManager.EXTRA_HEALTH, BATTERY_HEALTH_UNKNOWN
                    )

                    batteryHealth = BatteryHealth.fromInt(batteryHealthRaw)


                    val batteryChargingStatusRaw = batteryStatus.getIntExtra(
                        EXTRA_STATUS, 0
                    )

                    batteryChargingStatus = BatteryChargingStatus.fromInt(batteryChargingStatusRaw)
                }

                _powerInfo.update {
                    it.copy(
                        computeChargeTimeRemaining = computeChargeTime,
                        isCharging = isCharging,
                        chargeCounter_uAh = chargeCounter_uAh,
                        currentNow_uA = currentNow_uA,
                        currentAverage_uA = currentAverage_uA,
                        batteryCapacity = batteryCapacity,
                        temperature = temperature,
                        voltage = voltageVolts,
                        batteryHealth = batteryHealth,
                        batteryChargingStatus = batteryChargingStatus
                    )
                }

                delay(POLLING_INTERVAL_MS)
            }
        }
    }


}