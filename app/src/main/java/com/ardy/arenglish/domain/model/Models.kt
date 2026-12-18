package com.ardy.arenglish.domain.model

enum class PartOfSpeech(val label: String, val indonesianLabel: String) {
    NOUN("Noun", "Kata Benda"),
    VERB("Verb", "Kata Kerja"),
    ADJECTIVE("Adjective", "Kata Sifat"),
    ADVERB("Adverb", "Kata Keterangan")
}

enum class ReviewRating(val qualityScore: Int, val label: String) {
    HARD(2, "Hard"),
    MEDIUM(4, "Medium"),
    EASY(5, "Easy")
}

data class Word(
    val id: String,
    val english: String,
    val indonesian: String,
    val ipa: String,
    val pos: PartOfSpeech,
    val definitionEn: String,
    val exampleEn: String,
    val exampleId: String,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val packId: String = "core_day1",
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextReviewEpochDay: Long = 0L,
    val mastered: Boolean = false
)

enum class StoryLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class Story(
    val id: String,
    val title: String,
    val level: StoryLevel,
    val wordCount: Int,
    val estimatedMinutes: Int,
    val content: String,
    val indonesianSummary: String,
    val packId: String,
    val localAudioPath: String? = null,
    val isRead: Boolean = false
)

data class GrammarLesson(
    val id: String,
    val title: String,
    val level: StoryLevel,
    val summary: String,
    val explanation: String,
    val examples: List<String>,
    val exercisePrompt: String,
    val exerciseOptions: List<String>,
    val correctOptionIndex: Int,
    val completed: Boolean = false
)

data class Idiom(
    val id: String,
    val phrase: String,
    val meaningId: String,
    val meaningEn: String,
    val exampleEn: String,
    val packId: String = "core_day1"
)

data class StudyLog(
    val epochDay: Long,
    val wordsReviewed: Int,
    val quizCorrect: Int,
    val quizTotal: Int,
    val studySeconds: Long
)

enum class PackType(val label: String) {
    VOCABULARY("Vocabulary Pack"),
    STORY_TEXT("Story Text Pack"),
    AUDIO_STORIES("Audio Story Pack"),
    GRAMMAR_IDIOMS("Grammar & Idioms Pack")
}

enum class DownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    INSTALLED,
    FAILED
}

data class ContentPack(
    val id: String,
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
)

enum class AppThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SEPIA("Sepia"),
    OCEAN("Ocean"),
    FOREST("Forest")
}

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val customAccentArgb: Long = 0xFF0F766E,
    val fontScale: Float = 1.0f,
    val highContrast: Boolean = false,
    val includeAdverbsInDailyGoal: Boolean = true,
    val dailyTargetWords: Int = 40
)

data class DailyGoalBreakdown(
    val nouns: List<Word>,
    val verbs: List<Word>,
    val adjectives: List<Word>,
    val adverbs: List<Word>,
    val dueReviews: List<Word>
) {
    val allSessionWords: List<Word>
        get() = (dueReviews + nouns + verbs + adjectives + adverbs).distinctBy { it.id }

    val targetTotal: Int
        get() = nouns.size + verbs.size + adjectives.size + adverbs.size
}

enum class QuizType {
    MULTIPLE_CHOICE,
    FILL_IN_THE_BLANK,
    MATCHING
}

sealed class QuizQuestion(val id: String, val type: QuizType) {
    data class MultipleChoice(
        val questionId: String,
        val word: Word,
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int
    ) : QuizQuestion(questionId, QuizType.MULTIPLE_CHOICE)

    data class FillInTheBlank(
        val questionId: String,
        val word: Word,
        val sentenceWithBlank: String,
        val hintIndonesian: String,
        val correctAnswer: String
    ) : QuizQuestion(questionId, QuizType.FILL_IN_THE_BLANK)

    data class MatchingPairs(
        val questionId: String,
        val pairs: List<Pair<String, String>>
    ) : QuizQuestion(questionId, QuizType.MATCHING)
}

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class UserStats(
    val totalWordsInPool: Int,
    val wordsMastered: Int,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val quizAccuracyPercent: Int,
    val totalStudyMinutes: Long,
    val heatmapLogs: List<StudyLog>,
    val badges: List<AchievementBadge>
)
