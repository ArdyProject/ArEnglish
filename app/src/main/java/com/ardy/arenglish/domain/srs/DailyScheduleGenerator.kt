package com.ardy.arenglish.domain.srs

import com.ardy.arenglish.domain.model.DailyGoalBreakdown
import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.Word
import javax.inject.Inject

/**
 * Generates the daily 30-40 word study plan:
 * - 10 Nouns
 * - 10 Verbs
 * - 10 Adjectives
 * - 10 Adverbs (optional/advanced based on user setting)
 * Plus due SM-2 spaced repetition reviews from previous days.
 */
class DailyScheduleGenerator @Inject constructor() {

    fun generateDailyPlan(
        wordPool: List<Word>,
        todayEpochDay: Long,
        includeAdverbs: Boolean
    ): DailyGoalBreakdown {
        val dueReviews = wordPool
            .filter { it.repetitions > 0 && it.nextReviewEpochDay <= todayEpochDay }
            .sortedBy { it.nextReviewEpochDay }

        val unseenOrActive = wordPool.filter { it.repetitions == 0 }

        fun pickByPos(pos: PartOfSpeech, limit: Int): List<Word> {
            val fresh = unseenOrActive.filter { it.pos == pos }.take(limit)
            if (fresh.size >= limit) return fresh
            val fallback = wordPool
                .filter { it.pos == pos && it !in fresh }
                .sortedBy { it.nextReviewEpochDay }
                .take(limit - fresh.size)
            return fresh + fallback
        }

        return DailyGoalBreakdown(
            nouns = pickByPos(PartOfSpeech.NOUN, 10),
            verbs = pickByPos(PartOfSpeech.VERB, 10),
            adjectives = pickByPos(PartOfSpeech.ADJECTIVE, 10),
            adverbs = if (includeAdverbs) pickByPos(PartOfSpeech.ADVERB, 10) else emptyList(),
            dueReviews = dueReviews
        )
    }
}
