package com.ardy.arenglish

import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.ReviewRating
import com.ardy.arenglish.domain.model.Word
import com.ardy.arenglish.domain.srs.Sm2Scheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Sm2SchedulerTest {

    private val scheduler = Sm2Scheduler()

    private fun sampleWord(reps: Int = 0, interval: Int = 0, ease: Float = 2.5f) = Word(
        id = "w1",
        english = "morning",
        indonesian = "pagi",
        ipa = "/ˈmɔːrnɪŋ/",
        pos = PartOfSpeech.NOUN,
        definitionEn = "Early part of day.",
        exampleEn = "Good morning.",
        exampleId = "Selamat pagi.",
        synonyms = emptyList(),
        antonyms = emptyList(),
        repetitions = reps,
        intervalDays = interval,
        easeFactor = ease
    )

    @Test
    fun `first easy review schedules 1 day interval`() {
        val updated = scheduler.calculateNextReview(sampleWord(), ReviewRating.EASY, todayEpochDay = 100L)
        assertEquals(1, updated.repetitions)
        assertEquals(1, updated.intervalDays)
        assertEquals(101L, updated.nextReviewEpochDay)
        assertFalse(updated.mastered)
    }

    @Test
    fun `second medium review schedules 6 day interval`() {
        val updated = scheduler.calculateNextReview(
            sampleWord(reps = 1, interval = 1),
            ReviewRating.MEDIUM,
            todayEpochDay = 101L
        )
        assertEquals(2, updated.repetitions)
        assertEquals(6, updated.intervalDays)
        assertEquals(107L, updated.nextReviewEpochDay)
    }

    @Test
    fun `third easy review marks word mastered when interval reaches 14+ days`() {
        val updated = scheduler.calculateNextReview(
            sampleWord(reps = 2, interval = 6, ease = 2.5f),
            ReviewRating.EASY,
            todayEpochDay = 107L
        )
        assertEquals(3, updated.repetitions)
        assertTrue(updated.intervalDays >= 14)
        assertTrue(updated.mastered)
    }

    @Test
    fun `hard review resets repetitions to 0 and schedules 1 day`() {
        val updated = scheduler.calculateNextReview(
            sampleWord(reps = 4, interval = 18, ease = 2.5f),
            ReviewRating.HARD,
            todayEpochDay = 200L
        )
        assertEquals(0, updated.repetitions)
        assertEquals(1, updated.intervalDays)
        assertTrue(updated.easeFactor >= 1.3f)
        assertFalse(updated.mastered)
    }
}
