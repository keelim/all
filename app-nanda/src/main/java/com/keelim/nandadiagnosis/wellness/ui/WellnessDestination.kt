package com.keelim.nandadiagnosis.wellness.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.keelim.core.navigation.AppRoute
import com.keelim.core.navigation.NandaRoute
import com.keelim.nandadiagnosis.R

enum class WellnessDestination(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val route: NandaRoute,
) {
    TODAY(R.string.wellness_tab_today, R.drawable.ic_today, NandaRoute.Today),
    PLAN(R.string.wellness_tab_plan, R.drawable.ic_plan, NandaRoute.Plan),
    INSIGHTS(R.string.wellness_tab_insights, R.drawable.ic_insights, NandaRoute.Insights),
    TOOLS(R.string.wellness_tab_tools, R.drawable.ic_tools, NandaRoute.Tools),
    ;

    companion object {
        fun fromRoute(route: AppRoute): WellnessDestination =
            entries.firstOrNull { it.route == route } ?: TODAY
    }
}
