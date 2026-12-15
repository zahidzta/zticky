package org.zahidzta.project.calendar

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import org.zahidzta.project.R
import org.zahidzta.project.ui.settings.LanguageManager
import java.util.Calendar
import java.util.TimeZone

data class CalendarEventItem(
    val title: String,
    val startMillis: Long
)

class CalendarReader(private val context: Context) {

    internal companion object {
        internal const val EVENTS_SELECTION =
            "(${CalendarContract.Instances.VISIBLE} IS NULL OR ${CalendarContract.Instances.VISIBLE} = 1) AND " +
                "(${CalendarContract.Instances.STATUS} IS NULL OR ${CalendarContract.Instances.STATUS} != ${CalendarContract.Events.STATUS_CANCELED})"

        internal fun distinctTitles(titles: List<String>): List<String> {
            val seen = HashSet<String>()
            val result = mutableListOf<String>()
            for (raw in titles) {
                val trimmed = raw.trim()
                if (trimmed.isBlank()) continue
                if (seen.add(trimmed.lowercase())) {
                    result.add(trimmed)
                }
            }
            return result
        }

        internal fun eventFallsToday(
            begin: Long,
            end: Long,
            isAllDay: Boolean,
            localStart: Long,
            localEnd: Long,
            utcStart: Long,
            utcEnd: Long
        ): Boolean {
            val effectiveEnd = if (end > begin) end else begin + 1L
            return if (isAllDay) {
                begin < utcEnd && effectiveEnd > utcStart
            } else {
                begin < localEnd && effectiveEnd > localStart
            }
        }
    }

    fun hasCalendarPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED

    /** Consulta los eventos de HOY en los calendarios visibles del dispositivo. */
    fun getTodayEvents(): List<CalendarEventItem> {
        if (!hasCalendarPermission()) {
            throw SecurityException("READ_CALENDAR permission not granted")
        }

        val localStartCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val localEndCal = (localStartCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val localStart = localStartCal.timeInMillis
        val localEnd = localEndCal.timeInMillis

        val utcStartCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localStartCal.get(Calendar.YEAR),
                localStartCal.get(Calendar.MONTH),
                localStartCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        val utcStart = utcStartCal.timeInMillis
        val utcEnd = (utcStartCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

        val queryStart = minOf(localStart, utcStart)
        val queryEnd = maxOf(localEnd, utcEnd) - 1L

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, queryStart)
        ContentUris.appendId(uriBuilder, queryEnd)

        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY
        )

        val untitledFallback = LanguageManager.getLocalizedString(context, R.string.calendar_event_untitled)
        val events = mutableListOf<CalendarEventItem>()

        context.contentResolver.query(
            uriBuilder.build(),
            projection,
            EVENTS_SELECTION,
            null,
            "${CalendarContract.Instances.BEGIN} ASC"
        )?.use { cursor ->
            val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
            val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
            val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
            val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)

            if (titleIdx < 0 || beginIdx < 0 || endIdx < 0 || allDayIdx < 0) {
                return emptyList()
            }

            while (cursor.moveToNext()) {
                val begin = cursor.getLong(beginIdx)
                val end = cursor.getLong(endIdx)
                val isAllDay = cursor.getInt(allDayIdx) == 1

                if (!eventFallsToday(begin, end, isAllDay, localStart, localEnd, utcStart, utcEnd)) {
                    continue
                }

                val rawTitle = cursor.getString(titleIdx)
                val title = rawTitle?.takeIf { it.isNotBlank() } ?: untitledFallback
                events.add(CalendarEventItem(title, begin))
            }
        }

        return events
    }
}
