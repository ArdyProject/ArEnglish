package com.ardy.arenglish.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.ardy.arenglish.data.local.SeedDataInitializer
import com.ardy.arenglish.data.local.dao.ContentPackDao
import com.ardy.arenglish.data.local.dao.GrammarDao
import com.ardy.arenglish.data.local.dao.IdiomDao
import com.ardy.arenglish.data.local.dao.StoryDao
import com.ardy.arenglish.data.local.dao.StudyLogDao
import com.ardy.arenglish.data.local.dao.WordDao
import com.ardy.arenglish.data.local.entity.ContentPackEntity
import com.ardy.arenglish.data.local.entity.StudyLogEntity
import com.ardy.arenglish.data.local.entity.WordEntity
import com.ardy.arenglish.data.remote.ContentManifestService
import com.ardy.arenglish.data.worker.PackDownloadWorker
import com.ardy.arenglish.domain.model.AchievementBadge
import com.ardy.arenglish.domain.model.AppThemeMode
import com.ardy.arenglish.domain.model.ContentPack
import com.ardy.arenglish.domain.model.DailyGoalBreakdown
import com.ardy.arenglish.domain.model.DownloadStatus
import com.ardy.arenglish.domain.model.GrammarLesson
import com.ardy.arenglish.domain.model.Idiom
import com.ardy.arenglish.domain.model.PackType
import com.ardy.arenglish.domain.model.ReviewRating
import com.ardy.arenglish.domain.model.Story
import com.ardy.arenglish.domain.model.UserSettings
import com.ardy.arenglish.domain.model.UserStats
import com.ardy.arenglish.domain.model.Word
import com.ardy.arenglish.domain.repository.ContentManagerRepository
import com.ardy.arenglish.domain.repository.DictionaryRepository
import com.ardy.arenglish.domain.repository.LearningRepository
import com.ardy.arenglish.domain.repository.SettingsRepository
import com.ardy.arenglish.domain.srs.DailyScheduleGenerator
import com.ardy.arenglish.domain.srs.Sm2Scheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "arenglish_settings")

@Singleton
class LearningRepositoryImpl @Inject constructor(
    private val seedDataInitializer: SeedDataInitializer,
    private val wordDao: WordDao,
    private val storyDao: StoryDao,
    private val grammarDao: GrammarDao,
    private val idiomDao: IdiomDao,
    private val studyLogDao: StudyLogDao,
    private val sm2Scheduler: Sm2Scheduler,
    private val dailyScheduleGenerator: DailyScheduleGenerator
) : LearningRepository {

    override suspend fun ensureSeeded() {
        seedDataInitializer.ensureInitialized()
    }

    override fun observeAllWords(): Flow<List<Word>> =
        wordDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeDailyGoal(includeAdverbs: Boolean): Flow<DailyGoalBreakdown> =
        observeAllWords().map { words ->
            val today = LocalDate.now().toEpochDay()
            dailyScheduleGenerator.generateDailyPlan(words, today, includeAdverbs)
        }

    override suspend fun recordWordReview(wordId: String, rating: ReviewRating) {
        val entity = wordDao.getById(wordId) ?: return
        val today = LocalDate.now().toEpochDay()
        val updated = sm2Scheduler.calculateNextReview(entity.toDomain(), rating, today)
        wordDao.update(WordEntity.fromDomain(updated))

        val existingLog = studyLogDao.getByDay(today) ?: StudyLogEntity(epochDay = today)
        studyLogDao.upsert(
            existingLog.copy(
                wordsReviewed = existingLog.wordsReviewed + 1,
                studySeconds = existingLog.studySeconds + 15L
            )
        )
    }

    override suspend fun recordQuizOutcome(correct: Int, total: Int, studySeconds: Long) {
        val today = LocalDate.now().toEpochDay()
        val existingLog = studyLogDao.getByDay(today) ?: StudyLogEntity(epochDay = today)
        studyLogDao.upsert(
            existingLog.copy(
                quizCorrect = existingLog.quizCorrect + correct,
                quizTotal = existingLog.quizTotal + total,
                studySeconds = existingLog.studySeconds + studySeconds
            )
        )
    }

    override fun observeStories(): Flow<List<Story>> =
        storyDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun markStoryRead(storyId: String) {
        storyDao.markAsRead(storyId)
    }

    override fun observeGrammarLessons(): Flow<List<GrammarLesson>> =
        grammarDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun markGrammarCompleted(lessonId: String) {
        grammarDao.markCompleted(lessonId)
    }

    override fun observeIdioms(): Flow<List<Idiom>> =
        idiomDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeUserStats(): Flow<UserStats> =
        combine(
            wordDao.observeAll(),
            studyLogDao.observeAll()
        ) { wordEntities, logEntities ->
            val words = wordEntities.map { it.toDomain() }
            val logs = logEntities.map { it.toDomain() }
            val masteredCount = words.count { it.mastered || it.repetitions >= 1 }
            val totalQuizCorrect = logs.sumOf { it.quizCorrect }
            val totalQuizAttempts = logs.sumOf { it.quizTotal }
            val accuracy = if (totalQuizAttempts == 0) 100 else (totalQuizCorrect * 100) / totalQuizAttempts
            val totalMinutes = logs.sumOf { it.studySeconds } / 60L

            val activeDays = logs.filter { it.wordsReviewed > 0 || it.quizTotal > 0 }.map { it.epochDay }.toSet()
            val (currentStreak, longestStreak) = computeStreaks(activeDays)

            val badges = listOf(
                AchievementBadge(
                    id = "first_step",
                    title = "First Step to 2027",
                    description = "Review your first 10 words offline.",
                    unlocked = logs.sumOf { it.wordsReviewed } >= 10,
                    progressLabel = "${logs.sumOf { it.wordsReviewed }.coerceAtMost(10)}/10 words"
                ),
                AchievementBadge(
                    id = "streak_7",
                    title = "7-Day Streak",
                    description = "Study consistently for 7 consecutive days.",
                    unlocked = longestStreak >= 7,
                    progressLabel = "${longestStreak.coerceAtMost(7)}/7 days"
                ),
                AchievementBadge(
                    id = "club_1000",
                    title = "1000 Words Club",
                    description = "Master 1,000 English vocabulary words.",
                    unlocked = masteredCount >= 1000,
                    progressLabel = "${masteredCount.coerceAtMost(1000)}/1000 words"
                )
            )

            UserStats(
                totalWordsInPool = words.size,
                wordsMastered = masteredCount,
                currentStreakDays = currentStreak,
                longestStreakDays = longestStreak,
                quizAccuracyPercent = accuracy,
                totalStudyMinutes = totalMinutes,
                heatmapLogs = logs,
                badges = badges
            )
        }

    private fun computeStreaks(activeDays: Set<Long>): Pair<Int, Int> {
        if (activeDays.isEmpty()) return 0 to 0
        val sorted = activeDays.sorted()
        var longest = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1L) {
                run++
                if (run > longest) longest = run
            } else {
                run = 1
            }
        }
        val today = LocalDate.now().toEpochDay()
        var current = 0
        var cursor = if (today in activeDays) today else today - 1L
        while (cursor in activeDays) {
            current++
            cursor--
        }
        return current to longest
    }
}

@Singleton
class DictionaryRepositoryImpl @Inject constructor(
    private val wordDao: WordDao
) : DictionaryRepository {
    override fun searchWords(query: String): Flow<List<Word>> {
        val source = if (query.isBlank()) wordDao.observeAll() else wordDao.search(query.trim())
        return source.map { entities -> entities.map { it.toDomain() } }
    }
}

@Singleton
class ContentManagerRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentPackDao: ContentPackDao,
    private val wordDao: WordDao,
    private val storyDao: StoryDao,
    private val idiomDao: IdiomDao,
    private val manifestService: ContentManifestService
) : ContentManagerRepository {

    override fun observeContentPacks(): Flow<List<ContentPack>> =
        contentPackDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun refreshManifestFromRemote(): Result<Unit> = runCatching {
        val manifest = manifestService.fetchManifest()
        val entities = manifest.packs.map { dto ->
            val existing = contentPackDao.getById(dto.id)
            ContentPackEntity(
                id = dto.id,
                title = dto.title,
                description = dto.description,
                type = PackType.valueOf(dto.type),
                version = dto.version,
                sizeBytes = dto.sizeBytes,
                downloadUrl = dto.downloadUrl,
                status = existing?.status ?: DownloadStatus.NOT_DOWNLOADED,
                progressPercent = existing?.progressPercent ?: 0,
                localPath = existing?.localPath,
                itemCount = dto.itemCount
            )
        }
        contentPackDao.insertAll(entities)
    }

    override fun enqueuePackDownload(packId: String) {
        val request = OneTimeWorkRequestBuilder<PackDownloadWorker>()
            .setInputData(workDataOf(PackDownloadWorker.KEY_PACK_ID to packId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "download_pack_$packId",
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    override suspend fun deletePack(packId: String) {
        if (packId == "core_day1") return // Built-in Day 1 core stays intact
        withContext(Dispatchers.IO) {
            val pack = contentPackDao.getById(packId) ?: return@withContext
            pack.localPath?.let { path ->
                val file = File(path)
                if (file.exists()) file.delete()
            }
            wordDao.deleteByPackId(packId)
            storyDao.deleteByPackId(packId)
            idiomDao.deleteByPackId(packId)
            contentPackDao.updateDownloadState(
                packId = packId,
                status = DownloadStatus.NOT_DOWNLOADED,
                progress = 0,
                localPath = null
            )
        }
    }

    override suspend fun getTotalUsedStorageBytes(): Long = withContext(Dispatchers.IO) {
        val packsDir = File(context.filesDir, "packs")
        if (!packsDir.exists()) return@withContext 42_000L
        val dynamicBytes = packsDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        42_000L + dynamicBytes
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_ARGB = longPreferencesKey("accent_argb")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val INCLUDE_ADVERBS = booleanPreferencesKey("include_adverbs")
        val DAILY_TARGET = intPreferencesKey("daily_target")
    }

    override fun observeSettings(): Flow<UserSettings> =
        context.settingsDataStore.data.map { prefs ->
            UserSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.LIGHT,
                customAccentArgb = prefs[Keys.ACCENT_ARGB] ?: 0xFF0F766EL,
                fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
                highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
                includeAdverbsInDailyGoal = prefs[Keys.INCLUDE_ADVERBS] ?: true,
                dailyTargetWords = prefs[Keys.DAILY_TARGET] ?: 40
            )
        }

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = UserSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.LIGHT,
                customAccentArgb = prefs[Keys.ACCENT_ARGB] ?: 0xFF0F766EL,
                fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
                highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
                includeAdverbsInDailyGoal = prefs[Keys.INCLUDE_ADVERBS] ?: true,
                dailyTargetWords = prefs[Keys.DAILY_TARGET] ?: 40
            )
            val next = transform(current)
            prefs[Keys.THEME_MODE] = next.themeMode.name
            prefs[Keys.ACCENT_ARGB] = next.customAccentArgb
            prefs[Keys.FONT_SCALE] = next.fontScale
            prefs[Keys.HIGH_CONTRAST] = next.highContrast
            prefs[Keys.INCLUDE_ADVERBS] = next.includeAdverbsInDailyGoal
            prefs[Keys.DAILY_TARGET] = if (next.includeAdverbsInDailyGoal) 40 else 30
        }
    }
}
