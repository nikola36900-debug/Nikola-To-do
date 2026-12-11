package com.simpletodo.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.simpletodo.app.notifications.NotificationHelper
import com.simpletodo.app.ui.OpeningSplashOverlay
import com.simpletodo.app.ui.TodoScreen
import com.simpletodo.app.ui.TodoViewModel
import com.simpletodo.app.ui.theme.SimpleTodoTheme
import com.simpletodo.app.ui.theme.isThemeDark

class MainActivity : ComponentActivity() {

    private val viewModel: TodoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = isThemeDark(uiState.appearance.themeMode)

            LaunchedEffect(darkTheme) {
                val style = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            SimpleTodoTheme(themeMode = uiState.appearance.themeMode) {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    viewModel.onNotificationPermissionResult(granted)
                }

                // Uses GetContent("image/*") so Gallery / Photos / Files works on all Android devices
                val galleryPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    if (uri != null) {
                        viewModel.setBackgroundFromUri(uri)
                    }
                }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshPermissions()
                }

                LaunchedEffect(Unit) {
                    viewModel.refreshPermissions()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    TodoScreen(
                        uiState = uiState,
                        onSelectTab = viewModel::selectTab,
                        onSelectSort = viewModel::setSortOption,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onAddTask = viewModel::addTask,
                        onUpdateTask = viewModel::updateTask,
                        onToggleComplete = viewModel::toggleTaskCompletion,
                        onDeleteTask = viewModel::deleteTask,
                        onClearCompleted = viewModel::clearCompletedTasks,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasPostNotificationsPermission(this@MainActivity)
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.refreshPermissions()
                            }
                        },
                        onOpenNotificationSettings = {
                            NotificationHelper.openNotificationSettings(this@MainActivity)
                        },
                        onOpenExactAlarmSettings = {
                            NotificationHelper.openExactAlarmSettings(this@MainActivity)
                        },
                        onSelectThemeMode = viewModel::setThemeMode,
                        onPickBackgroundFromGallery = {
                            galleryPickerLauncher.launch("image/*")
                        },
                        onChangeBackgroundDim = viewModel::setBackgroundDim,
                        onClearBackground = viewModel::clearBackground,
                        onDismissStatusMessage = viewModel::clearStatusMessage
                    )

                    if (showSplash) {
                        OpeningSplashOverlay(
                            onFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }
}
