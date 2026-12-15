package org.zahidzta.project.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.CheckboxDefaults
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import org.zahidzta.project.MainActivity
import org.zahidzta.project.R
import org.zahidzta.project.ZtickyApp
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.WidgetContentType
import org.zahidzta.project.ui.settings.LanguageManager

class ZtickyWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContainer = (context.applicationContext as ZtickyApp).appContainer
        val initialPrefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
        val noteId = initialPrefs[WidgetContentSync.NoteIdKey] ?: -1L

        if (noteId != -1L && initialPrefs[WidgetContentSync.CachedTitleKey] == null) {
            val note = appContainer.notesRepository.getNoteById(noteId)
            if (note != null) {
                val tasks = appContainer.notesRepository.getTasksForNoteOnce(noteId)
                WidgetContentSync.syncSingleWidget(context, id, note, tasks)
            } else {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { current ->
                    current.toMutablePreferences().apply {
                        WidgetContentSync.clearWidgetNoteState(this)
                    }
                }
            }
        }

        provideContent {
            val prefs = currentState<Preferences>()
            val currentNoteId = prefs[WidgetContentSync.NoteIdKey] ?: -1L
            val cachedTitle = prefs[WidgetContentSync.CachedTitleKey]
            val cachedTasks = WidgetContentSync.decodeTasks(prefs[WidgetContentSync.CachedTasksKey])
            val cachedContentType = prefs[WidgetContentSync.CachedContentTypeKey]
                ?.let { raw -> WidgetContentType.entries.firstOrNull { it.name == raw } }
                ?: WidgetContentType.LISTA
            val backgroundId = prefs[WidgetContentSync.CachedBackgroundIdKey] ?: "style_1"
            val fontFamilyName = prefs[WidgetContentSync.CachedFontFamilyKey] ?: "Default"
            val textSize = (prefs[WidgetContentSync.CachedTextSizeKey] ?: 16f).coerceIn(12f, 24f)
            val pageBackgroundColor = prefs[WidgetContentSync.CachedPageBgColorKey] ?: 0x00000000L
            val noteColor = prefs[WidgetContentSync.CachedNoteColorKey] ?: resolveLegacyWidgetColor(backgroundId)
            val textColor = prefs[WidgetContentSync.CachedTextColorKey] ?: 0xFFF2F2F5L
            val noteStyle = prefs[WidgetContentSync.CachedNoteStyleKey]
                ?.let { raw -> NoteStyle.entries.firstOrNull { it.name == raw } }
                ?: NoteStyle.CLASSIC

            WidgetContent(
                noteId = currentNoteId,
                prefs = prefs,
                title = cachedTitle,
                taskPairs = cachedTasks,
                contentType = cachedContentType,
                pageBackgroundColor = pageBackgroundColor,
                noteColor = noteColor,
                textColor = textColor,
                noteStyle = noteStyle,
                fontFamilyName = fontFamilyName,
                textSize = textSize
            )
        }
    }
}

private fun resolveLegacyWidgetColor(backgroundId: String): Long = when (backgroundId) {
    "style_2" -> 0xFF2E2E3AL
    else -> 0xFF1C1C22L
}

private fun resolveGlanceFontFamily(fontFamily: String): FontFamily = when (fontFamily) {
    "Serif" -> FontFamily.Serif
    "Monospace" -> FontFamily.Monospace
    "Cursive" -> FontFamily.Cursive
    else -> FontFamily.SansSerif
}

@Composable
private fun WidgetContent(
    noteId: Long,
    prefs: Preferences,
    title: String?,
    taskPairs: List<Pair<Long, String>>,
    contentType: WidgetContentType,
    pageBackgroundColor: Long,
    noteColor: Long,
    textColor: Long,
    noteStyle: NoteStyle,
    fontFamilyName: String,
    textSize: Float
) {
    val context = LocalContext.current
    val fontFamily = resolveGlanceFontFamily(fontFamilyName)
    val baseTextColor = Color(textColor)
    val primaryColor = ColorProvider(day = baseTextColor, night = baseTextColor)
    val secondaryColor = ColorProvider(day = baseTextColor.copy(alpha = 0.9f), night = baseTextColor.copy(alpha = 0.9f))
    val mutedColor = ColorProvider(day = baseTextColor.copy(alpha = 0.55f), night = baseTextColor.copy(alpha = 0.55f))
    val uncheckedColor = ColorProvider(day = baseTextColor.copy(alpha = 0.75f), night = baseTextColor.copy(alpha = 0.75f))
    val rawSize = LocalSize.current
    val widthDp = rawSize.width.value.takeIf { it.isFinite() && it >= 64f } ?: 200f
    val heightDp = rawSize.height.value.takeIf { it.isFinite() && it >= 64f } ?: 200f
    val isTransparentBg = ((pageBackgroundColor ushr 24) and 0xFFL) == 0L
    val metrics = WidgetShapeBitmapRenderer.computeMetrics(
        widthDp = widthDp,
        heightDp = heightDp,
        noteStyle = noteStyle,
        isTransparentBg = isTransparentBg,
        textSizeSp = textSize
    )
    val shapeBitmap = WidgetShapeBitmapRenderer.render(
        pageBackgroundColor = pageBackgroundColor,
        noteColor = noteColor,
        textColor = textColor,
        noteStyle = noteStyle,
        widthDp = widthDp,
        heightDp = heightDp,
        textSizeSp = textSize
    )
    val startPadding = metrics.contentStartDp.dp
    val endPadding = metrics.contentEndDp.dp
    val topPadding = metrics.contentTopDp.dp
    val bottomPadding = metrics.contentBottomDp.dp

    val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        if (noteId > 0L) {
            putExtra(MainActivity.EXTRA_WIDGET_NOTE_ID, noteId)
            data = Uri.parse("zticky://widget/$noteId")
        }
    }
    val openAppAction = actionStartActivity(openAppIntent)

    Box(modifier = GlanceModifier.fillMaxSize().clickable(openAppAction)) {
        Image(
            provider = ImageProvider(shapeBitmap),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = GlanceModifier.fillMaxSize()
        )

        if (noteId == -1L || title == null) {
            Column(
                modifier = GlanceModifier.fillMaxSize().padding(
                    start = startPadding,
                    end = endPadding,
                    top = topPadding,
                    bottom = bottomPadding
                )
            ) {
                Text(
                    text = LanguageManager.getLocalizedString(context, R.string.widget_configure_prompt),
                    style = TextStyle(color = primaryColor, fontFamily = fontFamily)
                )
            }
        } else {
            val isChecklist = contentType == WidgetContentType.CHECKLIST

            Column(
                modifier = GlanceModifier.fillMaxSize().padding(
                    start = startPadding,
                    end = endPadding,
                    top = topPadding,
                    bottom = bottomPadding
                )
            ) {
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        modifier = GlanceModifier.fillMaxWidth().clickable(openAppAction),
                        style = TextStyle(
                            color = primaryColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            fontSize = (textSize + 2f).sp
                        )
                    )
                    if (noteStyle == NoteStyle.CLASSIC) {
                        Spacer(modifier = GlanceModifier.height(6.dp))
                        Spacer(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(baseTextColor.copy(alpha = 0.14f))
                        )
                        Spacer(modifier = GlanceModifier.height(8.dp))
                    } else if (noteStyle == NoteStyle.HEADER_CARD) {
                        Spacer(modifier = GlanceModifier.height(14.dp))
                    } else {
                        Spacer(modifier = GlanceModifier.height(8.dp))
                    }
                }

                if (taskPairs.isEmpty()) {
                    Text(
                        text = LanguageManager.getLocalizedString(context, R.string.widget_empty_tasks),
                        style = TextStyle(
                            color = mutedColor,
                            fontFamily = fontFamily,
                            fontSize = textSize.sp
                        )
                    )
                } else {
                    LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                        items(taskPairs, itemId = { it.first }) { (taskId, taskText) ->
                            val itemModifier = if (isChecklist) {
                                GlanceModifier.fillMaxWidth().padding(bottom = 4.dp)
                            } else {
                                GlanceModifier.fillMaxWidth().clickable(openAppAction).padding(bottom = 4.dp)
                            }
                            Column(modifier = itemModifier) {
                                if (isChecklist) {
                                    val checkedState = prefs[ToggleTaskAction.taskCompletedKey(taskId)] ?: false
                                    CheckBox(
                                        checked = checkedState,
                                        onCheckedChange = actionRunCallback<ToggleTaskAction>(
                                            actionParametersOf(ToggleTaskAction.TaskIdKey to taskId)
                                        ),
                                        text = taskText,
                                        style = TextStyle(
                                            color = if (checkedState) mutedColor else primaryColor,
                                            fontFamily = fontFamily,
                                            fontSize = (textSize - 1f).coerceAtLeast(12f).sp,
                                            textDecoration = if (checkedState) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = ColorProvider(day = Color(0xFF2F6FEE), night = Color(0xFF2F6FEE)),
                                            uncheckedColor = uncheckedColor
                                        )
                                    )
                                } else {
                                    Text(
                                        text = "•  $taskText",
                                        style = TextStyle(
                                            color = secondaryColor,
                                            fontFamily = fontFamily,
                                            fontSize = (textSize - 1f).coerceAtLeast(12f).sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
