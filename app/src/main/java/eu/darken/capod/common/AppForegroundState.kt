package eu.darken.capod.common

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import eu.darken.capod.common.coroutine.AppScope
import eu.darken.capod.common.coroutine.DispatcherProvider
import eu.darken.capod.common.debug.logTag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppForegroundState @Inject constructor(
    @AppScope appScope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
) {

    val isForeground: StateFlow<Boolean> = callbackFlow {
        val lifecycle = runCatching { ProcessLifecycleOwner.get().lifecycle }
            .getOrElse {
                trySend(false)
                close()
                return@callbackFlow
            }

        trySend(safeCurrentForegroundState())

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> trySend(true)
                Lifecycle.Event.ON_STOP -> trySend(false)
                else -> Unit
            }
        }

        runCatching { lifecycle.addObserver(observer) }
            .onFailure {
                trySend(false)
                close()
            }

        awaitClose {
            runCatching { lifecycle.removeObserver(observer) }
                .onFailure { Unit }
        }
    }
        .flowOn(dispatcherProvider.MainImmediate)
        .catch {
            emit(false)
        }
        .distinctUntilChanged()
        .onEach { Unit }
        .stateIn(
            scope = appScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
            initialValue = safeCurrentForegroundState(),
        )

    private fun safeCurrentForegroundState(): Boolean = runCatching {
        ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
    }.getOrElse {
        false
    }

    companion object {
        private val TAG = logTag("App", "ForegroundState")
    }
}
