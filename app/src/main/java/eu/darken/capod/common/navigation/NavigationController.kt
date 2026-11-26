package eu.darken.capod.common.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import eu.darken.capod.common.debug.logTag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavigationController @Inject constructor() {
    private var _backStack: NavBackStack<NavKey>? = null

    private val backStack: NavBackStack<NavKey>
        get() = _backStack ?: error("NavigationController not initialized")

    fun setup(backStack: NavBackStack<NavKey>) {
        _backStack = backStack
    }

    fun up(): Boolean {
        if (backStack.size <= 1) {
            return false
        }
        val removed = backStack.removeLastOrNull()
        return removed != null
    }

    fun goTo(
        destination: NavigationDestination,
        popUpTo: NavigationDestination? = null,
        inclusive: Boolean = false
    ) {

        if (popUpTo != null) {
            if (backStack.none { it == popUpTo }) {
            } else {
                while (backStack.isNotEmpty() && backStack.last() != popUpTo) {
                    val removed = backStack.removeLastOrNull()
                }

                if (inclusive && backStack.isNotEmpty() && backStack.last() == popUpTo) {
                    val removed = backStack.removeLastOrNull()
                }
            }
        }

        backStack.add(destination)
    }

    fun replace(destination: NavigationDestination) {
        backStack.removeLastOrNull()
        backStack.add(destination)
    }

    companion object {
        private val TAG = logTag("Navigation", "Controller")
    }
}
