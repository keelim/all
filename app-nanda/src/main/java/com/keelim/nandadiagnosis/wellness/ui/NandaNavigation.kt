package com.keelim.nandadiagnosis.wellness.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.keelim.core.navigation.AppRoute
import com.keelim.core.navigation.NandaRoute

internal fun NandaRoute.toStableKey(): String = when (this) {
    NandaRoute.Today -> "today"
    NandaRoute.Plan -> "plan"
    NandaRoute.Insights -> "insights"
    NandaRoute.WeeklyReview -> "weekly_review"
    NandaRoute.Tools -> "tools"
    NandaRoute.Measurements -> "measurements"
    NandaRoute.MorningSignal -> "morning_signal"
}

internal fun nandaRouteFromStableKey(key: String): NandaRoute? = when (key) {
    "today" -> NandaRoute.Today
    "plan" -> NandaRoute.Plan
    "insights" -> NandaRoute.Insights
    "weekly_review" -> NandaRoute.WeeklyReview
    "tools" -> NandaRoute.Tools
    "measurements" -> NandaRoute.Measurements
    "morning_signal" -> NandaRoute.MorningSignal
    else -> null
}

private val appRouteSaver: Saver<MutableState<AppRoute>, String> = Saver(
    save = { state -> (state.value as? NandaRoute)?.toStableKey() ?: NandaRoute.Today.toStableKey() },
    restore = { key -> mutableStateOf(nandaRouteFromStableKey(key) ?: NandaRoute.Today) },
)

private fun backStackSaver(defaultRoute: AppRoute): Saver<SnapshotStateList<AppRoute>, ArrayList<String>> = Saver(
    save = { stack ->
        ArrayList(stack.mapNotNull { (it as? NandaRoute)?.toStableKey() })
    },
    restore = { keys ->
        val restored = keys.mapNotNull(::nandaRouteFromStableKey)
        (restored.ifEmpty { listOf(defaultRoute) }).toMutableStateList()
    },
)

internal class NandaNavigationState(
    val startRoute: AppRoute,
    topLevelRouteState: MutableState<AppRoute>,
    val backStacks: Map<AppRoute, SnapshotStateList<AppRoute>>,
) {
    var topLevelRoute: AppRoute by topLevelRouteState

    val currentRoute: AppRoute
        get() = backStacks[topLevelRoute]?.lastOrNull() ?: topLevelRoute

    fun topLevelRoutesInUse(): List<AppRoute> =
        if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }

    @Composable
    fun toDecoratedEntries(
        entryProvider: (AppRoute) -> NavEntry<AppRoute>,
    ): List<NavEntry<AppRoute>> {
        val decoratedEntries = backStacks.mapValues { (_, stack) ->
            val decorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<AppRoute>(),
                rememberViewModelStoreNavEntryDecorator<AppRoute>(),
            )
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }
        return topLevelRoutesInUse().flatMap { decoratedEntries[it].orEmpty() }
    }
}

internal class NandaNavigator(
    val state: NandaNavigationState,
) {
    fun navigate(route: AppRoute) {
        if (route in state.backStacks.keys) {
            state.topLevelRoute = route
        } else {
            val stack = state.backStacks[state.topLevelRoute] ?: return
            if (stack.lastOrNull() != route) {
                stack.add(route)
            }
        }
    }

    fun goBack(): Boolean {
        val currentStack = state.backStacks[state.topLevelRoute] ?: return false
        return if (currentStack.size > 1) {
            currentStack.removeLastOrNull()
            true
        } else if (state.topLevelRoute != state.startRoute) {
            state.topLevelRoute = state.startRoute
            true
        } else {
            false
        }
    }

    fun popSubRoute(topLevel: AppRoute, route: AppRoute) {
        val stack = state.backStacks[topLevel] ?: return
        while (stack.size > 1 && stack.lastOrNull() == route) {
            stack.removeLastOrNull()
        }
    }
}

@Composable
internal fun rememberNandaNavigationState(
    startRoute: AppRoute = NandaRoute.Today,
    initialTopLevelRoute: AppRoute = startRoute,
    initialToolsSubRoute: AppRoute? = null,
): NandaNavigationState {
    val topLevelRouteState = rememberSaveable(saver = appRouteSaver) {
        mutableStateOf(initialTopLevelRoute)
    }
    val todayStack = rememberSaveable(saver = backStackSaver(NandaRoute.Today)) {
        listOf<AppRoute>(NandaRoute.Today).toMutableStateList()
    }
    val planStack = rememberSaveable(saver = backStackSaver(NandaRoute.Plan)) {
        listOf<AppRoute>(NandaRoute.Plan).toMutableStateList()
    }
    val insightsStack = rememberSaveable(saver = backStackSaver(NandaRoute.Insights)) {
        listOf<AppRoute>(NandaRoute.Insights).toMutableStateList()
    }
    val toolsStack = rememberSaveable(saver = backStackSaver(NandaRoute.Tools)) {
        listOfNotNull<AppRoute>(NandaRoute.Tools, initialToolsSubRoute).toMutableStateList()
    }
    val backStacks = remember(todayStack, planStack, insightsStack, toolsStack) {
        mapOf<AppRoute, SnapshotStateList<AppRoute>>(
            NandaRoute.Today to todayStack,
            NandaRoute.Plan to planStack,
            NandaRoute.Insights to insightsStack,
            NandaRoute.Tools to toolsStack,
        )
    }
    return remember(startRoute, topLevelRouteState, backStacks) {
        NandaNavigationState(
            startRoute = startRoute,
            topLevelRouteState = topLevelRouteState,
            backStacks = backStacks,
        )
    }
}
