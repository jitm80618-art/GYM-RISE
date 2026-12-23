package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementEntity
import com.example.data.AiRepository
import com.example.data.AwardResult
import com.example.data.BodyMeasurementEntity
import com.example.data.DailyQuestEntity
import com.example.data.ExerciseItem
import com.example.data.GymRiseDatabase
import com.example.data.GymRiseRepository
import com.example.data.LeaderboardEntryEntity
import com.example.data.LevelInfo
import com.example.data.LevelUpEvent
import com.example.data.PlaceholderAiRepository
import com.example.data.RpgEngine
import com.example.data.UserProfileEntity
import com.example.data.WorkoutCatalog
import com.example.data.WorkoutLogEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiMessage(
    val id: Long,
    val fromUser: Boolean,
    val title: String? = null,
    val text: String,
    val isSamplePreview: Boolean = false
)

data class RestTimerState(
    val totalSeconds: Int = 60,
    val remainingSeconds: Int = 60,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false
)

data class DayActivityPoint(
    val label: String,
    val xp: Int,
    val workouts: Int
)

data class GymRiseUiState(
    val isReady: Boolean = false,
    val profile: UserProfileEntity = UserProfileEntity(),
    val levelInfo: LevelInfo = RpgEngine.computeLevelInfo(0),
    val quests: List<DailyQuestEntity> = emptyList(),
    val workoutLogs: List<WorkoutLogEntity> = emptyList(),
    val measurements: List<BodyMeasurementEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val leaderboard: List<LeaderboardEntryEntity> = emptyList(),
    val weeklyActivity: List<DayActivityPoint> = emptyList(),
    val selectedCategory: String = WorkoutCatalog.categories.first(),
    val activeExercise: ExerciseItem? = null,
    val checkedSets: Set<Int> = emptySet(),
    val restTimer: RestTimerState = RestTimerState(),
    val levelUpEvent: LevelUpEvent? = null,
    val xpBannerMessage: String? = null
)

data class AiCoachUiState(
    val messages: List<AiMessage> = listOf(
        AiMessage(
            id = 1L,
            fromUser = false,
            title = "AI Coach Ready (Sample Preview)",
            text = "Ask for a personalized workout plan, exercise picks, recovery advice, motivation, or a beginner routine.\n\nNote: Live Gemini responses require Firebase. Sample preview responses are active.",
            isSamplePreview = true
        )
    ),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class GymRiseViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val database = GymRiseDatabase.getInstance(application)
    private val repository = GymRiseRepository(database.gymRiseDao(), application)
    private val aiRepository: AiRepository = PlaceholderAiRepository()

    private val _selectedCategory = MutableStateFlow(WorkoutCatalog.categories.first())
    private val _activeExercise = MutableStateFlow<ExerciseItem?>(null)
    private val _checkedSets = MutableStateFlow<Set<Int>>(emptySet())
    private val _restTimer = MutableStateFlow(RestTimerState())
    private val _levelUpEvent = MutableStateFlow<LevelUpEvent?>(null)
    private val _xpBannerMessage = MutableStateFlow<String?>(null)
    private val _isReady = MutableStateFlow(false)

    private val _aiState = MutableStateFlow(AiCoachUiState())
    val aiState: StateFlow<AiCoachUiState> = _aiState.asStateFlow()

    private var timerJob: Job? = null
    private var bannerJob: Job? = null

    private data class CoreDataBundle(
        val profile: UserProfileEntity,
        val quests: List<DailyQuestEntity>,
        val logs: List<WorkoutLogEntity>,
        val measurements: List<BodyMeasurementEntity>,
        val achievements: List<AchievementEntity>,
        val leaderboard: List<LeaderboardEntryEntity>
    )

    private val coreDataFlow = combine(
        repository.observeProfile(),
        repository.observeTodayQuests(),
        repository.observeWorkoutLogs(),
        repository.observeMeasurements(),
        repository.observeAchievements(),
        repository.observeLeaderboard()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CoreDataBundle(
            profile = values[0] as UserProfileEntity,
            quests = values[1] as List<DailyQuestEntity>,
            logs = values[2] as List<WorkoutLogEntity>,
            measurements = values[3] as List<BodyMeasurementEntity>,
            achievements = values[4] as List<AchievementEntity>,
            leaderboard = values[5] as List<LeaderboardEntryEntity>
        )
    }

    val uiState: StateFlow<GymRiseUiState> = combine(
        coreDataFlow,
        _isReady,
        _selectedCategory,
        _activeExercise,
        _checkedSets,
        _restTimer,
        _levelUpEvent,
        _xpBannerMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val bundle = values[0] as CoreDataBundle
        val ready = values[1] as Boolean
        val category = values[2] as String
        val activeExercise = values[3] as ExerciseItem?
        val checkedSets = values[4] as Set<Int>
        val restTimer = values[5] as RestTimerState
        val levelUp = values[6] as LevelUpEvent?
        val xpBanner = values[7] as String?

        val weekly = buildWeeklyActivity(bundle.logs)
        GymRiseUiState(
            isReady = ready,
            profile = bundle.profile,
            levelInfo = RpgEngine.computeLevelInfo(bundle.profile.totalXp),
            quests = bundle.quests,
            workoutLogs = bundle.logs,
            measurements = bundle.measurements,
            achievements = bundle.achievements,
            leaderboard = bundle.leaderboard,
            weeklyActivity = weekly,
            selectedCategory = category,
            activeExercise = activeExercise,
            checkedSets = checkedSets,
            restTimer = restTimer,
            levelUpEvent = levelUp,
            xpBannerMessage = xpBanner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = GymRiseUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _isReady.value = true
        }
    }

    private fun buildWeeklyActivity(logs: List<WorkoutLogEntity>): List<DayActivityPoint> {
        val grouped = logs.groupBy { it.dateKey }
        return RpgEngine.lastSevenDateKeys().map { (dateKey, label) ->
            val dayLogs = grouped[dateKey].orEmpty()
            DayActivityPoint(
                label = label,
                xp = dayLogs.sumOf { it.xpEarned },
                workouts = dayLogs.size
            )
        }
    }

    fun completeOnboarding(username: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.completeOnboarding(username, avatarIndex)
            showXpBanner("Welcome, ${username.trim().ifBlank { "Hunter" }}! Your rise begins.")
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun openExercise(exercise: ExerciseItem) {
        stopRestTimer()
        _activeExercise.value = exercise
        _checkedSets.value = emptySet()
        _restTimer.value = RestTimerState(
            totalSeconds = exercise.restSeconds,
            remainingSeconds = exercise.restSeconds,
            isRunning = false,
            isFinished = false
        )
    }

    fun closeExercise() {
        stopRestTimer()
        _activeExercise.value = null
        _checkedSets.value = emptySet()
    }

    fun toggleSetChecked(setIndex: Int) {
        _checkedSets.update { current ->
            if (setIndex in current) current - setIndex else current + setIndex
        }
    }

    fun startRestTimer() {
        val current = _restTimer.value
        val startFrom = if (current.remainingSeconds <= 0) current.totalSeconds else current.remainingSeconds
        _restTimer.value = current.copy(remainingSeconds = startFrom, isRunning = true, isFinished = false)
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_restTimer.value.remainingSeconds > 0 && _restTimer.value.isRunning) {
                delay(1000L)
                _restTimer.update { st ->
                    val next = (st.remainingSeconds - 1).coerceAtLeast(0)
                    st.copy(
                        remainingSeconds = next,
                        isRunning = next > 0,
                        isFinished = next == 0
                    )
                }
            }
        }
    }

    fun pauseRestTimer() {
        timerJob?.cancel()
        _restTimer.update { it.copy(isRunning = false) }
    }

    fun resetRestTimer() {
        timerJob?.cancel()
        val total = _activeExercise.value?.restSeconds ?: _restTimer.value.totalSeconds
        _restTimer.value = RestTimerState(totalSeconds = total, remainingSeconds = total, isRunning = false, isFinished = false)
    }

    fun addRestSeconds(delta: Int) {
        _restTimer.update { st ->
            val newTotal = (st.totalSeconds + delta).coerceAtLeast(15)
            val newRem = (st.remainingSeconds + delta).coerceAtLeast(0)
            st.copy(totalSeconds = maxOf(newTotal, newRem), remainingSeconds = newRem, isFinished = false)
        }
    }

    private fun stopRestTimer() {
        timerJob?.cancel()
        _restTimer.update { it.copy(isRunning = false) }
    }

    fun completeActiveExercise() {
        val exercise = _activeExercise.value ?: return
        viewModelScope.launch {
            val result = repository.completeExercise(exercise)
            handleAwardResult(result, "${exercise.name} cleared")
            closeExercise()
        }
    }

    fun advanceQuest(questId: String, completeNow: Boolean = false) {
        viewModelScope.launch {
            val result = repository.advanceQuest(questId, completeNow)
            if (result != null) {
                handleAwardResult(result, "Quest completed")
            }
        }
    }

    fun logMeasurement(
        weightKg: Double,
        heightCm: Double,
        chestCm: Double,
        waistCm: Double,
        armsCm: Double,
        note: String
    ) {
        viewModelScope.launch {
            val result = repository.logMeasurement(weightKg, heightCm, chestCm, waistCm, armsCm, note)
            handleAwardResult(result, "Check-in saved")
        }
    }

    fun saveTransformationPhoto(uri: Uri, isBefore: Boolean) {
        viewModelScope.launch {
            val ok = repository.saveTransformationPhoto(uri, isBefore)
            showXpBanner(
                if (ok) {
                    if (isBefore) "Before photo updated" else "After photo updated"
                } else {
                    "Could not save selected photo"
                }
            )
        }
    }

    fun updateProfileIdentity(username: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.updateProfileIdentity(username, avatarIndex)
            showXpBanner("Profile updated")
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            val notif = uiState.value.profile.notificationsEnabled
            repository.updateSettings(darkTheme = enabled, notifications = notif)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val dark = uiState.value.profile.darkThemeEnabled
            repository.updateSettings(darkTheme = dark, notifications = enabled)
            showXpBanner(if (enabled) "Quest reminders enabled" else "Quest reminders muted")
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _levelUpEvent.value = null
            showXpBanner("Progress reset to Level 1")
        }
    }

    fun dismissLevelUp() {
        _levelUpEvent.value = null
    }

    fun dismissXpBanner() {
        _xpBannerMessage.value = null
    }

    private fun handleAwardResult(result: AwardResult, fallbackLabel: String) {
        val achNote = if (result.newlyUnlockedAchievements.isNotEmpty()) {
            " • Unlocked: ${result.newlyUnlockedAchievements.joinToString()}"
        } else ""
        showXpBanner("+${result.xpGained} XP • $fallbackLabel$achNote")
        if (result.levelUpEvent != null) {
            _levelUpEvent.value = result.levelUpEvent
        }
    }

    private fun showXpBanner(message: String) {
        _xpBannerMessage.value = message
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(3400L)
            _xpBannerMessage.value = null
        }
    }

    fun sendAiMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank() || _aiState.value.isLoading) return

        val snapshot = uiState.value
        val userMsg = AiMessage(
            id = System.nanoTime(),
            fromUser = true,
            text = trimmed
        )
        _aiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = aiRepository.askCoach(
                prompt = trimmed,
                playerLevel = snapshot.levelInfo.level,
                rankTitle = snapshot.levelInfo.rank.title,
                streakDays = snapshot.profile.streakDays
            )
            result.onSuccess { response ->
                val coachMsg = AiMessage(
                    id = System.nanoTime(),
                    fromUser = false,
                    title = response.title,
                    text = response.body,
                    isSamplePreview = response.isSamplePreview
                )
                _aiState.update {
                    it.copy(
                        messages = it.messages + coachMsg,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _aiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "AI Coach is unavailable."
                    )
                }
            }
        }
    }
}
