package com.keelim.nandadiagnosis.wellness.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.keelim.nandadiagnosis.R

enum class WellnessDestination(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    TODAY(R.string.wellness_tab_today, R.drawable.ic_today),
    PLAN(R.string.wellness_tab_plan, R.drawable.ic_plan),
    INSIGHTS(R.string.wellness_tab_insights, R.drawable.ic_insights),
    TOOLS(R.string.wellness_tab_tools, R.drawable.ic_tools),
}
