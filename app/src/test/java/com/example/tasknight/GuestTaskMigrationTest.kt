package com.example.tasknight

import com.example.tasknight.domain.models.Task
import com.example.tasknight.domain.models.decodeGuestTasks
import com.example.tasknight.presentation.set.Priority
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class GuestTaskMigrationTest {
    @Test fun emptyStoreReturnsNoTasks() {
        assertTrue(decodeGuestTasks(null).isEmpty())
        assertTrue(decodeGuestTasks("[]").isEmpty())
    }

    @Test fun realSerializedDefaultsAreDecoded() {
        val task = Task(id = "goal-1", title = "Read", userId = "guest", targetDate = "2026-12-27")
        val raw = Json.encodeToString(listOf(task))
        assertFalse(raw.contains("reflection"))
        assertFalse(raw.contains("isCompleted"))
        assertEquals(listOf(task), decodeGuestTasks(raw))
    }

    @Test fun completedTaskKeepsReflectionAndPriority() {
        val task = Task(id = "goal-2", title = "Practice", priority = Priority.HIGH,
            isCompleted = true, completedAt = "05:00 PM", reflection = "Finished")
        assertEquals(task, decodeGuestTasks(Json.encodeToString(listOf(task))).single())
    }

    @Test(expected = kotlinx.serialization.SerializationException::class)
    fun malformedDataFailsRatherThanDroppingTasks() {
        decodeGuestTasks("not valid json")
    }
}
