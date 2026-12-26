package com.example.tasknight.domain.models

import java.time.LocalDate

/** Count consecutive completed days; today's unfinished tasks do not erase yesterday's streak. */
fun currentStreak(completedDates: Set<LocalDate>, today: LocalDate = LocalDate.now()): Int {
    var cursor = if (today in completedDates) today else today.minusDays(1)
    var count = 0
    while (cursor in completedDates) {
        count++
        cursor = cursor.minusDays(1)
    }
    return count
}
