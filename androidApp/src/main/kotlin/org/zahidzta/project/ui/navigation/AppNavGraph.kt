package org.zahidzta.project.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.zahidzta.project.calendar.CalendarReader
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.ui.dashboard.DashboardScreen
import org.zahidzta.project.ui.dashboard.NotesViewModel
import org.zahidzta.project.ui.settings.SettingsScreen
import org.zahidzta.project.ui.settings.SettingsViewModel
import org.zahidzta.project.ui.settings.SettingsViewModelFactory
import org.zahidzta.project.ui.theme.ThemePreferences
import org.zahidzta.project.ui.wallpaperform.WallpaperFormScreen
import org.zahidzta.project.ui.wallpaperform.WallpaperFormViewModel
import org.zahidzta.project.ui.wallpaperform.WallpaperFormViewModelFactory
import org.zahidzta.project.ui.widgetform.WidgetFormScreen
import org.zahidzta.project.ui.widgetform.WidgetFormViewModel
import org.zahidzta.project.ui.widgetform.WidgetFormViewModelFactory
import org.zahidzta.project.wallpaper.ActiveWallpaperPreferences
import org.zahidzta.project.wallpaper.WallpaperApplier
import org.zahidzta.project.widget.WidgetPinner

@Composable
fun AppNavGraph(
    navController: NavHostController,
    notesViewModel: NotesViewModel,
    repository: NotesRepository,
    wallpaperApplier: WallpaperApplier,
    activeWallpaperPreferences: ActiveWallpaperPreferences,
    calendarReader: CalendarReader,
    widgetPinner: WidgetPinner,
    themePreferences: ThemePreferences
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Dashboard.route
    ) {
        composable(Routes.Dashboard.route) {
            DashboardScreen(
                viewModel = notesViewModel,
                onNavigateToSettings = {
                    navController.navigate(Routes.Settings.route)
                },
                onNavigateToWallpaperForm = { noteId ->
                    navController.navigate(Routes.WallpaperForm.createRoute(noteId))
                },
                onNavigateToWidgetForm = { noteId ->
                    navController.navigate(Routes.WidgetForm.createRoute(noteId))
                }
            )
        }

        composable(Routes.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(themePreferences)
            )
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.WallpaperForm.route,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId")
            val context = LocalContext.current.applicationContext
            val viewModel: WallpaperFormViewModel = viewModel(
                factory = WallpaperFormViewModelFactory(
                    repository = repository,
                    wallpaperApplier = wallpaperApplier,
                    activeWallpaperPreferences = activeWallpaperPreferences,
                    calendarReader = calendarReader,
                    appContext = context,
                    noteId = noteId
                )
            )
            WallpaperFormScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.WidgetForm.route,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId")
            val context = LocalContext.current.applicationContext
            val viewModel: WidgetFormViewModel = viewModel(
                factory = WidgetFormViewModelFactory(
                    repository = repository,
                    calendarReader = calendarReader,
                    widgetPinner = widgetPinner,
                    context = context,
                    noteId = noteId
                )
            )
            WidgetFormScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
