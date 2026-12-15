package org.zahidzta.project

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.zahidzta.project.ui.dashboard.NotesViewModel
import org.zahidzta.project.ui.dashboard.NotesViewModelFactory
import org.zahidzta.project.ui.navigation.AppNavGraph
import org.zahidzta.project.ui.navigation.Routes
import org.zahidzta.project.ui.theme.ZtickyTheme
import org.zahidzta.project.work.CalendarObserverScheduler
import org.zahidzta.project.work.CalendarSyncCoordinator

class MainActivity : AppCompatActivity() {

    private data class WidgetOpenRequest(val noteId: Long, val nonce: Long)

    private val pendingWidgetOpen = MutableStateFlow<WidgetOpenRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleWidgetIntent(intent)

        setContent {
            val appContainer = (application as ZtickyApp).appContainer

            val notesViewModel: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(
                    repository = appContainer.notesRepository,
                    wallpaperApplier = appContainer.wallpaperApplier,
                    activeWallpaperPreferences = appContainer.activeWallpaperPreferences,
                    widgetPinner = appContainer.widgetPinner,
                    appContext = applicationContext
                )
            )
            val navController = rememberNavController()

            val themeMode by appContainer.themePreferences.themeMode.collectAsState(initial = null)
            val resolvedThemeMode = themeMode ?: return@setContent
            val widgetOpenRequest by pendingWidgetOpen.collectAsState()

            ZtickyTheme(
                themeMode = resolvedThemeMode,
                onDarkThemeChanged = { isDark ->
                    val barStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                }
            ) {
                AppNavGraph(
                    navController = navController,
                    notesViewModel = notesViewModel,
                    repository = appContainer.notesRepository,
                    wallpaperApplier = appContainer.wallpaperApplier,
                    activeWallpaperPreferences = appContainer.activeWallpaperPreferences,
                    calendarReader = appContainer.calendarReader,
                    widgetPinner = appContainer.widgetPinner,
                    themePreferences = appContainer.themePreferences
                )

                LaunchedEffect(widgetOpenRequest) {
                    widgetOpenRequest?.let { request ->
                        navController.navigate(Routes.WidgetForm.createRoute(request.noteId)) {
                            popUpTo(Routes.Dashboard.route) { inclusive = false }
                            launchSingleTop = true
                        }
                        pendingWidgetOpen.value = null
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch {
            try {
                val hasConnected = CalendarSyncCoordinator.syncConnectedNotes(applicationContext)
                if (hasConnected) {
                    CalendarObserverScheduler.schedule(applicationContext)
                } else {
                    CalendarObserverScheduler.cancel(applicationContext)
                }
            } catch (_: Exception) {
                // Best-effort foreground sync; background workers remain scheduled.
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        val noteId = intent?.getLongExtra(EXTRA_WIDGET_NOTE_ID, -1L) ?: -1L
        if (noteId > 0L) {
            pendingWidgetOpen.value = WidgetOpenRequest(noteId, System.nanoTime())
            intent?.removeExtra(EXTRA_WIDGET_NOTE_ID)
        }
    }

    companion object {
        const val EXTRA_WIDGET_NOTE_ID = "extra_widget_note_id"
    }
}
