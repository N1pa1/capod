package eu.darken.capod.pods.core.apple.ble

import dagger.Reusable
import eu.darken.capod.common.bluetooth.BleScanResult
import eu.darken.capod.common.bluetooth.logSummary
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.pods.core.unknown.UnknownDeviceFactory
import javax.inject.Inject

@Reusable
class PodFactory @Inject constructor(
    private val appleFactory: AppleFactory,
    private val unknownFactory: UnknownDeviceFactory,
) {

    suspend fun createPod(scanResult: BleScanResult): Result? {

        var device = appleFactory.create(scanResult)

        if (device == null) {
            device = unknownFactory.create(scanResult)
        }

        return Result(scanResult = scanResult, device = device)
    }

    data class Result(
        val scanResult: BleScanResult,
        val device: BlePodSnapshot
    )

    companion object {
        private val TAG = logTag("Pod", "Factory")
    }
}
