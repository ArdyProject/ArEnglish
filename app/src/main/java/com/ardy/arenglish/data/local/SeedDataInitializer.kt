package com.ardy.arenglish.data.local

import android.content.Context
import com.ardy.arenglish.data.local.dao.ContentPackDao
import com.ardy.arenglish.data.local.dao.GrammarDao
import com.ardy.arenglish.data.local.dao.IdiomDao
import com.ardy.arenglish.data.local.dao.StoryDao
import com.ardy.arenglish.data.local.dao.WordDao
import com.ardy.arenglish.data.local.entity.ContentPackEntity
import com.ardy.arenglish.data.local.entity.GrammarLessonEntity
import com.ardy.arenglish.data.local.entity.IdiomEntity
import com.ardy.arenglish.data.local.entity.StoryEntity
import com.ardy.arenglish.data.local.entity.WordEntity
import com.ardy.arenglish.data.remote.SeedBundleDto
import com.ardy.arenglish.domain.model.DownloadStatus
import com.ardy.arenglish.domain.model.PackType
import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.StoryLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeedDataInitializer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val wordDao: WordDao,
    private val storyDao: StoryDao,
    private val grammarDao: GrammarDao,
    private val idiomDao: IdiomDao,
    private val contentPackDao: ContentPackDao,
    private val json: Json
) {
    private val mutex = Mutex()

    suspend fun ensureInitialized() = mutex.withLock {
        withContext(Dispatchers.IO) {
            if (wordDao.count() == 0) {
                val rawJson = context.assets.open("seed_day1.json")
                    .bufferedReader()
                    .use { it.readText() }
                val bundle = json.decodeFromString<SeedBundleDto>(rawJson)

                wordDao.insertAll(
                    bundle.words.map { dto ->
                        WordEntity(
                            id = dto.id,
                            english = dto.english,
                            indonesian = dto.indonesian,
                            ipa = dto.ipa,
                            pos = PartOfSpeech.valueOf(dto.pos),
                            definitionEn = dto.definitionEn,
                            exampleEn = dto.exampleEn,
                            exampleId = dto.exampleId,
                            synonyms = dto.synonyms,
                            antonyms = dto.antonyms,
                            packId = bundle.packId
                        )
                    }
                )

                storyDao.insertAll(
                    bundle.stories.map { dto ->
                        StoryEntity(
                            id = dto.id,
                            title = dto.title,
                            level = StoryLevel.valueOf(dto.level),
                            wordCount = dto.wordCount,
                            estimatedMinutes = dto.estimatedMinutes,
                            content = dto.content,
                            indonesianSummary = dto.indonesianSummary,
                            packId = dto.packId
                        )
                    }
                )

                grammarDao.insertAll(
                    bundle.grammarLessons.map { dto ->
                        GrammarLessonEntity(
                            id = dto.id,
                            title = dto.title,
                            level = StoryLevel.valueOf(dto.level),
                            summary = dto.summary,
                            explanation = dto.explanation,
                            examples = dto.examples,
                            exercisePrompt = dto.exercisePrompt,
                            exerciseOptions = dto.exerciseOptions,
                            correctOptionIndex = dto.correctOptionIndex
                        )
                    }
                )

                idiomDao.insertAll(
                    bundle.idioms.map { dto ->
                        IdiomEntity(
                            id = dto.id,
                            phrase = dto.phrase,
                            meaningId = dto.meaningId,
                            meaningEn = dto.meaningEn,
                            exampleEn = dto.exampleEn,
                            packId = bundle.packId
                        )
                    }
                )
            }

            if (contentPackDao.count() == 0) {
                contentPackDao.insertAll(defaultCatalogPacks())
            }
        }
    }

    private fun defaultCatalogPacks(): List<ContentPackEntity> = listOf(
        ContentPackEntity(
            id = "core_day1",
            title = "Core Day 1 Starter Bundle",
            description = "Built-in 40 starter words (10 Nouns, 10 Verbs, 10 Adjectives, 10 Adverbs), 2 stories, and basic grammar.",
            type = PackType.VOCABULARY,
            version = 1,
            sizeBytes = 42_000L,
            downloadUrl = "local://assets/seed_day1.json",
            status = DownloadStatus.INSTALLED,
            progressPercent = 100,
            localPath = "assets://seed_day1.json",
            itemCount = 40
        ),
        ContentPackEntity(
            id = "vocab_week_1_4",
            title = "Month 1 Vocabulary Pack (1,000 Words)",
            description = "Essential everyday Nouns, Verbs, Adjectives, and Adverbs with IPA & Indonesian examples.",
            type = PackType.VOCABULARY,
            version = 1,
            sizeBytes = 1_450_000L,
            downloadUrl = "https://raw.githubusercontent.com/ardysihombing/arenglish-content/main/packs/vocab_month1.json",
            status = DownloadStatus.NOT_DOWNLOADED,
            itemCount = 1000
        ),
        ContentPackEntity(
            id = "vocab_2027_fluent",
            title = "2027 Fluency Core Pack (3,000 Words)",
            description = "Intermediate and advanced academic, workplace, and conversational vocabulary.",
            type = PackType.VOCABULARY,
            version = 1,
            sizeBytes = 3_900_000L,
            downloadUrl = "https://raw.githubusercontent.com/ardysihombing/arenglish-content/main/packs/vocab_2027_core.json",
            status = DownloadStatus.NOT_DOWNLOADED,
            itemCount = 3000
        ),
        ContentPackEntity(
            id = "stories_beginner_pack",
            title = "Graded Story Pack: Beginner to Intermediate",
            description = "25 short graded stories with Indonesian summaries for offline reading.",
            type = PackType.STORY_TEXT,
            version = 1,
            sizeBytes = 680_000L,
            downloadUrl = "https://raw.githubusercontent.com/ardysihombing/arenglish-content/main/packs/stories_text_v1.json",
            status = DownloadStatus.NOT_DOWNLOADED,
            itemCount = 25
        ),
        ContentPackEntity(
            id = "audio_stories_vol1",
            title = "Audio Stories Narration Pack (OGG)",
            description = "Optional high-clarity native audio narrations for Beginner & Intermediate stories.",
            type = PackType.AUDIO_STORIES,
            version = 1,
            sizeBytes = 44_500_000L,
            downloadUrl = "https://raw.githubusercontent.com/ardysihombing/arenglish-content/main/packs/audio_story_day1.ogg",
            status = DownloadStatus.NOT_DOWNLOADED,
            itemCount = 25
        ),
        ContentPackEntity(
            id = "idioms_colloquial_pack",
            title = "Colloquial Idioms & Phrasal Verbs Pack",
            description = "300 everyday idioms and phrasal verbs with Indonesian equivalents.",
            type = PackType.GRAMMAR_IDIOMS,
            version = 1,
            sizeBytes = 520_000L,
            downloadUrl = "https://raw.githubusercontent.com/ardysihombing/arenglish-content/main/packs/idioms_v1.json",
            status = DownloadStatus.NOT_DOWNLOADED,
            itemCount = 300
        )
    )
}
