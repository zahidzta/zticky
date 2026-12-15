package org.zahidzta.project.calendar

import android.provider.CalendarContract
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarReaderTest {

    private val localStart = 1_700_000_000_000L
    private val dayMs = 86_400_000L
    private val localEnd = localStart + dayMs
    private val utcStart = localStart - 21_600_000L
    private val utcEnd = utcStart + dayMs

    @Test
    fun selectionGuardsNullVisibleAndStatus() {
        assertTrue(CalendarReader.EVENTS_SELECTION.contains("IS NULL OR"))
        assertTrue(CalendarReader.EVENTS_SELECTION.contains("${CalendarContract.Instances.VISIBLE} IS NULL"))
        assertTrue(CalendarReader.EVENTS_SELECTION.contains("${CalendarContract.Instances.STATUS} IS NULL"))
    }

    @Test
    fun eventFallsTodayHandlesTimedZeroDurationAndMultiDayEvents() {
        // Regular event inside today
        assertTrue(
            CalendarReader.eventFallsToday(
                begin = localStart + 3_600_000L,
                end = localStart + 7_200_000L,
                isAllDay = false,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )

        // Zero-duration event right at 00:00
        assertTrue(
            CalendarReader.eventFallsToday(
                begin = localStart,
                end = localStart,
                isAllDay = false,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )

        // Multi-day event spanning across today
        assertTrue(
            CalendarReader.eventFallsToday(
                begin = localStart - dayMs,
                end = localEnd + dayMs,
                isAllDay = false,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )

        // Yesterday event ending exactly at midnight should be excluded
        assertFalse(
            CalendarReader.eventFallsToday(
                begin = localStart - 3_600_000L,
                end = localStart,
                isAllDay = false,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )

        // Tomorrow event starting at next midnight should be excluded
        assertFalse(
            CalendarReader.eventFallsToday(
                begin = localEnd,
                end = localEnd + 3_600_000L,
                isAllDay = false,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )
    }

    @Test
    fun eventFallsTodayHandlesAllDayUtcWindow() {
        assertTrue(
            CalendarReader.eventFallsToday(
                begin = utcStart,
                end = utcEnd,
                isAllDay = true,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )
        assertFalse(
            CalendarReader.eventFallsToday(
                begin = utcEnd,
                end = utcEnd + dayMs,
                isAllDay = true,
                localStart = localStart,
                localEnd = localEnd,
                utcStart = utcStart,
                utcEnd = utcEnd
            )
        )
    }
}
