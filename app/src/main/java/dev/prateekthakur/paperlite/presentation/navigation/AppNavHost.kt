package dev.prateekthakur.paperlite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.prateekthakur.paperlite.presentation.screen.DocumentEditorScreen
import dev.prateekthakur.paperlite.presentation.viewmodel.DocumentEditIntent
import dev.prateekthakur.paperlite.presentation.viewmodel.DocumentEditViewModel

@Composable
fun AppNavHost(start: String, navHostController: NavHostController = rememberNavController()) {
    NavHost(navController = navHostController, startDestination = start){
        composable("/document") {
            val documentEditViewModel: DocumentEditViewModel = hiltViewModel()
            val document by documentEditViewModel.state.collectAsStateWithLifecycle()
            documentEditViewModel(DocumentEditIntent.OpenDocument(""))
            DocumentEditorScreen(document = document.document, documentEditViewModel::invoke)
        }
    }
}