package com.ardy.arenglish.domain.quiz

import com.ardy.arenglish.domain.model.QuizQuestion
import com.ardy.arenglish.domain.model.Word
import javax.inject.Inject

/**
 * Generates untimed interactive quizzes:
 * Multiple Choice, Fill-in-the-Blank, and Matching Pairs.
 */
class QuizEngine @Inject constructor() {

    fun buildSessionQuestions(
        sessionWords: List<Word>,
        distractorPool: List<Word>
    ): List<QuizQuestion> {
        if (sessionWords.isEmpty()) return emptyList()
        val questions = mutableListOf<QuizQuestion>()

        // 1. Multiple Choice questions (up to 6)
        sessionWords.take(6).forEachIndexed { index, word ->
            val distractors = distractorPool
                .filter { it.id != word.id && it.indonesian != word.indonesian }
                .shuffled()
                .take(3)
                .map { it.indonesian }
            val allOptions = (distractors + word.indonesian).shuffled()
            val correctIndex = allOptions.indexOf(word.indonesian)
            questions += QuizQuestion.MultipleChoice(
                questionId = "mc_${word.id}_$index",
                word = word,
                prompt = "What is the Indonesian meaning of \"${word.english}\" ${word.ipa}?",
                options = allOptions,
                correctIndex = correctIndex
            )
        }

        // 2. Fill-in-the-Blank questions (up to 4)
        sessionWords.drop(2).take(4).forEachIndexed { index, word ->
            val regex = Regex("\\b${Regex.escape(word.english)}\\b", RegexOption.IGNORE_CASE)
            val blankSentence = if (regex.containsMatchIn(word.exampleEn)) {
                regex.replace(word.exampleEn, "_____")
            } else {
                "Complete with the English word for '${word.indonesian}': _____"
            }
            questions += QuizQuestion.FillInTheBlank(
                questionId = "fitb_${word.id}_$index",
                word = word,
                sentenceWithBlank = blankSentence,
                hintIndonesian = "${word.indonesian} (${word.pos.label})",
                correctAnswer = word.english
            )
        }

        // 3. Matching Pairs game (4 pairs per round)
        if (sessionWords.size >= 4) {
            val matchSlice = sessionWords.shuffled().take(4)
            questions += QuizQuestion.MatchingPairs(
                questionId = "match_round_1",
                pairs = matchSlice.map { it.english to it.indonesian }
            )
        }

        return questions
    }
}
