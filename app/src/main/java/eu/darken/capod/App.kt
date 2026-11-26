package eu.darken.capod

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import eu.darken.capod.common.AppForegroundState
import eu.darken.capod.common.coroutine.AppScope
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.common.upgrade.UpgradeRepo
import eu.darken.capod.main.ui.widget.WidgetManager
import eu.darken.capod.main.ui.widget.widgetRefreshTriggers
import eu.darken.capod.monitor.core.DeviceMonitor
import eu.darken.capod.monitor.core.battery.BatteryEstimator

import eu.darken.capod.monitor.core.devicesWithProfiles

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
open class App : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var deviceMonitor: DeviceMonitor
    @Inject lateinit var widgetManager: WidgetManager
    @Inject lateinit var upgradeRepo: UpgradeRepo
    @Inject lateinit var batteryEstimator: BatteryEstimator
    @Inject lateinit var appForegroundState: AppForegroundState
    @Inject @AppScope lateinit var appScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()

        val oldHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler(
            CapodUncaughtExceptionHandler(
                previousHandler = oldHandler,
                cancelBeforeDelegate = { throwable ->
                    // Best-effort shutdown: the system handler may terminate the process immediately,
                    // but cancellation can still close sockets if it gets a scheduling window.
                    if (::appScope.isInitialized) {
                        appScope.cancel(CancellationException("Uncaught exception", throwable))
                    }
                },
            )
        )

        appScope.launch { widgetManager.refreshWidgets() }

        // Foreground only: in the background MonitorService drives widget refreshes while it runs. Collecting
        // here unconditionally kept BLE scanning alive for as long as the process lived.
        widgetRefreshTriggers(
            isActive = appForegroundState.isForeground,
            devices = deviceMonitor.devicesWithProfiles(),
            estimates = batteryEstimator.estimates,
        )
            .onEach {
                widgetManager.refreshWidgets()
            }
            .launchIn(appScope)

        upgradeRepo.upgradeInfo
            .map { it.isPro }
            .distinctUntilChanged()
            .onEach {
                widgetManager.refreshWidgets()
            }
            .launchIn(appScope)
    }

    // WorkManager 2.7.1 (see Dependencies.addWorkerManager) still declares Configuration.Provider
    // as getWorkManagerConfiguration(); the `workManagerConfiguration` property form only exists
    // from 2.9.0 onwards.
    override fun getWorkManagerConfiguration(): Configuration = Configuration.Builder()
        .setMinimumLoggingLevel(Int.MAX_VALUE)
        .setWorkerFactory(workerFactory)
        .build()

    companion object {
        internal val TAG = logTag("CAP")
    }
}
