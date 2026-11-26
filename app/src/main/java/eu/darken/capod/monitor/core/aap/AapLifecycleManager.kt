package eu.darken.capod.monitor.core.aap

import eu.darken.capod.common.bluetooth.BluetoothManager2
import eu.darken.capod.common.coroutine.AppScope
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.common.flow.setupCommonEventHandlers
import eu.darken.capod.common.permissions.Permission
import eu.darken.capod.main.core.PermissionTool
import eu.darken.capod.monitor.core.BackgroundWorkPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.retryWhen
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

/**
 * Launches AAP auto-connect and key persistence in [appScope],
 * independent of [eu.darken.capod.monitor.core.worker.MonitorService] lifecycle.
 *
 * Call [start] from [eu.darken.capod.monitor.core.DeviceMonitor] init to activate.
 */
@Singleton
class AapLifecycleManager @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    private val aapAutoConnect: AapAutoConnect,
    private val aapKeyPersister: AapKeyPersister,
    private val aapLearnedSettingsPersister: AapLearnedSettingsPersister,
    private val stemConfigSender: StemConfigSender,
    private val stemPressReaction: StemPressReaction,
    private val permissionTool: PermissionTool,
    private val bluetoothManager: BluetoothManager2,
) {
    fun start() {
        combine(
            permissionTool.missingPermissions,
            bluetoothManager.isBluetoothEnabled,
            bluetoothManager.connectedDevices,
        ) { missingPermissions, isBluetoothEnabled, connectedDevices ->
            Permission.BLUETOOTH_CONNECT !in missingPermissions && BackgroundWorkPolicy.canMonitorInBackground(
                isBluetoothEnabled = isBluetoothEnabled,
                hasConnectedPods = connectedDevices.isNotEmpty(),
            )
        }
            .distinctUntilChanged()
            .flatMapLatest { canRun ->
                if (!canRun) {
                    emptyFlow()
                } else {
                    merge(
                        aapAutoConnect.monitor(),
                        aapKeyPersister.monitor(),
                        aapLearnedSettingsPersister.monitor(),
                        stemConfigSender.monitor(),
                        stemPressReaction.monitor(),
                    )
                        .retryWhen { cause, attempt ->
                            delay((1_000L * (attempt + 1).coerceAtMost(5)).milliseconds)
                            true
                        }
                }
            }
            .setupCommonEventHandlers(TAG) { "aapActive" }
            .launchIn(appScope)
    }

    companion object {
        private val TAG = logTag("Monitor", "AapLifecycleManager")
    }
}
