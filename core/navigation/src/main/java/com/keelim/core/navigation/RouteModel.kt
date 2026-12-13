package com.keelim.core.navigation

import kotlinx.serialization.Serializable

interface AppRoute

sealed interface SaastatusRoute : AppRoute {
    @Serializable
    data object Main : SaastatusRoute

    @Serializable
    data object Search : SaastatusRoute
}

sealed interface ArduconRoute : AppRoute {
    @Serializable
    data object Main : ArduconRoute

    @Serializable
    data object Qr : ArduconRoute

    @Serializable
    data object Search : ArduconRoute

    @Serializable
    data object OgTagPreview : ArduconRoute

    @Serializable
    data object Stats : ArduconRoute

    @Serializable
    data class CreateDeepLink(val scheme: String) : ArduconRoute

    @Serializable
    data object Playground : ArduconRoute

    @Serializable
    data object JsonFormatter : ArduconRoute

    @Serializable
    data object Base64Encoder : ArduconRoute

    @Serializable
    data object UrlShortener : ArduconRoute

    @Serializable
    data object DeviceTestLab : ArduconRoute
}

sealed interface CnuBusRoute : AppRoute {
    @Serializable
    data object Main : CnuBusRoute

    @Serializable
    data object Map : CnuBusRoute
}

sealed interface ComssaRoute : AppRoute {
    @Serializable
    data object Calendar : ComssaRoute

    @Serializable
    data object Ecocal : ComssaRoute

    @Serializable
    data object Flash : ComssaRoute

    @Serializable
    data object Finance : ComssaRoute

    @Serializable
    data object FinancialCalculators : ComssaRoute
}

sealed interface MyGradeRoute : AppRoute {
    @Serializable
    data class Edit(val subject: String) : MyGradeRoute

    @Serializable
    data object Notes : MyGradeRoute

    @Serializable
    data class Grade(
        val subject: String,
        val grade: String,
        val point: String,
    ) : MyGradeRoute

    @Serializable
    data object History : MyGradeRoute

    @Serializable
    data class Main(
        val timerHours: Int = -1,
        val timerMinutes: Int = -1,
        val timerSeconds: Int = -1,
    ) : MyGradeRoute

    @Serializable
    data object TaskChart : MyGradeRoute

    @Serializable
    data object Task : MyGradeRoute

    @Serializable
    data object TimerHistory : MyGradeRoute

    @Serializable
    data object Timer : MyGradeRoute

    @Serializable
    data object Water : MyGradeRoute

    @Serializable
    data object Word : MyGradeRoute

    @Serializable
    data object WordWrite : MyGradeRoute

    @Serializable
    data object StudyAnalytics : MyGradeRoute
}

sealed interface FeatureRoute : AppRoute {
    sealed interface SettingsDestination : FeatureRoute

    @Serializable
    data object Settings : SettingsDestination

    @Serializable
    data object Theme : SettingsDestination

    @Serializable
    data object Lab : SettingsDestination

    @Serializable
    data object Welcome : FeatureRoute

    @Serializable
    data object Notification : SettingsDestination

    @Serializable
    data class Event(val eventId: Int) : FeatureRoute

    @Serializable
    data object Faq : FeatureRoute

    @Serializable
    data object Alarm : SettingsDestination

    @Serializable
    data object Admin : SettingsDestination

    @Serializable
    data object DeviceInfo : SettingsDestination
}

sealed interface NandaRoute : AppRoute {
    @Serializable
    data object Today : NandaRoute

    @Serializable
    data object Plan : NandaRoute

    @Serializable
    data object Insights : NandaRoute

    @Serializable
    data object WeeklyReview : NandaRoute

    @Serializable
    data object Tools : NandaRoute

    @Serializable
    data object Measurements : NandaRoute

    @Serializable
    data object MorningSignal : NandaRoute
}
