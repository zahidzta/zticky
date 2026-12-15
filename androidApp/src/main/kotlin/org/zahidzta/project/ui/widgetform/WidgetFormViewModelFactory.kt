package org.zahidzta.project.ui.widgetform

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.zahidzta.project.calendar.CalendarReader
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.widget.WidgetPinner

class WidgetFormViewModelFactory(
    private val repository: NotesRepository,
    private val calendarReader: CalendarReader,
    private val widgetPinner: WidgetPinner,
    private val context: Context,
    private val noteId: Long?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return WidgetFormViewModel(repository, calendarReader, widgetPinner, context, noteId) as T
    }
}