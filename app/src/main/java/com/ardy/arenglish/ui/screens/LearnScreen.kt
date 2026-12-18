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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ardy.arenglish.ui.components.DailyGoalProgressBar
import com.ardy.arenglish.ui.components.QuizComponent
import com.ardy.arenglish.ui.components.WordCard
import com.ardy.arenglish.ui.viewmodel.LearnSubMode
import com.ardy.arenglish.ui.viewmodel.LearnUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    uiState: LearnUiState,
    onSelectSubMode: (LearnSubMode) -> Unit,
    onSpeakWord: (String) -> Unit,
    onRateCard: (com.ardy.arenglish.domain.model.Word, com.ardy.arenglish.domain.model.ReviewRating, Int) -> Unit,
    onQuizAnswer: (Boolean) -> Unit,
    onRestartQuiz: () -> Unit,
    onCompleteGrammar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val goal = uiState.dailyGoal
    val sessionWords = goal?.allSessionWords.orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Daily Learning Hub",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Offline SM-2 Spaced Repetition · 2027 Fluency Track",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        if (goal != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DailyGoalProgressBar(
                            completedCount = uiState.reviewedTodayCount,
                            targetCount = goal.targetTotal
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Nouns: ${goal.nouns.size}", style = MaterialTheme.typography.labelMedium)
                            Text("Verbs: ${goal.verbs.size}", style = MaterialTheme.typography.labelMedium)
                            Text("Adj: ${goal.adjectives.size}", style = MaterialTheme.typography.labelMedium)
                            Text("Adv: ${goal.adverbs.size}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                LearnSubMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = uiState.subMode == mode,
                        onClick = { onSelectSubMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = LearnSubMode.entries.size
                        )
                    ) {
                        Text(
                            text = when (mode) {
                                LearnSubMode.FLASHCARDS -> "Cards"
                                LearnSubMode.QUIZ -> "Quiz"
                                LearnSubMode.GRAMMAR -> "Grammar"
                                LearnSubMode.IDIOMS -> "Idioms"
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (uiState.subMode) {
            LearnSubMode.FLASHCARDS -> {
                item {
                    val activeWord = sessionWords.getOrNull(uiState.currentCardIndex)
                    if (activeWord != null) {
                        Text(
                            text = "Card ${uiState.currentCardIndex + 1} of ${sessionWords.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        WordCard(
                            word = activeWord,
                            onSpeak = onSpeakWord,
                            onRate = { rating -> onRateCard(activeWord, rating, sessionWords.size) }
                        )
                    } else {
                        Text("Loading Day 1 vocabulary pool...")
                    }
                }
            }

            LearnSubMode.QUIZ -> {
                item {
                    QuizComponent(
                        questions = uiState.quizQuestions,
                        score = uiState.quizScore,
                        answeredCount = uiState.quizAnswered,
                        onAnswerSubmitted = onQuizAnswer,
                        onRestartQuiz = onRestartQuiz
                    )
                }
            }

            LearnSubMode.GRAMMAR -> {
                items(uiState.grammarLessons, key = { it.id }) { lesson ->
                    var selectedOption by remember(lesson.id) { mutableIntStateOf(-1) }
                    var checked by remember(lesson.id) { mutableStateOf(false) }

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
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                            Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium)
                            lesson.examples.forEach { ex ->
                                Text("• $ex", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(lesson.exercisePrompt, style = MaterialTheme.typography.titleMedium)
                            lesson.exerciseOptions.forEachIndexed { idx, opt ->
                                OutlinedButton(
                                    onClick = {
                                        selectedOption = idx
                                        checked = true
                                        if (idx == lesson.correctOptionIndex) {
                                            onCompleteGrammar(lesson.id)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(opt)
                                }
                            }
                            if (checked) {
                                val ok = selectedOption == lesson.correctOptionIndex
                                Text(
                                    text = if (ok) "Completed! Correct rule applied." else "Try again: check the pattern above.",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            LearnSubMode.IDIOMS -> {
                items(uiState.idioms, key = { it.id }) { idiom ->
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(idiom.phrase, style = MaterialTheme.typography.titleMedium)
                                Button(onClick = { onSpeakWord(idiom.phrase) }) {
                                    Text("Listen")
                                }
                            }
                            Text(idiom.meaningId, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                            Text(idiom.meaningEn, style = MaterialTheme.typography.bodyMedium)
                            Text("\"${idiom.exampleEn}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
