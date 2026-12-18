package com.ardy.arenglish.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ardy.arenglish.domain.model.AppThemeMode
import com.ardy.arenglish.domain.model.UserSettings

private val ACCENT_SWATCHES = listOf(
    0xFF0F766EL, // Deep Teal
    0xFF2563EBL, // Cobalt Blue
    0xFFB45309L, // Warm Amber
    0xFF15803DL, // Forest Green
    0xFFBE123CL  // Crimson Rose
)

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectAccent: (Long) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onIncludeAdverbsChange: (Boolean) -> Unit,
    onOpenContentManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Settings & Accessibility", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Privacy-First & Offline-First · Zero accounts, zero ads, zero telemetry",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Offline Content Packs & Storage", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Download extra vocabulary bundles, graded stories, or optional audio packs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Button(onClick = onOpenContentManager) {
                        Text("Open Download & Storage Manager")
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Appearance Theme", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.take(3).forEach { mode ->
                            OutlinedButton(
                                onClick = { onSelectTheme(mode) },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(
                                    if (settings.themeMode == mode) 2.dp else 1.dp,
                                    if (settings.themeMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(mode.displayName, maxLines = 1)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.drop(3).forEach { mode ->
                            OutlinedButton(
                                onClick = { onSelectTheme(mode) },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(
                                    if (settings.themeMode == mode) 2.dp else 1.dp,
                                    if (settings.themeMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(mode.displayName, maxLines = 1)
                            }
                        }
                    }

                    Text("Custom Accent Color", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ACCENT_SWATCHES.forEach { argb ->
                            val selected = settings.customAccentArgb == argb
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb.toInt()))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectAccent(argb) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Learning & Accessibility", style = MaterialTheme.typography.titleMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Include 10 Adverbs Daily (40 words/day)", style = MaterialTheme.typography.bodyLarge)
                            Text("Turn off for 30 words/day (Nouns, Verbs, Adjectives).", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                        Switch(
                            checked = settings.includeAdverbsInDailyGoal,
                            onCheckedChange = onIncludeAdverbsChange
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("High Contrast Mode", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.highContrast,
                            onCheckedChange = onHighContrastChange
                        )
                    }

                    Text("Font Scale: ${String.format("%.2fx", settings.fontScale)}", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = settings.fontScale,
                        onValueChange = onFontScaleChange,
                        valueRange = 0.85f..1.35f
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("About ArEnglish", style = MaterialTheme.typography.titleLarge)
                    Text("Developer: ARDY LASRO GANDA SIHOMBING", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Version: 1.0.0 · License: MIT", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Thank you for choosing ArEnglish! Built with care so anyone can master English offline from zero to fluency by 2027 without ads, logins, or distractions.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
