import android.content.BroadcastReceiver

fun BroadcastReceiver.PendingResult.finish2(): Boolean = try {
    finish()
    true
} catch (e: IllegalStateException) {
    false
}