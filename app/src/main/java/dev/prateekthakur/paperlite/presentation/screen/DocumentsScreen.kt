package dev.prateekthakur.paperlite.presentation.screen

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.prateekthakur.paperlite.R
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.presentation.viewmodel.DocumentsAction
import dev.prateekthakur.paperlite.presentation.viewmodel.DocumentsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(documentsState: DocumentsState, documentsAction: (DocumentsAction) -> Unit, navHostController: NavHostController) {

    LaunchedEffect(Unit) {
        documentsAction(DocumentsAction.LOAD)
    }

    Text(documentsState.toString())

    Scaffold(topBar = {
        TopAppBar(title = {
            Text("Documents")
        })
    }, floatingActionButton = {
        FloatingActionButton(onClick = {
            navHostController.navigate("/document")
        }) {
            Icon(painterResource(R.drawable.create), contentDescription = null)
        }
    }, containerColor = MaterialTheme.colorScheme.surface) { safePadding ->
        LazyVerticalGrid(
            modifier = Modifier
                .padding(safePadding)
                .padding(16.dp),
            columns = GridCells.Adaptive(100.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            items(documentsState.documents) {
                DocumentGridView(it, onClick = {
                    navHostController.navigate("/document?id=${it.id}")
                })
            }
        }
    }
}


@Composable
fun DocumentGridView(document: Document, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val createdDate = DateFormat.format("dd MMM yyyy", document.createdAt).toString()
        Box(
            modifier = Modifier
                .aspectRatio(3 / 4f)
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable {
                    onClick()
                }
        )
        Spacer(Modifier.height(8.dp))
        Text(document.title, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(createdDate, style = MaterialTheme.typography.labelSmall)
    }
}