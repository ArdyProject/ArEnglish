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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.ardy.arenglish.domain.model.Story
import java.io.File

@Composable
fun StoriesScreen(
    stories: List<Story>,
    onMarkRead: (String) -> Unit,
    onSpeakStory: (String) -> Unit,
    onStopSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeStory by remember { mutableStateOf<Story?>(null) }
    var isPlayingAudio by remember { mutableStateOf(false) }

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    val reading = activeStory
    if (reading != null) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedButton(onClick = {
                    exoPlayer.stop()
                    onStopSpeak()
                    isPlayingAudio = false
                    activeStory = null
                }) {
                    Text("Back to Library")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(reading.title, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${reading.level.label} · ${reading.wordCount} words · ${reading.estimatedMinutes} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val audioFile = reading.localAudioPath?.let(::File)
                    if (audioFile != null && audioFile.exists()) {
                        Button(onClick = {
                            if (isPlayingAudio) {
                                exoPlayer.pause()
                                isPlayingAudio = false
                            } else {
                                exoPlayer.setMediaItem(MediaItem.fromUri(audioFile.toURI().toString()))
                                exoPlayer.prepare()
                                exoPlayer.play()
                                isPlayingAudio = true
                            }
                        }) {
                            Text(if (isPlayingAudio) "Pause Audio Pack" else "Play Offline Audio")
                        }
                    } else {
                        Button(onClick = {
                            if (isPlayingAudio) {
                                onStopSpeak()
                                isPlayingAudio = false
                            } else {
                                onSpeakStory(reading.content)
                                isPlayingAudio = true
                            }
                        }) {
                            Text(if (isPlayingAudio) "Stop Narration" else "Read Aloud (TTS)")
                        }
                    }

                    OutlinedButton(onClick = { onMarkRead(reading.id) }) {
                        Text(if (reading.isRead) "Finished" else "Mark as Read")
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
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(reading.content, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Ringkasan (ID): ${reading.indonesianSummary}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Story Reader", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Text-only by default to stay lightweight · Optional Audio Packs supported",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        items(stories, key = { it.id }) { story ->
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
                    Text(story.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${story.level.label} · ${story.wordCount} words · ${story.estimatedMinutes} min" +
                            if (story.localAudioPath != null) " · Audio Ready" else " · Text Mode",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(story.indonesianSummary, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { activeStory = story }) {
                        Text("Read Story")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
