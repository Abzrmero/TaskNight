package com.example.tasknight

import com.example.tasknight.domain.models.currentStreak
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskStreakTest {
    private val today = LocalDate.of(2026, 12, 26)

    @Test fun emptyIsZero() = assertEquals(0, currentStreak(emptySet(), today))

    @Test fun includesTodayAndYesterday() = assertEquals(
        2, currentStreak(setOf(today, today.minusDays(1)), today)
    )

    @Test fun unfinishedTodayRetainsYesterday() = assertEquals(
        2, currentStreak(setOf(today.minusDays(1), today.minusDays(2)), today)
    )

    @Test fun gapBreaksStreak() = assertEquals(
        1, currentStreak(setOf(today.minusDays(1), today.minusDays(3)), today)
    )

    @Test fun futureAndOldDatesCannotStartStreak() = assertEquals(
        0, currentStreak(setOf(today.plusDays(1), today.minusDays(2)), today)
    )
}
