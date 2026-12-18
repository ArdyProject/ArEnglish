package com.ardy.arenglish

import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.QuizQuestion
import com.ardy.arenglish.domain.model.Word
import com.ardy.arenglish.domain.quiz.QuizEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizEngineTest {

    private val engine = QuizEngine()

    @Test
    fun `builds multiple choice, fill in blank, and matching questions`() {
        val words = (1..8).map { i ->
            Word(
                id = "w$i",
                english = "word$i",
                indonesian = "kata$i",
                ipa = "/w$i/",
                pos = PartOfSpeech.NOUN,
                definitionEn = "Meaning $i",
                exampleEn = "This is word$i in context.",
                exampleId = "Ini kata$i dalam konteks.",
                synonyms = emptyList(),
                antonyms = emptyList()
            )
        }

        val questions = engine.buildSessionQuestions(words, words)
        assertTrue(questions.any { it is QuizQuestion.MultipleChoice })
        assertTrue(questions.any { it is QuizQuestion.FillInTheBlank })
        assertTrue(questions.any { it is QuizQuestion.MatchingPairs })
    }
}
