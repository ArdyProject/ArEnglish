package com.ardy.arenglish.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ardy.arenglish.domain.model.Word
import com.ardy.arenglish.ui.components.VoiceWaveformComparator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

@Composable
fun DictionaryScreen(
    query: String,
    results: List<Word>,
    onQueryChange: (String) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedPracticeWord by remember { mutableStateOf<Word?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordedWave by remember { mutableStateOf(List(32) { 0.1f }) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionMessage = if (granted) null else "Microphone permission is needed to compare voice waveforms."
    }

    @SuppressLint("MissingPermission")
    fun captureVoiceSample() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        isRecording = true
        permissionMessage = null
        scope.launch {
            val amplitudes = withContext(Dispatchers.IO) {
                val sampleRate = 16000
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)

                val recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf
                )

                val collected = mutableListOf<Float>()
                try {
                    val buffer = ShortArray(minBuf / 2)
                    recorder.startRecording()
                    repeat(32) {
                        val read = recorder.read(buffer, 0, buffer.size)
                        if (read > 0) {
                            var peak = 0
                            for (i in 0 until read) {
                                val v = abs(buffer[i].toInt())
                                if (v > peak) peak = v
                            }
                            collected += (peak / 20000f).coerceIn(0.08f, 1.0f)
                        } else {
                            collected += 0.1f
                        }
                    }
                } finally {
                    runCatching { recorder.stop() }
                    recorder.release()
                }
                collected
            }
            recordedWave = amplitudes
            isRecording = false
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Bilingual Dictionary (EN <-> ID)", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Instant offline search · Native Text-to-Speech · Voice Waveform Lab",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search English or Indonesian word...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        selectedPracticeWord?.let { word ->
            item {
                val nativeContour = remember(word.id) {
                    List(32) { idx ->
                        val norm = idx / 31f
                        (0.3f + 0.55f * kotlin.math.sin(norm * Math.PI * 2.5).toFloat().let(::abs))
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Pronunciation Lab: ${word.english} ${word.ipa}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        VoiceWaveformComparator(
                            userAmplitudes = recordedWave,
                            nativeReference = nativeContour
                        )
                        permissionMessage?.let {
                            Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { onSpeak(word.english) }) {
                                Text("Play Native TTS")
                            }
                            Button(
                                onClick = { if (!isRecording) captureVoiceSample() },
                                enabled = !isRecording
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = null
                                )
                                Text(if (isRecording) " Listening..." else " Record Voice")
                            }
                        }
                    }
                }
            }
        }

        items(results, key = { it.id }) { word ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${word.english}  ${word.ipa}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${word.indonesian} · ${word.pos.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            IconButton(onClick = { onSpeak(word.english) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak")
                            }
                            IconButton(onClick = { selectedPracticeWord = word }) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice comparison")
                            }
                        }
                    }
                    Text(word.definitionEn, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "\"${word.exampleEn}\" — ${word.exampleId}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
