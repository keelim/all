package com.keelim.nandadiagnosis.wellness

import com.keelim.model.wellness.CareCheckIn
import com.keelim.model.wellness.CareCondition
import com.keelim.model.wellness.DailyCheckIn
import com.keelim.model.wellness.Routine
import com.keelim.model.wellness.RoutineCompletion
import com.keelim.nandadiagnosis.wellness.domain.RoutineKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class WeeklyReviewTest : FunSpec({
    val monday = LocalDate.of(2026, 1, 5)
    val walk = Routine(
        id = 1,
        name = "Walk",
        kind = RoutineKind.RUNNING.name,
        createdLocalDate = "2025-12-28",
    )
    val pause = walk.copy(id = 2, name = "Pause", kind = RoutineKind.STRESS.name)

    test("uses the previous Monday through Sunday and counts overlapping journal dates once") {
        val checkIns = listOf("2025-12-28", "2025-12-29", "2026-01-04", "2026-01-05").map { date ->
            DailyCheckIn(localDate = date, sleep = 3, stress = 3, energy = 3, desire = 3, confidence = 3)
        }
        val careCheckIns = listOf("2025-12-29", "2025-12-31", "2026-01-05").map { date ->
            CareCheckIn(localDate = date, condition = CareCondition.COMFORTABLE)
        }

        val review = summarizePreviousWeek(monday, checkIns, careCheckIns, emptyList(), emptyList())

        review.startDate shouldBe LocalDate.of(2025, 12, 29)
        review.endDate shouldBe LocalDate.of(2026, 1, 4)
        review.recordedDays shouldBe 3
        review.checkInDays shouldBe 2
        review.careCheckInDays shouldBe 2
        review.hasActivity shouldBe true
        summarizePreviousWeek(monday.plusDays(6), checkIns, careCheckIns, emptyList(), emptyList()) shouldBe review
    }

    test("summarizes the most completed routine even when neither journal has entries") {
        val completions = listOf(
            RoutineCompletion(walk.id, "2025-12-29"),
            RoutineCompletion(walk.id, "2026-01-04"),
            RoutineCompletion(pause.id, "2026-01-01"),
            RoutineCompletion(pause.id, "2026-01-05"),
        )

        val review = summarizePreviousWeek(monday, emptyList(), emptyList(), listOf(pause, walk), completions)

        review.recordedDays shouldBe 0
        review.mostCompletedRoutine shouldBe CompletedRoutine(walk.name, days = 2)
        review.hasActivity shouldBe true
    }

    test("treats a week with no entries or completions as empty even when routines exist") {
        val review = summarizePreviousWeek(monday, emptyList(), emptyList(), listOf(walk), emptyList())

        review.recordedDays shouldBe 0
        review.mostCompletedRoutine shouldBe null
        review.hasActivity shouldBe false
    }
})
