package com.arkhamcompanion.domain.utils

import kotlinx.coroutines.CancellationException

/**
 * Calls the specified function [block] with `this` value as its receiver and returns its encapsulated result if invocation was successful,
 * catching any [Throwable] exception (except [kotlinx.coroutines.CancellationException]) that was thrown from the [block] function execution and encapsulating it as a failure.
 */
inline fun <R> runCatchingWithoutCE(block: () -> R): Result<R> {
    return try {
        Result.success(block())
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Throwable) {
        Result.failure(e)
    }
}