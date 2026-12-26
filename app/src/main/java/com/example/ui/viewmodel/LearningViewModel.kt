package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.ArabicCurriculum
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.local.LearningProgressEntity
import com.example.data.model.ArabicLetter
import com.example.data.model.ArabicNumber
import com.example.data.model.ArabicWord
import com.example.data.model.LearningCategory
import com.example.data.repository.LearningRepository
import com.example.sensory.SensoryFeedbackManager
import com.example.ui.components.RewardCelebrationEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class QuizMode(val titleAr: String, val emoji: String) {
    MIXED("تحدي شامل", "🎲"),
    PICTURE_TO_WORD("صورة وكلمة", "🖼️"),
    PICTURE_TO_LETTER("الحرف الأول", "🔤"),
    COUNT_OBJECTS("عدّ الأشياء", "🔢")
}

data class QuizOption(
    val id: String,
    val display: String,
    val subLabel: String = ""
)

data class QuizQuestion(
    val itemId: String,
    val category: LearningCategory,
    val promptTitle: String,
    val visualContent: String, // big emoji or repeated counting emojis
    val hintText: String,
    val options: List<QuizOption>,
    val correctOptionId: String
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val isUnlocked: Boolean
)

data class LearningUiState(
    val progressMap: Map<String, LearningProgressEntity> = emptyMap(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val totalStars: Int = 0,
    val lettersPracticed: Int = 0,
    val numbersPracticed: Int = 0,
    val wordsPracticed: Int = 0,
    val playerRank: String = "نجم مبتدئ 🌱",
    val badges: List<AchievementBadge> = emptyList(),
    val isSpeaking: Boolean = false
)

class LearningViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LearningRepository(
        AppDatabase.getInstance(application).learningDao()
    )
    private val sensoryManager = SensoryFeedbackManager(application)

    private val _activeReward = MutableStateFlow<RewardCelebrationEvent?>(null)
    val activeReward: StateFlow<RewardCelebrationEvent?> = _activeReward.asStateFlow()

    private val _quizMode = MutableStateFlow(QuizMode.MIXED)
    val quizMode: StateFlow<QuizMode> = _quizMode.asStateFlow()

    private val _currentQuestion = MutableStateFlow<QuizQuestion?>(null)
    val currentQuestion: StateFlow<QuizQuestion?> = _currentQuestion.asStateFlow()

    private val _quizStreak = MutableStateFlow(0)
    val quizStreak: StateFlow<Int> = _quizStreak.asStateFlow()

    private val _wrongAttemptIds = MutableStateFlow<Set<String>>(emptySet())
    val wrongAttemptIds: StateFlow<Set<String>> = _wrongAttemptIds.asStateFlow()

    private val _showHintBanner = MutableStateFlow(false)
    val showHintBanner: StateFlow<Boolean> = _showHintBanner.asStateFlow()

    val uiState: StateFlow<LearningUiState> = combine(
        repository.progressMap,
        repository.settings,
        sensoryManager.isSpeaking
    ) { progressMap, settings, isSpeaking ->
        val totalStars = progressMap.values.sumOf { it.stars }
        val lettersPracticed = progressMap.values.count {
            it.category == LearningCategory.LETTER.name && it.stars > 0
        }
        val numbersPracticed = progressMap.values.count {
            it.category == LearningCategory.NUMBER.name && it.stars > 0
        }
        val wordsPracticed = progressMap.values.count {
            it.category == LearningCategory.WORD.name && it.stars > 0
        }
        val totalQuizWins = progressMap.values.sumOf { it.quizSuccessCount }
        val tracesDone = progressMap.values.count { it.traceCompleted }

        val rank = when {
            totalStars >= 50 -> "قائد النجوم الساطع 👑"
            totalStars >= 25 -> "بطل الكلمات 🏆"
            totalStars >= 10 -> "مستكشف لامع 🌟"
            else -> "نجم مبتدئ 🌱"
        }

        val badges = listOf(
            AchievementBadge(
                id = "badge_first_step",
                title = "أول خطوة",
                description = "تعلّم أول حرف أو رقم",
                emoji = "🌱",
                isUnlocked = totalStars >= 1
            ),
            AchievementBadge(
                id = "badge_artist",
                title = "رسّام الحروف",
                description = "تتبّع 3 أشكال بإصبعك",
                emoji = "🎨",
                isUnlocked = tracesDone >= 3
            ),
            AchievementBadge(
                id = "badge_counter",
                title = "عبقري العدّ",
                description = "تعلّم 5 أرقام مختلفة",
                emoji = "🖐️",
                isUnlocked = numbersPracticed >= 5
            ),
            AchievementBadge(
                id = "badge_word_builder",
                title = "صانع الكلمات",
                description = "أتقن 5 كلمات مصوّرة",
                emoji = "📖",
                isUnlocked = wordsPracticed >= 5
            ),
            AchievementBadge(
                id = "badge_quiz_star",
                title = "نجم التحدي",
                description = "أجب 5 إجابات صحيحة",
                emoji = "🏆",
                isUnlocked = totalQuizWins >= 5
            ),
            AchievementBadge(
                id = "badge_super_noor",
                title = "نور الساطع",
                description = "اجمع 30 نجمة مضيئة",
                emoji = "👑",
                isUnlocked = totalStars >= 30
            )
        )

        LearningUiState(
            progressMap = progressMap,
            settings = settings,
            totalStars = totalStars,
            lettersPracticed = lettersPracticed,
            numbersPracticed = numbersPracticed,
            wordsPracticed = wordsPracticed,
            playerRank = rank,
            badges = badges,
            isSpeaking = isSpeaking
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearningUiState()
    )

    init {
        generateNextQuestion()
    }

    private val praiseTitles = listOf(
        "مُمتاز! 🌟",
        "أحسنت يا بطل! 🏆",
        "رائع جداً! 🎉",
        "عمل مذهل! ✨",
        "أنت ذكي جداً! 🌈"
    )

    fun dismissReward() {
        _activeReward.value = null
    }

    fun onExploreLetter(letter: ArabicLetter) {
        val s = uiState.value.settings
        sensoryManager.vibratePattern(letter.vibrationPattern, s.vibrationEnabled)
        sensoryManager.speakArabic("${letter.name}، ${letter.exampleWord}", s.soundAssistEnabled, s.speechRate)
        viewModelScope.launch {
            repository.recordExploration(letter.id, LearningCategory.LETTER)
        }
    }

    fun onPlayLetterSensory(letter: ArabicLetter) {
        val s = uiState.value.settings
        sensoryManager.vibratePattern(letter.vibrationPattern, s.vibrationEnabled)
        sensoryManager.speakArabic(letter.name, s.soundAssistEnabled, s.speechRate)
    }

    fun onCompleteTrace(itemId: String, category: LearningCategory, label: String) {
        val beforeBadges = uiState.value.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        val s = uiState.value.settings
        sensoryManager.vibrateCelebration(s.vibrationEnabled)
        sensoryManager.speakArabic("أحسنت! $label", s.soundAssistEnabled, s.speechRate)

        viewModelScope.launch {
            repository.recordTraceCompleted(itemId, category)
            val newlyUnlocked = findNewBadgeTitle(beforeBadges)
            _activeReward.value = RewardCelebrationEvent(
                title = praiseTitles.random(),
                subtitle = "أتقنت كتابة «$label» بخطك الجميل!",
                starsEarned = 2,
                unlockedBadgeTitle = newlyUnlocked
            )
        }
    }

    fun onTapCountDot(number: ArabicNumber, tappedIndex: Int) {
        val s = uiState.value.settings
        sensoryManager.vibrateClick(s.vibrationEnabled)
        val countWord = ArabicCurriculum.numbers.getOrNull(tappedIndex + 1)?.wordName ?: number.wordName
        sensoryManager.speakArabic(countWord, s.soundAssistEnabled, s.speechRate)
    }

    fun onNumberCountCompleted(number: ArabicNumber) {
        val beforeBadges = uiState.value.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        val s = uiState.value.settings
        sensoryManager.vibrateCelebration(s.vibrationEnabled)
        sensoryManager.speakArabic("رائع! ${number.wordName}", s.soundAssistEnabled, s.speechRate)

        viewModelScope.launch {
            repository.recordExploration(number.id, LearningCategory.NUMBER)
            val newlyUnlocked = findNewBadgeTitle(beforeBadges)
            _activeReward.value = RewardCelebrationEvent(
                title = praiseTitles.random(),
                subtitle = "لقد عددت حتى الرقم ${number.easternGlyph} (${number.wordName})!",
                starsEarned = 1,
                unlockedBadgeTitle = newlyUnlocked
            )
        }
    }

    fun onExploreWord(word: ArabicWord) {
        val s = uiState.value.settings
        sensoryManager.vibrateClick(s.vibrationEnabled)
        sensoryManager.speakArabic(word.word, s.soundAssistEnabled, s.speechRate)
        viewModelScope.launch {
            repository.recordExploration(word.id, LearningCategory.WORD)
        }
    }

    fun onWordBuiltSuccess(word: ArabicWord) {
        val beforeBadges = uiState.value.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        val s = uiState.value.settings
        sensoryManager.vibrateCelebration(s.vibrationEnabled)
        sensoryManager.speakArabic("ممتاز! ${word.word}", s.soundAssistEnabled, s.speechRate)

        viewModelScope.launch {
            repository.recordQuizMastery(word.id, LearningCategory.WORD)
            val newlyUnlocked = findNewBadgeTitle(beforeBadges)
            _activeReward.value = RewardCelebrationEvent(
                title = praiseTitles.random(),
                subtitle = "ركّبت كلمة «${word.word}» بنجاح ${word.emoji}",
                starsEarned = 3,
                unlockedBadgeTitle = newlyUnlocked
            )
        }
    }

    fun onGentleHint() {
        sensoryManager.vibrateGentleHint(uiState.value.settings.vibrationEnabled)
    }

    fun setQuizMode(mode: QuizMode) {
        _quizMode.value = mode
        generateNextQuestion()
    }

    fun generateNextQuestion() {
        _wrongAttemptIds.value = emptySet()
        _showHintBanner.value = false

        val activeMode = if (_quizMode.value == QuizMode.MIXED) {
            listOf(QuizMode.PICTURE_TO_WORD, QuizMode.PICTURE_TO_LETTER, QuizMode.COUNT_OBJECTS).random()
        } else {
            _quizMode.value
        }

        val useEastern = uiState.value.settings.useEasternDigits

        val question = when (activeMode) {
            QuizMode.PICTURE_TO_WORD -> {
                val target = ArabicCurriculum.words.random()
                val distractors = ArabicCurriculum.words.filter { it.id != target.id }.shuffled().take(3)
                val options = (listOf(target) + distractors).shuffled().map {
                    QuizOption(id = it.id, display = it.word)
                }
                QuizQuestion(
                    itemId = target.id,
                    category = LearningCategory.WORD,
                    promptTitle = "اختر الكلمة المناسبة للصورة:",
                    visualContent = target.emoji,
                    hintText = "تلميح: ${target.visualCue}",
                    options = options,
                    correctOptionId = target.id
                )
            }
            QuizMode.PICTURE_TO_LETTER -> {
                val target = ArabicCurriculum.letters.random()
                val distractors = ArabicCurriculum.letters.filter { it.id != target.id }.shuffled().take(3)
                val options = (listOf(target) + distractors).shuffled().map {
                    QuizOption(id = it.id, display = it.glyph, subLabel = it.name)
                }
                QuizQuestion(
                    itemId = target.id,
                    category = LearningCategory.LETTER,
                    promptTitle = "بأي حرف تبدأ هذه الصورة؟",
                    visualContent = target.exampleEmoji,
                    hintText = "تلميح: الكلمة هي «${target.exampleWord}»",
                    options = options,
                    correctOptionId = target.id
                )
            }
            QuizMode.COUNT_OBJECTS, QuizMode.MIXED -> {
                val target = ArabicCurriculum.numbers.filter { it.value in 1..9 }.random()
                val distractors = ArabicCurriculum.numbers
                    .filter { it.value != target.value && it.value in 1..10 }
                    .shuffled()
                    .take(3)
                val options = (listOf(target) + distractors).shuffled().map {
                    val glyph = if (useEastern) it.easternGlyph else it.westernGlyph
                    QuizOption(id = it.id, display = glyph, subLabel = it.wordName)
                }
                val repeatedEmoji = List(target.value) { target.objectEmoji }.joinToString(" ")
                QuizQuestion(
                    itemId = target.id,
                    category = LearningCategory.NUMBER,
                    promptTitle = "عدّ الأشكال واختر الرقم الصحيح:",
                    visualContent = repeatedEmoji,
                    hintText = "تلميح: عدّها واحداً تلو الآخر، عددها ${target.wordName}!",
                    options = options,
                    correctOptionId = target.id
                )
            }
        }
        _currentQuestion.value = question
    }

    fun submitQuizOption(optionId: String) {
        val question = _currentQuestion.value ?: return
        val s = uiState.value.settings

        if (optionId == question.correctOptionId) {
            val beforeBadges = uiState.value.badges.filter { it.isUnlocked }.map { it.id }.toSet()
            _quizStreak.value += 1
            sensoryManager.vibrateCelebration(s.vibrationEnabled)
            val correctDisplay = question.options.firstOrNull { it.id == optionId }?.display ?: ""
            sensoryManager.speakArabic("ممتاز! $correctDisplay", s.soundAssistEnabled, s.speechRate)

            viewModelScope.launch {
                repository.recordQuizMastery(question.itemId, question.category)
                val newlyUnlocked = findNewBadgeTitle(beforeBadges)
                val streakSuffix = if (_quizStreak.value >= 2) " • سلسلة ${_quizStreak.value} إجابات متتالية 🔥" else ""
                _activeReward.value = RewardCelebrationEvent(
                    title = praiseTitles.random(),
                    subtitle = "إجابة صحيحة وذكية!$streakSuffix",
                    starsEarned = 3,
                    unlockedBadgeTitle = newlyUnlocked
                )
                generateNextQuestion()
            }
        } else {
            _quizStreak.value = 0
            _wrongAttemptIds.value = _wrongAttemptIds.value + optionId
            _showHintBanner.value = true
            sensoryManager.vibrateGentleHint(s.vibrationEnabled)
        }
    }

    private fun findNewBadgeTitle(previousIds: Set<String>): String? {
        return uiState.value.badges
            .firstOrNull { it.isUnlocked && !previousIds.contains(it.id) }
            ?.title
    }

    fun updateSettings(newSettings: AppSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            _quizStreak.value = 0
        }
    }

    override fun onCleared() {
        super.onCleared()
        sensoryManager.release()
    }
}
