package eu.darken.capod.main.ui.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import dagger.hilt.android.EntryPointAccessors
import eu.darken.capod.common.debug.logTag

class WidgetProvider : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = BatteryGlanceWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val ep = EntryPointAccessors.fromApplication(
            context.applicationContext,
            BatteryGlanceWidget.WidgetEntryPoint::class.java,
        )
        appWidgetIds.forEach { widgetId ->
            ep.widgetSettings().removeWidget(widgetId)
        }
    }

    companion object {
        val TAG = logTag("Widget", "Provider")
    }
}
