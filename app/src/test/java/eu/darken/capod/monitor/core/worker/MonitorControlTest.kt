package eu.darken.capod.monitor.core.worker

import android.Manifest
import android.app.Application
import android.bluetooth.BluetoothManager
import android.content.Context
import eu.darken.capod.common.startServiceCompat
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34], application = Application::class)
class MonitorControlTest {

    private val context: Application get() = RuntimeEnvironment.getApplication()

    @Before
    fun setup() {
        shadowOf(context).grantPermissions(Manifest.permission.BLUETOOTH)
        mockkStatic("eu.darken.capod.common.ContextExtensionsKt")
    }

    @After
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `monitor is not started when bluetooth is disabled`() {
        val adapter = context.getSystemService(BluetoothManager::class.java).adapter
        shadowOf(adapter).setEnabled(false)

        MonitorControl(context).startMonitor()

        verify(exactly = 0) { any<Context>().startServiceCompat(any()) }
    }
}
