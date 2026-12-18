package com.ardy.arenglish.domain.srs

import com.ardy.arenglish.domain.model.ReviewRating
import com.ardy.arenglish.domain.model.Word
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure Kotlin implementation of the SM-2 Spaced Repetition algorithm.
 * Schedules future review intervals offline based on Easy / Medium / Hard performance.
 */
class Sm2Scheduler @Inject constructor() {

    fun calculateNextReview(
        word: Word,
        rating: ReviewRating,
        todayEpochDay: Long
    ): Word {
        val quality = rating.qualityScore
        val newEaseFactor = max(
            1.3f,
            word.easeFactor + (0.1f - (5 - quality) * (0.08f + (5 - quality) * 0.02f))
        )

        val newRepetitions: Int
        val newIntervalDays: Int

        if (quality < 3) {
            newRepetitions = 0
            newIntervalDays = 1
        } else {
            newRepetitions = word.repetitions + 1
            newIntervalDays = when (newRepetitions) {
                1 -> 1
                2 -> 6
                else -> (word.intervalDays * newEaseFactor).roundToInt().coerceAtLeast(1)
            }
        }

        val isMastered = newRepetitions >= 3 && newIntervalDays >= 14

        return word.copy(
            repetitions = newRepetitions,
            intervalDays = newIntervalDays,
            easeFactor = newEaseFactor,
            nextReviewEpochDay = todayEpochDay + newIntervalDays,
            mastered = isMastered
        )
    }
}
