package eu.darken.capod.main.ui.widget

import android.content.Context
import androidx.annotation.Keep
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import eu.darken.capod.common.debug.logTag
import eu.darken.capod.monitor.core.DeviceMonitor
import eu.darken.capod.pods.core.apple.aap.AapConnectionManager
import eu.darken.capod.pods.core.apple.aap.protocol.AapCommand
import eu.darken.capod.pods.core.apple.aap.protocol.AapSetting

@Keep
class AncModeActionCallback : ActionCallback {

    @Keep
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AncModeCallbackEntryPoint {
        fun aapConnectionManager(): AapConnectionManager
        fun widgetSettings(): WidgetSettings
        fun deviceMonitor(): DeviceMonitor
        fun widgetManager(): WidgetManager
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val modeName = parameters[ANC_MODE_KEY] ?: run {
            return
        }
        val widgetId = parameters[WIDGET_ID_KEY] ?: run {
            return
        }


        val mode = try {
            enumValueOf<AapSetting.AncMode.Value>(modeName)
        } catch (e: IllegalArgumentException) {
            return
        }

        val ep = EntryPointAccessors.fromApplication(context, AncModeCallbackEntryPoint::class.java)

        val profileId = ep.widgetSettings().getWidgetConfig(widgetId).profileId
        if (profileId == null) {
            return
        }

        val device = ep.deviceMonitor().getDeviceForProfile(profileId)
        if (device == null) {
            ep.widgetManager().refreshWidgets()
            return
        }

        val address = device.address
        if (address == null) {
            ep.widgetManager().refreshWidgets()
            return
        }

        try {
            ep.aapConnectionManager().sendCommand(address, AapCommand.SetAncMode(mode))
        } catch (e: Exception) {
        }

        ep.widgetManager().refreshWidgets()
    }

    companion object {
        val ANC_MODE_KEY = ActionParameters.Key<String>("anc_mode")
        val WIDGET_ID_KEY = ActionParameters.Key<Int>("widget_id")
        private val TAG = logTag("Widget", "ANC", "Callback")
    }
}
