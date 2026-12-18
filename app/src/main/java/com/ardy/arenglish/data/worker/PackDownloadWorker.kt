package com.ardy.arenglish.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ardy.arenglish.data.local.dao.ContentPackDao
import com.ardy.arenglish.data.local.dao.GrammarDao
import com.ardy.arenglish.data.local.dao.IdiomDao
import com.ardy.arenglish.data.local.dao.StoryDao
import com.ardy.arenglish.data.local.dao.WordDao
import com.ardy.arenglish.data.local.entity.GrammarLessonEntity
import com.ardy.arenglish.data.local.entity.IdiomEntity
import com.ardy.arenglish.data.local.entity.StoryEntity
import com.ardy.arenglish.data.local.entity.WordEntity
import com.ardy.arenglish.data.remote.ContentManifestService
import com.ardy.arenglish.data.remote.SeedBundleDto
import com.ardy.arenglish.domain.model.DownloadStatus
import com.ardy.arenglish.domain.model.PackType
import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.StoryLevel
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

@HiltWorker
class PackDownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val manifestService: ContentManifestService,
    private val contentPackDao: ContentPackDao,
    private val wordDao: WordDao,
    private val storyDao: StoryDao,
    private val grammarDao: GrammarDao,
    private val idiomDao: IdiomDao,
    private val json: Json
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val packId = inputData.getString(KEY_PACK_ID) ?: return@withContext Result.failure()
        val pack = contentPackDao.getById(packId) ?: return@withContext Result.failure()

        try {
            contentPackDao.updateDownloadState(packId, DownloadStatus.DOWNLOADING, 5, null)

            val packsDir = File(applicationContext.filesDir, "packs").apply { mkdirs() }
            val ext = if (pack.type == PackType.AUDIO_STORIES) "ogg" else "json"
            val targetFile = File(packsDir, "${pack.id}.$ext")

            val body = manifestService.downloadPack(pack.downloadUrl)
            val totalBytes = body.contentLength().takeIf { it > 0 } ?: pack.sizeBytes.coerceAtLeast(1L)

            body.byteStream().use { input ->
                targetFile.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var bytesCopied = 0L
                    var read: Int
                    var lastReported = 5
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        bytesCopied += read
                        val pct = ((bytesCopied * 90) / totalBytes).toInt().coerceIn(5, 95)
                        if (pct - lastReported >= 5) {
                            lastReported = pct
                            contentPackDao.updateDownloadState(packId, DownloadStatus.DOWNLOADING, pct, null)
                        }
                    }
                }
            }

            if (pack.type == PackType.AUDIO_STORIES) {
                storyDao.attachAudioPath("story_day1_morning", targetFile.absolutePath)
            } else {
                val bundle = json.decodeFromString<SeedBundleDto>(targetFile.readText())
                if (bundle.words.isNotEmpty()) {
                    wordDao.insertAll(bundle.words.map { dto ->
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
                            packId = packId
                        )
                    })
                }
                if (bundle.stories.isNotEmpty()) {
                    storyDao.insertAll(bundle.stories.map { dto ->
                        StoryEntity(
                            id = dto.id,
                            title = dto.title,
                            level = StoryLevel.valueOf(dto.level),
                            wordCount = dto.wordCount,
                            estimatedMinutes = dto.estimatedMinutes,
                            content = dto.content,
                            indonesianSummary = dto.indonesianSummary,
                            packId = packId
                        )
                    })
                }
                if (bundle.grammarLessons.isNotEmpty()) {
                    grammarDao.insertAll(bundle.grammarLessons.map { dto ->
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
                    })
                }
                if (bundle.idioms.isNotEmpty()) {
                    idiomDao.insertAll(bundle.idioms.map { dto ->
                        IdiomEntity(
                            id = dto.id,
                            phrase = dto.phrase,
                            meaningId = dto.meaningId,
                            meaningEn = dto.meaningEn,
                            exampleEn = dto.exampleEn,
                            packId = packId
                        )
                    })
                }
            }

            contentPackDao.updateDownloadState(
                packId = packId,
                status = DownloadStatus.INSTALLED,
                progress = 100,
                localPath = targetFile.absolutePath
            )
            Result.success()
        } catch (t: Throwable) {
            contentPackDao.updateDownloadState(packId, DownloadStatus.FAILED, 0, null)
            Result.retry()
        }
    }

    companion object {
        const val KEY_PACK_ID = "key_pack_id"
    }
}
