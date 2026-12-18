package com.ardy.arenglish.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ardy.arenglish.domain.model.DownloadStatus
import com.ardy.arenglish.ui.viewmodel.ContentManagerUiState

@Composable
fun ContentManagerScreen(
    uiState: ContentManagerUiState,
    onRefreshCatalog: () -> Unit,
    onDownloadPack: (String) -> Unit,
    onDeletePack: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = onBack) { Text("Back") }
                OutlinedButton(onClick = onRefreshCatalog, enabled = !uiState.isRefreshing) {
                    Text(if (uiState.isRefreshing) "Syncing..." else "Refresh Catalog")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Content & Storage Manager", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Local Storage Used: ${formatBytes(uiState.totalUsedBytes)} · Core APK stays under 25 MB",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            uiState.statusMessage?.let { msg ->
                Text(msg, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }

        items(uiState.packs, key = { it.id }) { pack ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(pack.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${pack.type.label} · ${formatBytes(pack.sizeBytes)} · ${pack.itemCount} items",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(pack.description, style = MaterialTheme.typography.bodyMedium)

                    when (pack.status) {
                        DownloadStatus.DOWNLOADING -> {
                            LinearProgressIndicator(
                                progress = { pack.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Downloading... ${pack.progressPercent}%", style = MaterialTheme.typography.labelMedium)
                        }
                        DownloadStatus.INSTALLED -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "Installed Offline",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (pack.id != "core_day1") {
                                    OutlinedButton(onClick = { onDeletePack(pack.id) }) {
                                        Text("Delete Pack")
                                    }
                                }
                            }
                        }
                        DownloadStatus.NOT_DOWNLOADED, DownloadStatus.FAILED -> {
                            Button(onClick = { onDownloadPack(pack.id) }) {
                                Text(if (pack.status == DownloadStatus.FAILED) "Retry Download" else "Download for Offline Use")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1_000_000L -> String.format("%.1f MB", bytes / 1_000_000.0)
        bytes >= 1_000L -> String.format("%.0f KB", bytes / 1_000.0)
        else -> "$bytes B"
    }
}
