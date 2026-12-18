package com.ardy.arenglish.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ardy.arenglish.domain.model.AppThemeMode
import com.ardy.arenglish.domain.model.ContentPack
import com.ardy.arenglish.domain.model.DailyGoalBreakdown
import com.ardy.arenglish.domain.model.GrammarLesson
import com.ardy.arenglish.domain.model.Idiom
import com.ardy.arenglish.domain.model.QuizQuestion
import com.ardy.arenglish.domain.model.ReviewRating
import com.ardy.arenglish.domain.model.Story
import com.ardy.arenglish.domain.model.UserSettings
import com.ardy.arenglish.domain.model.UserStats
import com.ardy.arenglish.domain.model.Word
import com.ardy.arenglish.domain.quiz.QuizEngine
import com.ardy.arenglish.domain.repository.ContentManagerRepository
import com.ardy.arenglish.domain.repository.DictionaryRepository
import com.ardy.arenglish.domain.repository.LearningRepository
import com.ardy.arenglish.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LearnSubMode {
    FLASHCARDS,
    QUIZ,
    GRAMMAR,
    IDIOMS
}

data class LearnUiState(
    val dailyGoal: DailyGoalBreakdown? = null,
    val allWords: List<Word> = emptyList(),
    val grammarLessons: List<GrammarLesson> = emptyList(),
    val idioms: List<Idiom> = emptyList(),
    val quizQuestions: List<QuizQuestion> = emptyList(),
    val currentCardIndex: Int = 0,
    val reviewedTodayCount: Int = 0,
    val subMode: LearnSubMode = LearnSubMode.FLASHCARDS,
    val quizScore: Int = 0,
    val quizAnswered: Int = 0
)

@HiltViewModel
class LearnViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    settingsRepository: SettingsRepository,
    private val quizEngine: QuizEngine
) : ViewModel() {

    private val _subMode = MutableStateFlow(LearnSubMode.FLASHCARDS)
    private val _currentCardIndex = MutableStateFlow(0)
    private val _reviewedTodayCount = MutableStateFlow(0)
    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    private val _quizScore = MutableStateFlow(0)
    private val _quizAnswered = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            learningRepository.ensureSeeded()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val dailyGoalFlow = settingsRepository.observeSettings()
        .flatMapLatest { learningRepository.observeDailyGoal(it.includeAdverbsInDailyGoal) }

    private val contentFlow = combine(
        dailyGoalFlow,
        learningRepository.observeAllWords(),
        learningRepository.observeGrammarLessons(),
        learningRepository.observeIdioms()
    ) { goal, allWords, grammar, idioms ->
        QuadContent(goal, allWords, grammar, idioms)
    }

    private val cardStateFlow = combine(
        _subMode,
        _currentCardIndex,
        _reviewedTodayCount
    ) { mode, cardIdx, reviewed ->
        Triple(mode, cardIdx, reviewed)
    }

    private val quizStateFlow = combine(
        _quizQuestions,
        _quizScore,
        _quizAnswered
    ) { existingQuiz, qScore, qAnswered ->
        Triple(existingQuiz, qScore, qAnswered)
    }

    val uiState: StateFlow<LearnUiState> = combine(
        contentFlow,
        cardStateFlow,
        quizStateFlow
    ) { content, cardUi, quizUi ->
        val (mode, cardIdx, reviewed) = cardUi
        val (existingQuiz, qScore, qAnswered) = quizUi
        val quiz = existingQuiz.ifEmpty {
            quizEngine.buildSessionQuestions(content.goal.allSessionWords, content.allWords)
        }

        LearnUiState(
            dailyGoal = content.goal,
            allWords = content.allWords,
            grammarLessons = content.grammar,
            idioms = content.idioms,
            quizQuestions = quiz,
            currentCardIndex = cardIdx.coerceIn(0, (content.goal.allSessionWords.size - 1).coerceAtLeast(0)),
            reviewedTodayCount = reviewed,
            subMode = mode,
            quizScore = qScore,
            quizAnswered = qAnswered
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LearnUiState())

    private data class QuadContent(
        val goal: DailyGoalBreakdown,
        val allWords: List<Word>,
        val grammar: List<GrammarLesson>,
        val idioms: List<Idiom>
    )

    fun setSubMode(mode: LearnSubMode) {
        _subMode.value = mode
    }

    fun rateCurrentCard(word: Word, rating: ReviewRating, totalCards: Int) {
        viewModelScope.launch {
            learningRepository.recordWordReview(word.id, rating)
            _reviewedTodayCount.value += 1
            if (totalCards > 0) {
                _currentCardIndex.value = (_currentCardIndex.value + 1) % totalCards
            }
        }
    }

    fun regenerateQuiz() {
        val goal = uiState.value.dailyGoal ?: return
        _quizQuestions.value = quizEngine.buildSessionQuestions(goal.allSessionWords, uiState.value.allWords)
        _quizScore.value = 0
        _quizAnswered.value = 0
    }

    fun submitQuizAnswer(isCorrect: Boolean) {
        _quizAnswered.value += 1
        if (isCorrect) _quizScore.value += 1
        viewModelScope.launch {
            learningRepository.recordQuizOutcome(
                correct = if (isCorrect) 1 else 0,
                total = 1,
                studySeconds = 12L
            )
        }
    }

    fun completeGrammarLesson(lessonId: String) {
        viewModelScope.launch {
            learningRepository.markGrammarCompleted(lessonId)
        }
    }
}

@HiltViewModel
class DictionaryViewModel @Inject constructor(
    private val dictionaryRepository: DictionaryRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val results: StateFlow<List<Word>> = _query
        .flatMapLatest { dictionaryRepository.searchWords(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }
}

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val learningRepository: LearningRepository
) : ViewModel() {

    val stories: StateFlow<List<Story>> = learningRepository.observeStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun markStoryRead(storyId: String) {
        viewModelScope.launch {
            learningRepository.markStoryRead(storyId)
        }
    }
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    learningRepository: LearningRepository
) : ViewModel() {

    val stats: StateFlow<UserStats?> = learningRepository.observeUserStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

data class ContentManagerUiState(
    val packs: List<ContentPack> = emptyList(),
    val totalUsedBytes: Long = 42_000L,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null
)

@HiltViewModel
class ContentManagerViewModel @Inject constructor(
    private val contentManagerRepository: ContentManagerRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _totalUsedBytes = MutableStateFlow(42_000L)

    init {
        refreshStorageUsage()
    }

    val uiState: StateFlow<ContentManagerUiState> = combine(
        contentManagerRepository.observeContentPacks(),
        _totalUsedBytes,
        _isRefreshing,
        _statusMessage
    ) { packs, bytes, refreshing, msg ->
        ContentManagerUiState(
            packs = packs,
            totalUsedBytes = bytes,
            isRefreshing = refreshing,
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ContentManagerUiState())

    fun refreshCatalog() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = contentManagerRepository.refreshManifestFromRemote()
            _isRefreshing.value = false
            _statusMessage.value = if (result.isSuccess) {
                "Catalog synced."
            } else {
                "Offline mode: showing local pack catalog."
            }
        }
    }

    fun downloadPack(packId: String) {
        contentManagerRepository.enqueuePackDownload(packId)
        _statusMessage.value = "Queued background download via WorkManager."
    }

    fun deletePack(packId: String) {
        viewModelScope.launch {
            contentManagerRepository.deletePack(packId)
            refreshStorageUsage()
            _statusMessage.value = "Removed pack and reclaimed storage."
        }
    }

    private fun refreshStorageUsage() {
        viewModelScope.launch {
            _totalUsedBytes.value = contentManagerRepository.getTotalUsedStorageBytes()
        }
    }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(themeMode = mode) }
        }
    }

    fun setCustomAccent(argb: Long) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(customAccentArgb = argb) }
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(fontScale = scale.coerceIn(0.85f, 1.35f)) }
        }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(highContrast = enabled) }
        }
    }

    fun setIncludeAdverbs(include: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(includeAdverbsInDailyGoal = include) }
        }
    }
}
