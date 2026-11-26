package eu.darken.capod.monitor.core

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import testhelpers.BaseTest

class BackgroundWorkPolicyTest : BaseTest() {

    @Test
    fun `background monitoring requires bluetooth and connected pods`() {
        BackgroundWorkPolicy.canMonitorInBackground(
            isBluetoothEnabled = true,
            hasConnectedPods = true,
        ) shouldBe true

        BackgroundWorkPolicy.canMonitorInBackground(
            isBluetoothEnabled = false,
            hasConnectedPods = true,
        ) shouldBe false

        BackgroundWorkPolicy.canMonitorInBackground(
            isBluetoothEnabled = true,
            hasConnectedPods = false,
        ) shouldBe false
    }

    @Test
    fun `background scanning requires connected pods`() {
        BackgroundWorkPolicy.canScanForPods(
            isBluetoothEnabled = true,
            isAppInForeground = false,
            hasConnectedPods = false,
        ) shouldBe false
    }

    @Test
    fun `foreground scanning can discover disconnected pods`() {
        BackgroundWorkPolicy.canScanForPods(
            isBluetoothEnabled = true,
            isAppInForeground = true,
            hasConnectedPods = false,
        ) shouldBe true
    }

    @Test
    fun `scanning always stops when bluetooth is disabled`() {
        BackgroundWorkPolicy.canScanForPods(
            isBluetoothEnabled = false,
            isAppInForeground = true,
            hasConnectedPods = true,
        ) shouldBe false
    }
}
