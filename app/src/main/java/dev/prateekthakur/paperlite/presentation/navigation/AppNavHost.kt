package dev.prateekthakur.paperlite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.prateekthakur.paperlite.presentation.screen.editor.DocumentEditorScreen
import dev.prateekthakur.paperlite.presentation.screen.documents.DocumentsScreen
import dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel.DocumentEditIntent
import dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel.DocumentEditViewModel
import dev.prateekthakur.paperlite.presentation.screen.documents.viewmodel.DocumentsViewModel

@Composable
fun AppNavHost(start: AppRoute = AppRoute.Home, navHostController: NavHostController = rememberNavController()) {

    NavHost(navController = navHostController, startDestination = start) {

        composable<AppRoute.Home> {
            val documentsViewModel: DocumentsViewModel = hiltViewModel()
            val documentsState by documentsViewModel.state.collectAsStateWithLifecycle()
            DocumentsScreen(documentsState, documentsViewModel::invoke, navHostController)
        }

        composable<AppRoute.Document> {
            val documentEditViewModel: DocumentEditViewModel = hiltViewModel()
            val document by documentEditViewModel.state.collectAsStateWithLifecycle()
            val route = it.toRoute<AppRoute.Document>()

            LaunchedEffect(Unit) {
                if(route.id != null){
                    documentEditViewModel.invoke(DocumentEditIntent.OpenDocument(route.id))
                }
            }

            DocumentEditorScreen(document = document, documentEditViewModel::invoke, navHostController)
        }
    }
}