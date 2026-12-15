package org.zahidzta.project.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.ui.components.DeleteConfirmationDialog
import org.zahidzta.project.ui.components.TechnicalCircleIconButton
import org.zahidzta.project.ui.components.TechnicalTopBar
import org.zahidzta.project.ui.components.WallpaperPreviewDialog
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

@Composable
fun DashboardScreen(
    viewModel: NotesViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToWallpaperForm: (Long?) -> Unit,
    onNavigateToWidgetForm: (Long?) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = DashboardTab.WALLPAPER.ordinal,
        pageCount = { DashboardTab.entries.size }
    )
    val coroutineScope = rememberCoroutineScope()
    val selectedTab = DashboardTab.entries[pagerState.currentPage]
    var noteToDelete by remember { mutableStateOf<NoteEntity?>(null) }
    val wallpaperNotes by viewModel.wallpaperNotes.collectAsState()
    val widgetNotes by viewModel.widgetNotes.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val statusMessage by viewModel.statusMessage.collectAsState()
    val wallpaperPreview by viewModel.wallpaperPreview.collectAsState()

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = ZtickyTokens.CardShape,
                    containerColor = AppColors.CardBackgroundAlt,
                    contentColor = AppColors.TextPrimary
                )
            }
        },
        topBar = {
            TechnicalTopBar(
                title = stringResource(R.string.app_name),
                trailingAction = {
                    TechnicalCircleIconButton(
                        onClick = onNavigateToSettings,
                        contentDescription = stringResource(R.string.settings_title),
                        icon = Icons.Outlined.Settings,
                        tint = AppColors.TextPrimary,
                        size = 40.dp,
                        iconSize = 24.dp
                    )
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (selectedTab == DashboardTab.WALLPAPER) {
                        onNavigateToWallpaperForm(null)
                    } else {
                        onNavigateToWidgetForm(null)
                    }
                },
                shape = ZtickyTokens.PillShape,
                containerColor = AppColors.Accent,
                contentColor = AppColors.OnAccent,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = {
                    Text(
                        text = stringResource(R.string.dashboard_fab_new),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            DashboardFilterChips(
                selectedTab = selectedTab,
                wallpaperCount = wallpaperNotes.size,
                widgetCount = widgetNotes.size,
                onSelectTab = { tab ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(tab.ordinal)
                    }
                }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageTab = DashboardTab.entries[page]
                val pageNotes = if (pageTab == DashboardTab.WALLPAPER) wallpaperNotes else widgetNotes

                if (pageNotes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ZtickyTokens.CardShape)
                                .background(AppColors.CardBackground)
                                .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, ZtickyTokens.CardShape)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.dashboard_empty_state),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (pageTab == DashboardTab.WALLPAPER) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 96.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(pageNotes, key = { it.id }) { note ->
                            val tasksFlow = remember(note.id) { viewModel.getTasksForNote(note.id) }
                            WallpaperPreviewCard(
                                note = note,
                                tasksFlow = tasksFlow,
                                onEdit = { onNavigateToWallpaperForm(note.id) },
                                onDelete = { noteToDelete = note },
                                onSet = { viewModel.requestSetWallpaper(note) }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 96.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(pageNotes, key = { it.id }) { note ->
                            val tasksFlow = remember(note.id) { viewModel.getTasksForNote(note.id) }
                            WidgetPreviewCard(
                                note = note,
                                tasksFlow = tasksFlow,
                                onEdit = { onNavigateToWidgetForm(note.id) },
                                onDelete = { noteToDelete = note },
                                onSet = { viewModel.requestPinWidget(note) }
                            )
                        }
                    }
                }
            }
        }
    }

    noteToDelete?.let { note ->
        DeleteConfirmationDialog(
            onCancel = { noteToDelete = null },
            onConfirm = {
                viewModel.deleteNote(note)
                noteToDelete = null
            }
        )
    }
    wallpaperPreview?.let { preview ->
        WallpaperPreviewDialog(
            bitmap = preview.bitmap,
            onConfirm = { viewModel.confirmSetWallpaper() },
            onCancel = { viewModel.cancelWallpaperPreview() }
        )
    }
}

@Composable
private fun DashboardFilterChips(
    selectedTab: DashboardTab,
    wallpaperCount: Int,
    widgetCount: Int,
    onSelectTab: (DashboardTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DashboardTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            val count = if (tab == DashboardTab.WALLPAPER) wallpaperCount else widgetCount
            Row(
                modifier = Modifier
                    .clip(ZtickyTokens.PillShape)
                    .background(if (isSelected) AppColors.AccentSurface else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(
                        horizontal = if (isSelected) 16.dp else 14.dp,
                        vertical = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(tab.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) AppColors.Accent else AppColors.TextPrimary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) AppColors.Accent.copy(alpha = 0.85f) else AppColors.TextSecondary
                )
            }
        }
    }
}
