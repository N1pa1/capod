package eu.darken.capod.monitor.core

object BackgroundWorkPolicy {

    fun canMonitorInBackground(
        isBluetoothEnabled: Boolean,
        hasConnectedPods: Boolean,
    ): Boolean = isBluetoothEnabled && hasConnectedPods

    fun canScanForPods(
        isBluetoothEnabled: Boolean,
        isAppInForeground: Boolean,
        hasConnectedPods: Boolean,
    ): Boolean = isBluetoothEnabled && (isAppInForeground || hasConnectedPods)
}
