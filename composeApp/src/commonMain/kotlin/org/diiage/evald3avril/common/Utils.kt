package org.diiage.evald3avril.common

/// Executes the given block and returns its result
// or null if an exception is thrown, and we don't want to handle it.
inline fun <T> tryOrNull(block: () -> T) = try {
    block()
} catch (_: Exception) {
    null
}