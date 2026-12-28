package io.github.prateekthakur272.paperlite.presentation.screen.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.paperlite.R

private data class OpenSourceLibrary(
    val name: String,
    val author: String,
    val version: String,
    val license: String,
    val url: String,
    val notice: String
)

private val openSourceLibraries = listOf(
    OpenSourceLibrary(
        name = "Kotlin Standard Library",
        author = "JetBrains s.r.o.",
        version = "2.2.21",
        license = "Apache 2.0",
        url = "https://kotlinlang.org",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "Jetpack Compose & Material 3",
        author = "Google / AndroidX",
        version = "BOM 2025.11.01",
        license = "Apache 2.0",
        url = "https://developer.android.com/compose",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "AndroidX Room",
        author = "Google / AndroidX",
        version = "2.8.4",
        license = "Apache 2.0",
        url = "https://developer.android.com/training/data-storage/room",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "Dagger Hilt",
        author = "Google",
        version = "2.61",
        license = "Apache 2.0",
        url = "https://dagger.dev/hilt",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "AndroidX Navigation Compose",
        author = "Google / AndroidX",
        version = "2.9.6",
        license = "Apache 2.0",
        url = "https://developer.android.com/guide/navigation",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "AndroidX Lifecycle & Core KTX",
        author = "Google / AndroidX",
        version = "2.10.0 / 1.17.0",
        license = "Apache 2.0",
        url = "https://developer.android.com/jetpack",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "Coil Compose",
        author = "Coil Contributors",
        version = "2.7.0",
        license = "Apache 2.0",
        url = "https://github.com/coil-kt/coil",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "Lottie Compose",
        author = "Airbnb",
        version = "6.7.1",
        license = "Apache 2.0",
        url = "https://github.com/airbnb/lottie-android",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "Timber",
        author = "Jake Wharton",
        version = "5.0.1",
        license = "Apache 2.0",
        url = "https://github.com/JakeWharton/timber",
        notice = "Licensed under the Apache License, Version 2.0."
    ),
    OpenSourceLibrary(
        name = "Inter Typeface",
        author = "Rasmus Andersson",
        version = "Google Fonts",
        license = "SIL OFL 1.1",
        url = "https://fonts.google.com/specimen/Inter",
        notice = "Licensed under the SIL Open Font License, Version 1.1."
    ),
    OpenSourceLibrary(
        name = "JUnit 4",
        author = "JUnit Team",
        version = "4.13.2",
        license = "EPL 1.0",
        url = "https://junit.org/junit4",
        notice = "Test dependency licensed under the Eclipse Public License 1.0."
    ),
    OpenSourceLibrary(
        name = "Espresso Core",
        author = "Google / AndroidX",
        version = "3.7.0",
        license = "Apache 2.0",
        url = "https://developer.android.com/training/testing/espresso",
        notice = "Test dependency licensed under the Apache License, Version 2.0."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Open Source Licenses", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.back),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { safePadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "intro") {
                Text(
                    text = "Paperlite is built with the following open-source libraries. Tap any entry for license details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(openSourceLibraries, key = { it.name }) { lib ->
                var expanded by remember { mutableStateOf(false) }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lib.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${lib.author} · ${lib.version}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = lib.license,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = lib.notice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(lib.url))
                                            )
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_link),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "  ${lib.url}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
