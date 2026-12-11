package com.simpletodo.app.ui

import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpletodo.app.R
import com.simpletodo.app.data.AppThemeMode
import com.simpletodo.app.data.TaskItem
import com.simpletodo.app.data.TaskPriority
import com.simpletodo.app.data.TaskSortOption
import com.simpletodo.app.data.TaskStats
import com.simpletodo.app.data.TaskTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun TodoScreen(
    uiState: TodoUiState,
    onSelectTab: (TaskTab) -> Unit,
    onSelectSort: (TaskSortOption) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddTask: (title: String, notes: String, priority: TaskPriority, reminderAtMillis: Long?) -> Unit,
    onUpdateTask: (existing: TaskItem, title: String, notes: String, priority: TaskPriority, reminderAtMillis: Long?) -> Unit,
    onToggleComplete: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onPickBackgroundFromGallery: () -> Unit,
    onChangeBackgroundDim: (Float) -> Unit,
    onClearBackground: () -> Unit,
    onDismissStatusMessage: () -> Unit
) {
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<TaskItem?>(null) }
    var showClearCompletedDialog by remember { mutableStateOf(false) }
    var showNotificationDeniedDialog by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onDismissStatusMessage()
        }
    }

    val backgroundBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        uiState.appearance.backgroundPath,
        uiState.appearance.backgroundVersion
    ) {
        val path = uiState.appearance.backgroundPath
        value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    BitmapFactory.decodeFile(path)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    val hasCustomBg = backgroundBitmap != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (backgroundBitmap != null) {
            Image(
                bitmap = backgroundBitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.background.copy(
                            alpha = uiState.appearance.backgroundDim
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Minimal Apple-style Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${DateTimeUtils.formatHeaderDate(uiState.nowMillis)} • MADE BY P.SARKAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Nikola To-Do",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (uiState.overdueCount > 0) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${uiState.overdueCount} OVERDUE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    onClick = { showAppearanceSheet = true },
                    color = MaterialTheme.colorScheme.surface.copy(
                        alpha = if (hasCustomBg) 0.90f else 1f
                    ),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_wallpaper),
                            contentDescription = "Theme and background",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search tasks, notes, or priority...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(
                        alpha = if (hasCustomBg) 0.90f else 1f
                    ),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(
                        alpha = if (hasCustomBg) 0.86f else 1f
                    ),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Main scrollable body (Bento cards + sort bar + banners + task cards)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 116.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "bento_overview") {
                    BentoOverviewRow(
                        stats = uiState.stats,
                        hasCustomBackground = hasCustomBg
                    )
                }

                item(key = "sort_and_actions") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SORT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TaskSortOption.entries.forEach { option ->
                            val selected = uiState.sortOption == option
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSort(option) },
                                label = { Text(option.label) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(
                                        alpha = if (hasCustomBg) 0.88f else 1f
                                    ),
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        if (uiState.selectedTab == TaskTab.COMPLETED && uiState.completedCount > 0) {
                            OutlinedButton(
                                onClick = { showClearCompletedDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear")
                            }
                        }
                    }
                }

                if (!uiState.areNotificationsEnabled &&
                    (uiState.notificationPermissionDeniedByUser || uiState.hasActiveReminders)
                ) {
                    item(key = "notif_warning") {
                        PermissionWarningBanner(
                            title = "Notifications are disabled",
                            message = "Task reminders cannot appear while notifications are off. Open Android Settings → Apps → Nikola To-Do → Notifications → Allow notifications.",
                            actionLabel = "Open Settings",
                            onAction = onOpenNotificationSettings
                        )
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !uiState.canScheduleExactAlarms &&
                    uiState.hasActiveReminders
                ) {
                    item(key = "alarm_warning") {
                        PermissionWarningBanner(
                            title = "Exact alarms are off",
                            message = "Reminders still deliver, but may be delayed slightly. Enable \"Alarms & reminders\" in Android Settings for exact timing.",
                            actionLabel = "Allow Exact Alarms",
                            onAction = onOpenExactAlarmSettings
                        )
                    }
                }

                if (uiState.visibleTasks.isEmpty()) {
                    item(key = "empty_state") {
                        EmptyStateView(
                            tab = uiState.selectedTab,
                            hasSearchQuery = uiState.searchQuery.isNotBlank(),
                            searchQuery = uiState.searchQuery,
                            hasCustomBackground = hasCustomBg,
                            onClearSearch = { onSearchQueryChange("") },
                            onCreateTask = {
                                editingTask = null
                                showEditorSheet = true
                            }
                        )
                    }
                } else {
                    items(
                        items = uiState.visibleTasks,
                        key = { it.id }
                    ) { task ->
                        TaskCard(
                            task = task,
                            nowMillis = uiState.nowMillis,
                            hasCustomBackground = hasCustomBg,
                            onToggleComplete = { onToggleComplete(task.id) },
                            onEdit = {
                                editingTask = task
                                showEditorSheet = true
                            },
                            onDelete = { pendingDeleteTask = task }
                        )
                    }
                }
            }
        }

        // Snackbar above floating dock
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        )

        // Apple-style Floating Pill Navigation Bar + Separate Circular '+' Button
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                shape = RoundedCornerShape(32.dp),
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockTabPill(
                        label = "Active (${uiState.activeCount})",
                        selected = uiState.selectedTab == TaskTab.ACTIVE,
                        onClick = { onSelectTab(TaskTab.ACTIVE) },
                        modifier = Modifier.weight(1f)
                    )
                    DockTabPill(
                        label = "Done (${uiState.completedCount})",
                        selected = uiState.selectedTab == TaskTab.COMPLETED,
                        onClick = { onSelectTab(TaskTab.COMPLETED) },
                        modifier = Modifier.weight(1f)
                    )
                    DockActionPill(
                        label = "Theme",
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }

            Surface(
                onClick = {
                    editingTask = null
                    showEditorSheet = true
                },
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                shadowElevation = 10.dp,
                modifier = Modifier.size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Task",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }

    if (showEditorSheet) {
        TaskEditorSheet(
            existingTask = editingTask,
            onDismiss = {
                showEditorSheet = false
                editingTask = null
            },
            onSave = { title, notes, priority, reminderAtMillis ->
                val currentEditing = editingTask
                if (currentEditing == null) {
                    onAddTask(title, notes, priority, reminderAtMillis)
                } else {
                    onUpdateTask(currentEditing, title, notes, priority, reminderAtMillis)
                }
                showEditorSheet = false
                editingTask = null
                if (reminderAtMillis != null && !uiState.areNotificationsEnabled) {
                    showNotificationDeniedDialog = true
                }
            },
            onRequestNotificationPermission = onRequestNotificationPermission
        )
    }

    if (showAppearanceSheet) {
        AppearanceSheet(
            appearance = uiState.appearance,
            onSelectThemeMode = onSelectThemeMode,
            onPickBackgroundFromGallery = onPickBackgroundFromGallery,
            onChangeBackgroundDim = onChangeBackgroundDim,
            onClearBackground = onClearBackground,
            onDismiss = { showAppearanceSheet = false }
        )
    }

    pendingDeleteTask?.let { taskToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTask = null },
            title = { Text("Delete Task?") },
            text = {
                Text("Delete \"${taskToDelete.title}\"? This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask(taskToDelete.id)
                        pendingDeleteTask = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteTask = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showClearCompletedDialog) {
        AlertDialog(
            onDismissRequest = { showClearCompletedDialog = false },
            title = { Text("Clear Completed Tasks?") },
            text = {
                Text("Remove all ${uiState.completedCount} completed tasks? Active tasks will not be affected.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearCompleted()
                        showClearCompletedDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearCompletedDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showNotificationDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDeniedDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null
                )
            },
            title = { Text("Enable Notifications for Reminders") },
            text = {
                Text(
                    "Your task and reminder were saved, but notifications are currently disabled.\n\n" +
                        "To receive reminder alerts, tap Open Settings below (or open Android Settings → Apps → Nikola To-Do → Notifications) and turn on Allow notifications."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNotificationDeniedDialog = false
                        onOpenNotificationSettings()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showNotificationDeniedDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Not Now")
                }
            }
        )
    }
}

@Composable
private fun BentoOverviewRow(
    stats: TaskStats,
    hasCustomBackground: Boolean
) {
    val cardAlpha = if (hasCustomBackground) 0.90f else 1f
    val animatedProgress by animateFloatAsState(
        targetValue = stats.completionRatio,
        animationSpec = tween(durationMillis = 450),
        label = "completionRing"
    )
    val pct = (stats.completionRatio * 100f).roundToInt()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left Apple Bento Card: Completion Progress Ring
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "PROGRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${stats.completedCount}/${stats.totalCount} done",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val ringColor = MaterialTheme.colorScheme.primary
                    val trackColor = MaterialTheme.colorScheme.outline
                    Canvas(modifier = Modifier.size(46.dp)) {
                        val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        if (animatedProgress > 0f) {
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = stroke
                            )
                        }
                    }
                }
            }
        }

        // Right Apple Bento Card: Focus & Vertical Bars
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "FOCUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${stats.activeCount}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                stats.overdueCount > 0 -> "${stats.overdueCount} overdue"
                                stats.dueTodayCount > 0 -> "${stats.dueTodayCount} due today"
                                else -> "active tasks"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (stats.overdueCount > 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    // Minimalist vertical bars inspired by the Sleep widget
                    val maxVal = maxOf(
                        1,
                        stats.activeCount,
                        stats.completedCount,
                        stats.dueTodayCount,
                        stats.highPriorityActiveCount
                    ).toFloat()
                    val bars = listOf(
                        (stats.activeCount / maxVal).coerceIn(0.22f, 1f),
                        (stats.dueTodayCount / maxVal).coerceIn(0.22f, 1f),
                        (stats.highPriorityActiveCount / maxVal).coerceIn(0.22f, 1f),
                        (stats.completedCount / maxVal).coerceIn(0.22f, 1f),
                        if (stats.overdueCount > 0) 1f else 0.22f
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(42.dp)
                    ) {
                        bars.forEachIndexed { idx, ratio ->
                            val isHighlight = idx == 0 || (idx == 4 && stats.overdueCount > 0)
                            val barColor = when {
                                idx == 4 && stats.overdueCount > 0 -> MaterialTheme.colorScheme.error
                                isHighlight -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                            }
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height((40f * ratio).dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.height(50.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        }
    }
}

@Composable
private fun DockActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.height(50.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
private fun PermissionWarningBanner(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun EmptyStateView(
    tab: TaskTab,
    hasSearchQuery: Boolean,
    searchQuery: String,
    hasCustomBackground: Boolean,
    onClearSearch: () -> Unit,
    onCreateTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(
            alpha = if (hasCustomBackground) 0.90f else 1f
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 34.dp)
        ) {
            Icon(
                imageVector = if (hasSearchQuery) Icons.Default.Search else Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = when {
                    hasSearchQuery -> "No matching tasks"
                    tab == TaskTab.ACTIVE -> "All clear"
                    else -> "No completed tasks yet"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    hasSearchQuery -> "No tasks match \"$searchQuery\"."
                    tab == TaskTab.ACTIVE -> "Tap the + button below to create a task with notes, priority, and a reminder."
                    else -> "Completed tasks appear here along with their completion date and time."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (hasSearchQuery) {
                OutlinedButton(
                    onClick = onClearSearch,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Clear Search")
                }
            } else if (tab == TaskTab.ACTIVE) {
                Button(
                    onClick = onCreateTask,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Create First Task")
                }
            }
        }
    }
}
