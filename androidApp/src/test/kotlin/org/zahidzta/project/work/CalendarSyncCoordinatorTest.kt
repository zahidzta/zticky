package org.zahidzta.project.work

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.zahidzta.project.data.local.entity.TaskItemEntity

class CalendarSyncCoordinatorTest {

    @Test
    fun hasTasksChangedReturnsFalseWhenListsMatchOrAreBothEmpty() {
        assertFalse(CalendarSyncCoordinator.hasTasksChanged(emptyList(), emptyList()))
        assertFalse(
            CalendarSyncCoordinator.hasTasksChanged(
                listOf("Standup", "Dentist"),
                listOf("Standup", "Dentist")
            )
        )
    }

    @Test
    fun hasTasksChangedDetectsAdditionsRemovalsRenamesAndReorders() {
        assertTrue(CalendarSyncCoordinator.hasTasksChanged(listOf("Standup"), listOf("Standup", "Lunch")))
        assertTrue(CalendarSyncCoordinator.hasTasksChanged(listOf("Standup", "Lunch"), listOf("Standup")))
        assertTrue(CalendarSyncCoordinator.hasTasksChanged(listOf("Standup"), listOf("Daily Standup")))
        assertTrue(
            CalendarSyncCoordinator.hasTasksChanged(
                listOf("Standup", "Lunch"),
                listOf("Lunch", "Standup")
            )
        )
    }

    @Test
    fun mergeTasksPreservesManualTasksAndCompletionStatesWhileUpdatingCalendarItems() {
        val existing = listOf(
            TaskItemEntity(id = 1, noteId = 10, text = "Buy milk", orderIndex = 0, isCompleted = true, isFromCalendar = false),
            TaskItemEntity(id = 2, noteId = 10, text = "Standup", orderIndex = 1, isCompleted = true, isFromCalendar = true),
            TaskItemEntity(id = 3, noteId = 10, text = "Old Meeting", orderIndex = 2, isCompleted = false, isFromCalendar = true)
        )

        val merged = CalendarSyncCoordinator.mergeTasks(
            noteId = 10,
            existingTasks = existing,
            calendarTitles = listOf("buy milk", "Standup", "Ana's Birthday")
        )

        assertEquals(3, merged.size)

        assertEquals("Buy milk", merged[0].text)
        assertTrue(merged[0].isCompleted)
        assertFalse(merged[0].isFromCalendar)
        assertEquals(0, merged[0].orderIndex)

        assertEquals("Standup", merged[1].text)
        assertTrue(merged[1].isCompleted)
        assertTrue(merged[1].isFromCalendar)
        assertEquals(1, merged[1].orderIndex)

        assertEquals("Ana's Birthday", merged[2].text)
        assertFalse(merged[2].isCompleted)
        assertTrue(merged[2].isFromCalendar)
        assertEquals(2, merged[2].orderIndex)

        assertTrue(CalendarSyncCoordinator.hasTaskListChanged(existing, merged))
    }
}
