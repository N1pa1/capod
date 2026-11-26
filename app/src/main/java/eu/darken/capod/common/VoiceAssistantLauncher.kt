package eu.darken.capod.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.darken.capod.R
import eu.darken.capod.common.debug.logTag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceAssistantLauncher @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun launch() {
        if (!Settings.canDrawOverlays(context)) {
        }

        val intent = Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, R.string.press_action_voice_assistant_unavailable, Toast.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) {
        }
    }

    companion object {
        private val TAG = logTag("VoiceAssistant", "Launcher")
    }
}
