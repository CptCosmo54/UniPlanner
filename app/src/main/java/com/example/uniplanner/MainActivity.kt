package com.example.uniplanner

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.uniplanner.ui.theme.UniPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UniPlannerApp()
        }
    }
}

@Composable
fun UniPlannerApp() {
    // 1) Contexto + DataStore
    val appContext = LocalContext.current.applicationContext
    val store = remember { UniPlannerDataStore(appContext) }

    // 2) Pedir permiso de notificaciones (Android 13+)
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        // opcional: podrías guardar "granted" en datastore si quieres
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // 3) ViewModels con factory (orden correcto)
    val gradesViewModel: GradesViewModel =
        viewModel(factory = GradesViewModelFactory(store))

    val taskViewModel: TaskViewModel =
        viewModel(factory = TaskViewModelFactory(store, appContext))

    val settingsViewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModelFactory(store))

    // 4) Estado del modo oscuro desde settings
    val darkMode by settingsViewModel.darkMode.collectAsState()

    // 5) NavController
    val navController = rememberNavController()
    val items = listOf("home", "grades", "chat", "settings")

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 6) Theme dinámico
    UniPlannerTheme(darkTheme = darkMode) {
        Scaffold(
            // ✅ FAB solo en Home
            floatingActionButton = {
                if (currentRoute == "home") {
                    Box(Modifier.fillMaxWidth()) {
                        FloatingActionButton(
                            onClick = { navController.navigate("create_task") },
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .align(Alignment.CenterStart)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Agregar tarea")
                        }
                    }
                }
            },
            floatingActionButtonPosition = FabPosition.Center,

            // ✅ BottomBar estilo WhatsApp
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    items.forEach { screen ->
                        val icon = when (screen) {
                            "home" -> Icons.Filled.Home
                            "grades" -> Icons.Filled.Star
                            "chat" -> Icons.Filled.ChatBubble
                            "settings" -> Icons.Filled.Settings
                            else -> Icons.Filled.Home
                        }

                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = screen) },
                            label = { Text(screen.replaceFirstChar { it.uppercase() }) },
                            selected = currentRoute == screen,
                            onClick = {
                                navController.navigate(screen) {
                                    popUpTo("home")
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->

            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") { HomeSummaryScreen(navController, taskViewModel) }
                composable("grades") { GradesScreen(navController, gradesViewModel) }
                composable("chat") { ChatScreen() }
                composable("settings") { SettingsScreen(settingsViewModel) }

                composable("create_task") { CreateTaskScreen(navController, taskViewModel) }
                composable("create_subject") { CreateSubjectScreen(navController, gradesViewModel) }
            }
        }
    }
}
