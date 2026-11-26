package eu.darken.capod.common.bluetooth

import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanResult
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import eu.darken.capod.common.coroutine.AppScope
import eu.darken.capod.common.debug.logTag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BleScanResultReceiver : BroadcastReceiver() {

    @Inject @AppScope lateinit var appScope: CoroutineScope
    @Inject lateinit var scanResultForwarder: BleScanResultForwarder

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION) {
            return
        }
        if (intent.extras == null) {
            return
        }

        val errorCode = intent.getIntExtra(BluetoothLeScanner.EXTRA_ERROR_CODE, 0)
        if (errorCode != 0) {
            return
        }

        val callbackType = intent.getIntExtra(BluetoothLeScanner.EXTRA_CALLBACK_TYPE, -1)

        val scanResults = intent.getParcelableArrayListExtra<ScanResult>(BluetoothLeScanner.EXTRA_LIST_SCAN_RESULT)

        if (scanResults == null) {
            return
        }

        val pending = goAsync()
        appScope.launch {
            scanResultForwarder.forward(scanResults)
            pending.finish()
        }
    }

    companion object {
        private val TAG = logTag("Bluetooth", "BleScanner", "Forwarder", "Receiver")
        const val ACTION = "eu.darken.capod.bluetooth.DELIVER_SCAN_RESULTS"
    }
}
