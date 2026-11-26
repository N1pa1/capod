package eu.darken.capod

import kotlin.system.exitProcess

internal class CapodUncaughtExceptionHandler(
    private val previousHandler: Thread.UncaughtExceptionHandler?,
    private val cancelBeforeDelegate: (Throwable) -> Unit = {},
    private val exit: (Int) -> Unit = { exitProcess(it) },
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        runCatching { Unit }
        runCatching { cancelBeforeDelegate(throwable) }
        previousHandler?.uncaughtException(thread, throwable) ?: exit(1)
    }
}
