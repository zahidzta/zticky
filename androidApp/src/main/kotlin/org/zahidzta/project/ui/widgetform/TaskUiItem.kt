package org.zahidzta.project.ui.widgetform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.atomic.AtomicLong

private val taskUidGenerator = AtomicLong(1L)

class TaskUiItem(
    text: String = "",
    completed: Boolean = false,
    isFromCalendar: Boolean = false,
    val uid: Long = taskUidGenerator.getAndIncrement()
) {
    var text by mutableStateOf(text)
    var completed by mutableStateOf(completed)
    var isFromCalendar by mutableStateOf(isFromCalendar)
}
