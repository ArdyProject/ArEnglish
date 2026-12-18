package com.ardy.arenglish.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ardy.arenglish.domain.model.ContentPack
import com.ardy.arenglish.domain.model.DownloadStatus
import com.ardy.arenglish.domain.model.GrammarLesson
import com.ardy.arenglish.domain.model.Idiom
import com.ardy.arenglish.domain.model.PackType
import com.ardy.arenglish.domain.model.PartOfSpeech
import com.ardy.arenglish.domain.model.Story
import com.ardy.arenglish.domain.model.StoryLevel
import com.ardy.arenglish.domain.model.StudyLog
import com.ardy.arenglish.domain.model.Word

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val id: String,
    val english: String,
    val indonesian: String,
    val ipa: String,
    val pos: PartOfSpeech,
    val definitionEn: String,
    val exampleEn: String,
    val exampleId: String,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val packId: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextReviewEpochDay: Long = 0L,
    val mastered: Boolean = false
) {
    fun toDomain() = Word(
        id = id,
        english = english,
        indonesian = indonesian,
        ipa = ipa,
        pos = pos,
        definitionEn = definitionEn,
        exampleEn = exampleEn,
        exampleId = exampleId,
        synonyms = synonyms,
        antonyms = antonyms,
        packId = packId,
        repetitions = repetitions,
        intervalDays = intervalDays,
        easeFactor = easeFactor,
        nextReviewEpochDay = nextReviewEpochDay,
        mastered = mastered
    )

    companion object {
        fun fromDomain(w: Word) = WordEntity(
            id = w.id,
            english = w.english,
            indonesian = w.indonesian,
            ipa = w.ipa,
            pos = w.pos,
            definitionEn = w.definitionEn,
            exampleEn = w.exampleEn,
            exampleId = w.exampleId,
            synonyms = w.synonyms,
            antonyms = w.antonyms,
            packId = w.packId,
            repetitions = w.repetitions,
            intervalDays = w.intervalDays,
            easeFactor = w.easeFactor,
            nextReviewEpochDay = w.nextReviewEpochDay,
            mastered = w.mastered
        )
    }
}

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val level: StoryLevel,
    val wordCount: Int,
    val estimatedMinutes: Int,
    val content: String,
    val indonesianSummary: String,
    val packId: String,
    val localAudioPath: String? = null,
    val isRead: Boolean = false
) {
    fun toDomain() = Story(
        id = id,
        title = title,
        level = level,
        wordCount = wordCount,
        estimatedMinutes = estimatedMinutes,
        content = content,
        indonesianSummary = indonesianSummary,
        packId = packId,
        localAudioPath = localAudioPath,
        isRead = isRead
    )
}

@Entity(tableName = "grammar_lessons")
data class GrammarLessonEntity(
    @PrimaryKey val id: String,
    val title: String,
    val level: StoryLevel,
    val summary: String,
    val explanation: String,
    val examples: List<String>,
    val exercisePrompt: String,
    val exerciseOptions: List<String>,
    val correctOptionIndex: Int,
    val completed: Boolean = false
) {
    fun toDomain() = GrammarLesson(
        id = id,
        title = title,
        level = level,
        summary = summary,
        explanation = explanation,
        examples = examples,
        exercisePrompt = exercisePrompt,
        exerciseOptions = exerciseOptions,
        correctOptionIndex = correctOptionIndex,
        completed = completed
    )
}

@Entity(tableName = "idioms")
data class IdiomEntity(
    @PrimaryKey val id: String,
    val phrase: String,
    val meaningId: String,
    val meaningEn: String,
    val exampleEn: String,
    val packId: String
) {
    fun toDomain() = Idiom(
        id = id,
        phrase = phrase,
        meaningId = meaningId,
        meaningEn = meaningEn,
        exampleEn = exampleEn,
        packId = packId
    )
}

@Entity(tableName = "study_logs")
data class StudyLogEntity(
    @PrimaryKey val epochDay: Long,
    val wordsReviewed: Int = 0,
    val quizCorrect: Int = 0,
    val quizTotal: Int = 0,
    val studySeconds: Long = 0L
) {
    fun toDomain() = StudyLog(
        epochDay = epochDay,
        wordsReviewed = wordsReviewed,
        quizCorrect = quizCorrect,
        quizTotal = quizTotal,
        studySeconds = studySeconds
    )
}

@Entity(tableName = "content_packs")
data class ContentPackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val type: PackType,
    val version: Int,
    val sizeBytes: Long,
    val downloadUrl: String,
    val status: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,
    val progressPercent: Int = 0,
    val localPath: String? = null,
    val itemCount: Int = 0
) {
    fun toDomain() = ContentPack(
        id = id,
        title = title,
        description = description,
        type = type,
        version = version,
        sizeBytes = sizeBytes,
        downloadUrl = downloadUrl,
        status = status,
        progressPercent = progressPercent,
        localPath = localPath,
        itemCount = itemCount
    )
}
