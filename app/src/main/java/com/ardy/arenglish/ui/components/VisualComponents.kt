package com.ardy.arenglish.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ardy.arenglish.domain.model.StudyLog
import java.time.LocalDate

@Composable
fun DailyGoalProgressBar(
    completedCount: Int,
    targetCount: Int,
    modifier: Modifier = Modifier
) {
    val safeTarget = targetCount.coerceAtLeast(1)
    val fraction = (completedCount.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Daily Goal Progress",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "$completedCount / $targetCount words",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    }
}

/**
 * Yearly extendable Calendar Heatmap showing study consistency across the past 16 weeks.
 */
@Composable
fun YearlyHeatmapCalendar(
    logs: List<StudyLog>,
    modifier: Modifier = Modifier
) {
    val logMap = logs.associateBy { it.epochDay }
    val today = LocalDate.now().toEpochDay()
    val totalDays = 112 // 16 weeks x 7 days
    val primary = MaterialTheme.colorScheme.primary
    val emptyCell = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Study Activity Calendar (${LocalDate.now().year})",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (week in 15 downTo 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (dayOffset in 6 downTo 0) {
                        val epochDay = today - (week * 7 + dayOffset)
                        val count = logMap[epochDay]?.wordsReviewed ?: 0
                        val color = when {
                            count == 0 -> emptyCell
                            count < 10 -> primary.copy(alpha = 0.30f)
                            count < 25 -> primary.copy(alpha = 0.65f)
                            else -> primary
                        }
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Visualizes recorded user speech amplitudes alongside a native pronunciation reference contour.
 */
@Composable
fun VoiceWaveformComparator(
    userAmplitudes: List<Float>,
    nativeReference: List<Float>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Native Reference Envelope", style = MaterialTheme.typography.labelMedium, color = secondary)
            Text("Your Voice Waveform", style = MaterialTheme.typography.labelMedium, color = primary)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val barCount = 32
            val slotWidth = size.width / barCount
            val barWidth = slotWidth * 0.58f

            for (i in 0 until barCount) {
                val nativeAmp = nativeReference.getOrElse(i) { 0.25f }.coerceIn(0.08f, 1f)
                val userAmp = userAmplitudes.getOrElse(i) { 0.08f }.coerceIn(0.05f, 1f)

                val nativeHeight = size.height * 0.44f * nativeAmp
                drawRoundRect(
                    color = secondary.copy(alpha = 0.45f),
                    topLeft = Offset(i * slotWidth, (size.height * 0.46f) - nativeHeight),
                    size = Size(barWidth, nativeHeight),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                val userHeight = size.height * 0.44f * userAmp
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(i * slotWidth, size.height * 0.52f),
                    size = Size(barWidth, userHeight),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}
