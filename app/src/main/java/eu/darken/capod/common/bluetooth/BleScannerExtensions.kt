package eu.darken.capod.common.bluetooth

import eu.darken.capod.common.debug.logTag

suspend fun Collection<BleScanResult>.onlyNewAndUnique(): List<BleScanResult> = this
    .groupBy { it.address }
    .values
    .map { sameAdrDevs ->
        // For each address we only want the newest result, upstream may batch data
        val newest = sameAdrDevs.maxByOrNull { it.generatedAtNanos }!!
        sameAdrDevs.minus(newest).let {
        }
        newest
    }

private val TAG = logTag("Bluetooth", "Scanner")
