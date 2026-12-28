package io.github.prateekthakur272.paperlite.presentation.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.presentation.screen.documents.DocumentsScreen
import io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel.DocumentsViewModel
import io.github.prateekthakur272.paperlite.presentation.screen.editor.DocumentEditorScreen
import io.github.prateekthakur272.paperlite.presentation.screen.editor.viewmodel.DocumentEditIntent
import io.github.prateekthakur272.paperlite.presentation.screen.editor.viewmodel.DocumentEditViewModel
import io.github.prateekthakur272.paperlite.presentation.screen.reminders.RemindersScreen
import io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel.RemindersViewModel
import io.github.prateekthakur272.paperlite.presentation.screen.settings.LicensesScreen
import io.github.prateekthakur272.paperlite.presentation.screen.settings.SettingsScreen
import io.github.prateekthakur272.paperlite.presentation.screen.settings.viewmodel.SettingsViewModel

@Composable
fun AppNavHost(
    start: AppRoute = AppRoute.Home,
    navHostController: NavHostController = rememberNavController(),
    deepLinkDocumentId: String? = null,
    openRemindersDeepLink: Boolean = false,
    onDeepLinkConsumed: () -> Unit = {}
) {
    LaunchedEffect(deepLinkDocumentId, openRemindersDeepLink) {
        if (!deepLinkDocumentId.isNullOrBlank()) {
            navHostController.navigate(AppRoute.Document(deepLinkDocumentId))
            onDeepLinkConsumed()
        } else if (openRemindersDeepLink) {
            navHostController.navigate(AppRoute.Reminders) {
                popUpTo(navHostController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            onDeepLinkConsumed()
        }
    }

    NavHost(navController = navHostController, startDestination = start) {

        composable<AppRoute.Home> {
            val documentsViewModel: DocumentsViewModel = hiltViewModel()
            val documentsState by documentsViewModel.state.collectAsStateWithLifecycle()
            DocumentsScreen(
                documentsState = documentsState,
                documentsAction = documentsViewModel::invoke,
                navHostController = navHostController,
                bottomNavBar = {
                    MainBottomNavBar(
                        current = AppRoute.Home,
                        navHostController = navHostController
                    )
                }
            )
        }

        composable<AppRoute.Reminders> {
            val remindersViewModel: RemindersViewModel = hiltViewModel()
            val remindersState by remindersViewModel.state.collectAsStateWithLifecycle()
            RemindersScreen(
                state = remindersState,
                onAction = remindersViewModel::invoke,
                navHostController = navHostController,
                bottomBar = {
                    MainBottomNavBar(
                        current = AppRoute.Reminders,
                        navHostController = navHostController
                    )
                }
            )
        }

        composable<AppRoute.Settings> {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val statusMessage by settingsViewModel.statusMessage.collectAsStateWithLifecycle()
            SettingsScreen(
                settings = settings,
                statusMessage = statusMessage,
                onClearStatusMessage = settingsViewModel::clearStatusMessage,
                onSetThemeMode = settingsViewModel::setThemeMode,
                onSetDefaultFontSize = settingsViewModel::setDefaultFontSize,
                onSetDefaultGridView = settingsViewModel::setDefaultGridView,
                onSetUrlPreviewsEnabled = settingsViewModel::setUrlPreviewsEnabled,
                onExportBackup = settingsViewModel::exportBackup,
                onImportBackup = settingsViewModel::importBackup,
                onImportMarkdown = settingsViewModel::importMarkdownFiles,
                onOpenLicenses = { navHostController.navigate(AppRoute.Licenses) },
                bottomBar = {
                    MainBottomNavBar(
                        current = AppRoute.Settings,
                        navHostController = navHostController
                    )
                }
            )
        }

        composable<AppRoute.Licenses> {
            LicensesScreen(
                onBack = {
                    if (navHostController.previousBackStackEntry != null) {
                        navHostController.popBackStack()
                    }
                }
            )
        }

        composable<AppRoute.Document> {
            val documentEditViewModel: DocumentEditViewModel = hiltViewModel()
            val editorState by documentEditViewModel.state.collectAsStateWithLifecycle()
            val route = it.toRoute<AppRoute.Document>()

            LaunchedEffect(route.id) {
                if (route.id != null) {
                    documentEditViewModel(DocumentEditIntent.OpenDocument(route.id))
                }
            }

            DocumentEditorScreen(
                state = editorState,
                onIntent = documentEditViewModel::invoke,
                navHostController = navHostController
            )
        }
    }
}

private data class NavTabItem(
    val route: AppRoute,
    val label: String,
    val iconRes: Int
)

@Composable
private fun MainBottomNavBar(
    current: AppRoute,
    navHostController: NavHostController
) {
    val items = listOf(
        NavTabItem(AppRoute.Home, "Notes", R.drawable.text),
        NavTabItem(AppRoute.Reminders, "Reminders", R.drawable.reminder),
        NavTabItem(AppRoute.Settings, "Settings", R.drawable.ic_settings)
    )

    NavigationBar {
        items.forEach { item ->
            val selected = current == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navHostController.navigate(item.route) {
                            popUpTo(navHostController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}
