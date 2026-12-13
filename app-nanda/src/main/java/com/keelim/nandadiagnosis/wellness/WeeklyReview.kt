package com.keelim.nandadiagnosis.wellness

import com.keelim.model.wellness.CareCheckIn
import com.keelim.model.wellness.DailyCheckIn
import com.keelim.model.wellness.Routine
import com.keelim.model.wellness.RoutineCompletion
import java.time.LocalDate

internal data class WeeklyReview(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val recordedDays: Int,
    val checkInDays: Int,
    val careCheckInDays: Int,
    val mostCompletedRoutine: CompletedRoutine?,
) {
    val hasActivity: Boolean get() = recordedDays > 0 || mostCompletedRoutine != null
}

internal data class CompletedRoutine(val name: String, val days: Int)

internal fun summarizePreviousWeek(
    today: LocalDate,
    checkIns: List<DailyCheckIn>,
    careCheckIns: List<CareCheckIn>,
    routines: List<Routine>,
    completions: List<RoutineCompletion>,
): WeeklyReview {
    val lastSunday = today.minusDays(today.dayOfWeek.value.toLong())
    val lastMonday = lastSunday.minusDays(6)
    val dates = List(7) { lastMonday.plusDays(it.toLong()).toString() }.toSet()
    val checkInDates = checkIns.mapTo(mutableSetOf(), DailyCheckIn::localDate).intersect(dates)
    val careDates = careCheckIns.mapTo(mutableSetOf(), CareCheckIn::localDate).intersect(dates)
    val completionCounts = completions.asSequence()
        .filter { it.localDate in dates }
        .distinctBy { it.routineId to it.localDate }
        .groupingBy(RoutineCompletion::routineId)
        .eachCount()
    val mostCompletedRoutine = routines.mapNotNull { routine ->
        completionCounts[routine.id]?.let { days -> CompletedRoutine(routine.name, days) }
    }.maxByOrNull(CompletedRoutine::days)

    return WeeklyReview(
        startDate = lastMonday,
        endDate = lastSunday,
        recordedDays = (checkInDates union careDates).size,
        checkInDays = checkInDates.size,
        careCheckInDays = careDates.size,
        mostCompletedRoutine = mostCompletedRoutine,
    )
}
