package eu.darken.capod.common.debug

import kotlinx.coroutines.flow.MutableStateFlow

object Bugs {
    val isDebug = MutableStateFlow(false)
}
