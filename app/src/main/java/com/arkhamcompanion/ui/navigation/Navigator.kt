package com.arkhamcompanion.ui.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Handles navigation events (forward and back) by updating the navigation state.
 */
class Navigator(val state: NavigationState) {
    fun navigate(route: NavKey, launchSingleTop: Boolean = false, goBackTimes: Int = 0) {
        if (route in state.backStacks.keys) {
            state.topLevelRoute = route
            state.navigationType = NavigationType.TopLevel
            return
        }

        navigateWithinStack(route, launchSingleTop, goBackTimes)
    }

    fun navigateWithinStack(route: NavKey, launchSingleTop: Boolean = false, goBackTimes: Int = 0) {
        val currentStack = state.backStacks[state.topLevelRoute]
            ?: error("Stack for ${state.topLevelRoute} not found")

        if (launchSingleTop && currentStack.lastOrNull() == route) {
            return
        }

        goBackTimes(goBackTimes)

        state.navigationType = NavigationType.WithinStack
        currentStack.add(route)
    }

    fun navigateToAnotherStack(route: NavKey, stack: NavKey, launchSingleTop: Boolean = false) {
        if (stack in state.backStacks.keys) {
            state.topLevelRoute = stack
            state.navigationType = NavigationType.TopLevel

            navigateWithinStack(route, launchSingleTop)
        }
    }

    fun goBack(): Boolean {
        val currentStack = state.backStacks[state.topLevelRoute]
            ?: error("Stack for ${state.topLevelRoute} not found")
        val currentRoute = currentStack.last()

        // If we're at the base of the current route, don't navigate.
        return if (currentRoute == state.topLevelRoute) {
            false
        } else {
            currentStack.removeLastOrNull() != null
        }
    }

    fun goBackToTopLevelRoute(topLevelRoute: NavKey) {
        val stack = state.backStacks[topLevelRoute]
            ?: error("Stack for $topLevelRoute not found")

        if (stack.size > 1) {
            stack.subList(1, stack.size).clear()
        }
    }

    fun goBackTimes(times: Int) {
        val stack = state.backStacks[state.topLevelRoute]
            ?: error("Stack for ${state.topLevelRoute} not found")

        if (stack.size > 1 && times > 0) {
            val itemsToRemove = times.coerceIn(0, stack.size - 1)

            stack.subList(stack.size - itemsToRemove, stack.size).clear()
        }
    }
}

internal fun Navigator.navigateSingleTop(
    route: NavKey,
    stack: NavKey? = null,
    goBackTimes: Int = 0,
) = when {
    stack != null -> navigateToAnotherStack(route, stack, launchSingleTop = true)
    else -> navigate(route, launchSingleTop = true, goBackTimes)
}
