package io.github.prateekthakur272.paperlite.presentation.screen.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.data.preferences.ThemeMode
import io.github.prateekthakur272.paperlite.data.preferences.UserSettings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    statusMessage: String? = null,
    onClearStatusMessage: () -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDefaultFontSize: (Float) -> Unit,
    onSetDefaultGridView: (Boolean) -> Unit,
    onSetUrlPreviewsEnabled: (Boolean) -> Unit,
    onExportBackup: (Uri) -> Unit = {},
    onImportBackup: (Uri) -> Unit = {},
    onImportMarkdown: (List<Uri>) -> Unit = {},
    onOpenLicenses: () -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatusMessage()
        }
    }

    val exportBackupLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
            if (uri != null) onExportBackup(uri)
        }

    val importBackupLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportBackup(uri)
        }

    val importMarkdownLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty()) onImportMarkdown(uris)
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.surface
    ) { safePadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionHeader("Appearance")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                    }
                    SettingsDivider()
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Default notes layout",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.defaultGridView,
                                onClick = { onSetDefaultGridView(true) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_view_grid),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Grid") }
                            )
                            FilterChip(
                                selected = !settings.defaultGridView,
                                onClick = { onSetDefaultGridView(false) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_view_list),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("List") }
                            )
                        }
                    }
                }
            }

            item {
                SettingsSectionHeader("Backup & Transfer")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsRow(
                        iconRes = R.drawable.create,
                        title = "Export full backup",
                        subtitle = "Save all notes, images & reminders (.paperlite.zip)",
                        onClick = {
                            val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                            exportBackupLauncher.launch("paperlite-backup-$date.paperlite.zip")
                        }
                    )
                    SettingsDivider()
                    SettingsRow(
                        iconRes = R.drawable.add,
                        title = "Import Paperlite backup",
                        subtitle = "Restore from a .paperlite.zip archive",
                        onClick = {
                            importBackupLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                        }
                    )
                    SettingsDivider()
                    SettingsRow(
                        iconRes = R.drawable.text,
                        title = "Import Obsidian / Markdown",
                        subtitle = "Import one or more .md or .txt files",
                        onClick = {
                            importMarkdownLauncher.launch(arrayOf("text/markdown", "text/plain", "*/*"))
                        }
                    )
                }
            }

            item {
                SettingsSectionHeader("Editor")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Default font size",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val options = listOf(13f to "Small", 15f to "Medium", 18f to "Large")
                            options.forEach { (size, label) ->
                                FilterChip(
                                    selected = settings.defaultFontSizeSp == size,
                                    onClick = { onSetDefaultFontSize(size) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    SettingsDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetUrlPreviewsEnabled(!settings.urlPreviewsEnabled) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_link),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Automatic link previews",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Fetch title, description & image for URLs in notes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.urlPreviewsEnabled,
                            onCheckedChange = onSetUrlPreviewsEnabled
                        )
                    }
                    SettingsDivider()
                    SettingsRow(
                        iconRes = R.drawable.text,
                        title = "Markdown typing shortcuts",
                        subtitle = "Start a line with # , ## , - , 1. , [] , > , or ```"
                    )
                }
            }

            item {
                SettingsSectionHeader("Reminders & Permissions")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsRow(
                        iconRes = R.drawable.reminder,
                        title = "Reminder notifications",
                        subtitle = "Manage alert sound, priority & permission",
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            context.startActivity(intent)
                        }
                    )
                    SettingsDivider()
                    SettingsRow(
                        iconRes = R.drawable.ic_settings,
                        title = "App permissions",
                        subtitle = "Open Android app details settings",
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(intent)
                        }
                    )
                }
            }

            item {
                SettingsSectionHeader("About")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsRow(
                        iconRes = R.drawable.ic_star_outline,
                        title = "Paperlite",
                        subtitle = "Version 1.0 · Local-first rich notes & reminders"
                    )
                    SettingsDivider()
                    SettingsRow(
                        iconRes = R.drawable.ic_schedule,
                        title = "Open source licenses",
                        subtitle = "View third-party libraries & licenses",
                        onClick = onOpenLicenses
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
