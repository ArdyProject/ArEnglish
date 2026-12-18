package com.ardy.arenglish.domain.repository

import com.ardy.arenglish.domain.model.ContentPack
import com.ardy.arenglish.domain.model.DailyGoalBreakdown
import com.ardy.arenglish.domain.model.GrammarLesson
import com.ardy.arenglish.domain.model.Idiom
import com.ardy.arenglish.domain.model.ReviewRating
import com.ardy.arenglish.domain.model.Story
import com.ardy.arenglish.domain.model.UserSettings
import com.ardy.arenglish.domain.model.UserStats
import com.ardy.arenglish.domain.model.Word
import kotlinx.coroutines.flow.Flow

interface LearningRepository {
    suspend fun ensureSeeded()
    fun observeAllWords(): Flow<List<Word>>
    fun observeDailyGoal(includeAdverbs: Boolean): Flow<DailyGoalBreakdown>
    suspend fun recordWordReview(wordId: String, rating: ReviewRating)
    suspend fun recordQuizOutcome(correct: Int, total: Int, studySeconds: Long)
    fun observeStories(): Flow<List<Story>>
    suspend fun markStoryRead(storyId: String)
    fun observeGrammarLessons(): Flow<List<GrammarLesson>>
    suspend fun markGrammarCompleted(lessonId: String)
    fun observeIdioms(): Flow<List<Idiom>>
    fun observeUserStats(): Flow<UserStats>
}

interface DictionaryRepository {
    fun searchWords(query: String): Flow<List<Word>>
}

interface ContentManagerRepository {
    fun observeContentPacks(): Flow<List<ContentPack>>
    suspend fun refreshManifestFromRemote(): Result<Unit>
    fun enqueuePackDownload(packId: String)
    suspend fun deletePack(packId: String)
    suspend fun getTotalUsedStorageBytes(): Long
}

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
}
