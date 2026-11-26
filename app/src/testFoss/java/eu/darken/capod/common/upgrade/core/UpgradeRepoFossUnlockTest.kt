package eu.darken.capod.common.upgrade.core

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import testhelpers.BaseTest

class UpgradeRepoFossUnlockTest : BaseTest() {

    @Test
    fun `empty cache keeps all paid features unlocked`() {
        UpgradeRepoFoss.Info().isPro shouldBe true
        UpgradeRepoFoss.Info().isSettled shouldBe true
    }

    @Test
    fun `cache errors never relock paid features`() {
        val info = UpgradeRepoFoss.Info(error = IllegalStateException("read failed"))

        info.isPro shouldBe true
        info.isSettled shouldBe true
    }
}
