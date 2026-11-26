import android.content.BroadcastReceiver
import eu.darken.capod.common.debug.logTag

fun BroadcastReceiver.PendingResult.finish2(): Boolean = try {
    finish()
    true
} catch (e: IllegalStateException) {
    false
}

private val TAG = logTag("Common", "BroadcastReceiver")
