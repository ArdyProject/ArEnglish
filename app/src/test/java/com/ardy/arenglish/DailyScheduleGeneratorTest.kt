package com.ardy.arenglish

import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.Word
import com.ardy.arenglish.domain.srs.DailyScheduleGenerator
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyScheduleGeneratorTest {

    private val generator = DailyScheduleGenerator()

    private fun buildPool(): List<Word> {
        val list = mutableListOf<Word>()
        PartOfSpeech.entries.forEach { pos ->
            repeat(12) { idx ->
                list += Word(
                    id = "${pos.name}_$idx",
                    english = "${pos.name.lowercase()}_$idx",
                    indonesian = "arti_$idx",
                    ipa = "/test/",
                    pos = pos,
                    definitionEn = "Def",
                    exampleEn = "Ex",
                    exampleId = "Contoh",
                    synonyms = emptyList(),
                    antonyms = emptyList()
                )
            }
        }
        return list
    }

    @Test
    fun `generates 40 words when adverbs are enabled`() {
        val plan = generator.generateDailyPlan(buildPool(), todayEpochDay = 10L, includeAdverbs = true)
        assertEquals(10, plan.nouns.size)
        assertEquals(10, plan.verbs.size)
        assertEquals(10, plan.adjectives.size)
        assertEquals(10, plan.adverbs.size)
        assertEquals(40, plan.targetTotal)
    }

    @Test
    fun `generates 30 words when adverbs are disabled`() {
        val plan = generator.generateDailyPlan(buildPool(), todayEpochDay = 10L, includeAdverbs = false)
        assertEquals(30, plan.targetTotal)
        assertEquals(0, plan.adverbs.size)
    }
}
