package app.tischuhr.platform

import app.tischuhr.theme.ColorSchemeProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import platform.UIKit.UIApplication
import platform.UIKit.UIDevice
import platform.UIKit.UIDeviceBatteryState

class IosPlatformServices : PlatformServices {

    override val battery: Flow<BatteryState?> = flow {
        val device = UIDevice.currentDevice
        device.batteryMonitoringEnabled = true
        while (true) {
            val level = device.batteryLevel // 0.0 bis 1.0, -1 wenn unbekannt (z. B. Simulator)
            val state = device.batteryState
            emit(
                if (level < 0f) {
                    null
                } else {
                    BatteryState(
                        percent = (level * 100f).toInt(),
                        charging = state == UIDeviceBatteryState.UIDeviceBatteryStateCharging ||
                            state == UIDeviceBatteryState.UIDeviceBatteryStateFull,
                    )
                },
            )
            delay(30_000)
        }
    }.distinctUntilChanged()

    // iOS hat keine Systemfarben wie Material You: Graustufen und später eigene Schemata.
    override val extraSchemeProviders: List<ColorSchemeProvider> = emptyList()

    override fun setKeepScreenOn(keepOn: Boolean) {
        UIApplication.sharedApplication.idleTimerDisabled = keepOn
    }
}
