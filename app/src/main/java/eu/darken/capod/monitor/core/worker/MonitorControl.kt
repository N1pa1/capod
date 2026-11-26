package eu.darken.capod.monitor.core.worker

import android.annotation.SuppressLint
import android.app.ForegroundServiceStartNotAllowedException
import android.bluetooth.BluetoothManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.common.hasApiLevel
import eu.darken.capod.common.permissions.Permission
import eu.darken.capod.common.startServiceCompat
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonitorControl @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    @SuppressLint("NewApi")
    fun startMonitor(
        forceStart: Boolean = false,
    ) {

        val isBluetoothEnabled = context.getSystemService(BluetoothManager::class.java)
            ?.adapter
            ?.isEnabled == true
        if (!isBluetoothEnabled) return

        val hasBluetoothPermission =
            Permission.BLUETOOTH.isGranted(context) || Permission.BLUETOOTH_SCAN.isGranted(context)
        if (!hasBluetoothPermission) {
            return
        }

        try {
            context.startServiceCompat(MonitorService.intent(context, forceStart))
        } catch (e: IllegalStateException) {
            if (hasApiLevel(31) && e is ForegroundServiceStartNotAllowedException) {
            } else {
            }
        } catch (e: SecurityException) {
        }
    }

    fun stopMonitor() {
        context.stopService(MonitorService.intent(context))
    }

    companion object {
        private val TAG = logTag("Monitor", "Control")
    }
}
