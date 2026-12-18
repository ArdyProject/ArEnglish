package com.ardy.arenglish.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ardy.arenglish.domain.model.QuizQuestion

/**
 * Untimed interactive quiz component supporting Multiple Choice, Fill-in-the-Blank, and Matching.
 */
@Composable
fun QuizComponent(
    questions: List<QuizQuestion>,
    score: Int,
    answeredCount: Int,
    onAnswerSubmitted: (Boolean) -> Unit,
    onRestartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (questions.isEmpty()) {
        Text("No quiz questions available yet.", style = MaterialTheme.typography.bodyLarge)
        return
    }

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    val current = questions.getOrNull(currentIndex)

    if (current == null) {
        Card(
            modifier = modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Quiz Complete", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Score: $score / $answeredCount (${if (answeredCount == 0) 0 else (score * 100) / answeredCount}%)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Untimed practice builds calm, durable recall.")
                Button(onClick = {
                    currentIndex = 0
                    onRestartQuiz()
                }) {
                    Text("Start New Untimed Quiz")
                }
            }
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Question ${currentIndex + 1} of ${questions.size} · No Time Limit",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        when (current) {
            is QuizQuestion.MultipleChoice -> {
                var selectedIdx by remember(current.questionId) { mutableIntStateOf(-1) }
                var checked by remember(current.questionId) { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(current.prompt, style = MaterialTheme.typography.titleMedium)

                        current.options.forEachIndexed { idx, option ->
                            val isSelected = selectedIdx == idx
                            OutlinedButton(
                                onClick = {
                                    if (!checked) {
                                        selectedIdx = idx
                                        checked = true
                                        onAnswerSubmitted(idx == current.correctIndex)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(option)
                            }
                        }

                        if (checked) {
                            val correct = selectedIdx == current.correctIndex
                            Text(
                                text = if (correct) "Correct! '${current.word.english}' = '${current.word.indonesian}'."
                                else "Correct answer: ${current.options[current.correctIndex]}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(onClick = { currentIndex++ }) {
                                Text("Next Question")
                            }
                        }
                    }
                }
            }

            is QuizQuestion.FillInTheBlank -> {
                var typed by remember(current.questionId) { mutableStateOf("") }
                var checked by remember(current.questionId) { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Fill in the Blank", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(current.sentenceWithBlank, style = MaterialTheme.typography.titleMedium)
                        Text("Hint: ${current.hintIndonesian}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)

                        OutlinedTextField(
                            value = typed,
                            onValueChange = { if (!checked) typed = it },
                            label = { Text("Type the missing English word") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!checked) {
                            Button(
                                onClick = {
                                    checked = true
                                    onAnswerSubmitted(typed.trim().equals(current.correctAnswer, ignoreCase = true))
                                },
                                enabled = typed.isNotBlank()
                            ) {
                                Text("Check Answer")
                            }
                        } else {
                            val ok = typed.trim().equals(current.correctAnswer, ignoreCase = true)
                            Text(
                                text = if (ok) "Exact match!" else "Expected: ${current.correctAnswer}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(onClick = { currentIndex++ }) {
                                Text("Next Question")
                            }
                        }
                    }
                }
            }

            is QuizQuestion.MatchingPairs -> {
                val shuffledIndonesian = remember(current.questionId) { current.pairs.map { it.second }.shuffled() }
                var selectedEnglish by remember(current.questionId) { mutableStateOf<String?>(null) }
                val matched = remember(current.questionId) { mutableStateMapOf<String, String>() }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Match English & Indonesian Pairs", style = MaterialTheme.typography.titleMedium)
                        Text("Tap an English word, then tap its Indonesian match.", style = MaterialTheme.typography.bodyMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                current.pairs.forEach { (en, _) ->
                                    val isDone = en in matched
                                    OutlinedButton(
                                        onClick = { if (!isDone) selectedEnglish = en },
                                        enabled = !isDone,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (selectedEnglish == en) "> $en" else en)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                shuffledIndonesian.forEach { idWord ->
                                    val isUsed = idWord in matched.values
                                    OutlinedButton(
                                        onClick = {
                                            val activeEn = selectedEnglish ?: return@OutlinedButton
                                            val correctId = current.pairs.firstOrNull { it.first == activeEn }?.second
                                            if (correctId == idWord) {
                                                matched[activeEn] = idWord
                                                selectedEnglish = null
                                                if (matched.size == current.pairs.size) {
                                                    onAnswerSubmitted(true)
                                                }
                                            }
                                        },
                                        enabled = !isUsed,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(idWord)
                                    }
                                }
                            }
                        }

                        if (matched.size == current.pairs.size) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(onClick = { currentIndex++ }) {
                                Text("Finish Quiz")
                            }
                        }
                    }
                }
            }
        }
    }
}
