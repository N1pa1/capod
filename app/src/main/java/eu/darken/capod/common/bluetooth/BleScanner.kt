package eu.darken.capod.common.bluetooth

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.darken.capod.common.TimeSource
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.common.notifications.PendingIntentCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bluetoothManager: BluetoothManager2,
    private val scanResultForwarder: BleScanResultForwarder,
    private val timeSource: TimeSource,
) {

    @SuppressLint("MissingPermission") fun scan(
        filters: Set<ScanFilter>,
        filterPolicy: ScanFilterPolicy,
        scannerMode: ScannerMode = ScannerMode.BALANCED,
        disableOffloadFiltering: Boolean = false,
        disableOffloadBatching: Boolean = false,
        disableDirectScanCallback: Boolean = false,
    ): Flow<Collection<BleScanResult>> = callbackFlow {

        val adapter = bluetoothManager.adapter ?: throw IllegalStateException("Bluetooth adapter unavailable")

        val offloadFilteringSupported = adapter.isOffloadedFilteringSupported
        val useOffloadedFiltering = offloadFilteringSupported && !disableOffloadFiltering
        val offloadBatchingSupported = adapter.isOffloadedScanBatchingSupported
        val useOffloadedBatching = offloadBatchingSupported && !disableOffloadBatching

        val scanner = bluetoothManager.scanner ?: throw IllegalStateException("BLE scanner unavailable")

        val filterResults: (Collection<ScanResult>) -> Collection<BleScanResult> = { results ->
            results
                .filter { result ->
                    val passed = when {
                        useOffloadedFiltering -> true
                        filters.isEmpty() -> true
                        else -> filters.any { it.matches(result) }
                    }
                    passed
                }
                .map { BleScanResult.fromScanResult(it, timeSource) }
        }

        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                trySend(filterResults(setOf(result)))
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>) {
                trySend(filterResults(results))
            }

            override fun onScanFailed(errorCode: Int) {
            }
        }

        val forwarderConsumer = if (disableDirectScanCallback) {
            scanResultForwarder.results
                .onEach { results -> trySend(filterResults(results)) }
                .launchIn(this)
        } else {
            null
        }

        var flushJob: Job? = null

        val filterList = when {
            useOffloadedFiltering -> filters.toList()
            else -> emptyList()
        }

        val reportDelayMs = if (useOffloadedBatching) {
            when (scannerMode) {
                ScannerMode.LOW_POWER -> 2000L
                ScannerMode.BALANCED -> 1000L
                ScannerMode.LOW_LATENCY -> 500L
            }
        } else {
            0L // Anything > 0 enables batching
        }

        val scanSettings = ScanSettings.Builder().apply {
            setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            when (scannerMode) {
                ScannerMode.LOW_POWER -> {
                    setScanMode(ScanSettings.SCAN_MODE_LOW_POWER)
                    setMatchMode(ScanSettings.MATCH_MODE_STICKY)
                    setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
                }
                ScannerMode.BALANCED -> {
                    setScanMode(ScanSettings.SCAN_MODE_BALANCED)
                    setMatchMode(ScanSettings.MATCH_MODE_STICKY)
                    setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
                }
                ScannerMode.LOW_LATENCY -> {
                    setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
                    setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
                }
            }

            setReportDelay(reportDelayMs)
        }.build()

        try {
            if (disableDirectScanCallback) {
                val callbackIntent = createStartIntent()
                scanner.startScan(filterList, scanSettings, callbackIntent)
            } else {
                scanner.startScan(filterList, scanSettings, callback)
                flushJob = launch {
                    while (isActive) {
                        try {
                            // Can undercut the minimum setReportDelay(), e.g. 5000ms on a Pixel5@12
                            scanner.flushPendingScanResults(callback)
                        } catch (e: SecurityException) {
                            close(e)
                            break
                        }
                        when (scannerMode) {
                            ScannerMode.LOW_POWER -> break
                            ScannerMode.BALANCED -> delay(2000)
                            ScannerMode.LOW_LATENCY -> delay(500)
                        }
                    }
                }
            }
        } catch (e: SecurityException) {
            forwarderConsumer?.cancel()
            close(e)
            return@callbackFlow
        }

        awaitClose {
            forwarderConsumer?.cancel()
            flushJob?.cancel()
            try {
                if (disableDirectScanCallback) {
                    scanner.stopScan(createStopIntent())
                } else {
                    scanner.stopScan(callback)
                }
            } catch (e: SecurityException) {
            }
        }
    }

    private val receiverIntent by lazy {
        Intent(context, BleScanResultReceiver::class.java).apply {
            action = BleScanResultReceiver.ACTION
        }
    }

    private fun createStartIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        CALLBACK_INTENT_REQUESTCODE,
        receiverIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntentCompat.FLAG_MUTABLE
    )

    private fun createStopIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        270,
        receiverIntent,
        PendingIntentCompat.FLAG_IMMUTABLE
    )

    companion object {
        private const val CALLBACK_INTENT_REQUESTCODE = 270
        private val TAG = logTag("Bluetooth", "BleScanner")
    }
}
