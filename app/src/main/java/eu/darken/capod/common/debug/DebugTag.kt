package eu.darken.capod.common.debug

fun logTag(vararg tags: String): String = tags.joinToString(separator = ":", prefix = "CAP:")
