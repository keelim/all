package com.keelim.nandadiagnosis.wellness.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.toMutableStateList
import com.keelim.core.navigation.AppRoute
import com.keelim.core.navigation.NandaRoute
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NandaNavigatorTest : FunSpec({
    fun createNavigator(initialTopLevel: AppRoute = NandaRoute.Today): NandaNavigator {
        val state = NandaNavigationState(
            startRoute = NandaRoute.Today,
            topLevelRouteState = mutableStateOf(initialTopLevel),
            backStacks = mapOf(
                NandaRoute.Today to listOf<AppRoute>(NandaRoute.Today).toMutableStateList(),
                NandaRoute.Plan to listOf<AppRoute>(NandaRoute.Plan).toMutableStateList(),
                NandaRoute.Insights to listOf<AppRoute>(NandaRoute.Insights).toMutableStateList(),
                NandaRoute.Tools to listOf<AppRoute>(NandaRoute.Tools).toMutableStateList(),
            ),
        )
        return NandaNavigator(state)
    }

    test("follows exit-through-home pattern for Journey flow Today -> Plan -> Tools -> Back -> Today") {
        val navigator = createNavigator()

        navigator.navigate(NandaRoute.Plan)
        navigator.navigate(NandaRoute.Tools)
        navigator.state.topLevelRoutesInUse() shouldBe listOf(NandaRoute.Today, NandaRoute.Tools)

        navigator.goBack() shouldBe true
        navigator.state.topLevelRoute shouldBe NandaRoute.Today
        navigator.state.topLevelRoutesInUse() shouldBe listOf(NandaRoute.Today)
        navigator.goBack() shouldBe false
    }

    test("pushes and pops sub-routes on active tab stack") {
        val navigator = createNavigator()

        navigator.navigate(NandaRoute.Tools)
        navigator.navigate(NandaRoute.Measurements)
        navigator.state.currentRoute shouldBe NandaRoute.Measurements

        navigator.goBack() shouldBe true
        navigator.state.currentRoute shouldBe NandaRoute.Tools

        navigator.goBack() shouldBe true
        navigator.state.currentRoute shouldBe NandaRoute.Today
    }

    test("preserves per-tab back stack when switching top-level tabs") {
        val navigator = createNavigator()

        navigator.navigate(NandaRoute.Tools)
        navigator.navigate(NandaRoute.Measurements)
        navigator.navigate(NandaRoute.Plan)
        navigator.state.currentRoute shouldBe NandaRoute.Plan

        navigator.navigate(NandaRoute.Tools)
        navigator.state.currentRoute shouldBe NandaRoute.Measurements
    }

    test("ignores duplicate consecutive sub-route pushes") {
        val navigator = createNavigator()

        navigator.navigate(NandaRoute.Tools)
        navigator.navigate(NandaRoute.Measurements)
        navigator.navigate(NandaRoute.Measurements)

        navigator.state.backStacks[NandaRoute.Tools]?.size shouldBe 2
    }

    test("popSubRoute removes WeeklyReview without popping Insights") {
        val navigator = createNavigator()

        navigator.navigate(NandaRoute.Insights)
        navigator.navigate(NandaRoute.WeeklyReview)
        navigator.state.currentRoute shouldBe NandaRoute.WeeklyReview

        navigator.popSubRoute(NandaRoute.Insights, NandaRoute.WeeklyReview)
        navigator.state.currentRoute shouldBe NandaRoute.Insights
    }

    test("stable key round-trip covers all NandaRoute destinations") {
        val allRoutes = listOf(
            NandaRoute.Today,
            NandaRoute.Plan,
            NandaRoute.Insights,
            NandaRoute.WeeklyReview,
            NandaRoute.Tools,
            NandaRoute.Measurements,
            NandaRoute.MorningSignal,
        )
        allRoutes.forEach { route ->
            nandaRouteFromStableKey(route.toStableKey()) shouldBe route
        }
        nandaRouteFromStableKey("unknown") shouldBe null
    }
})
