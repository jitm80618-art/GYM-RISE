package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class AwardResult(
    val xpGained: Int,
    val levelUpEvent: LevelUpEvent?,
    val newlyUnlockedAchievements: List<String>
)

class GymRiseRepository(
    private val dao: GymRiseDao,
    private val appContext: Context
) {
    private val todayKey: String
        get() = RpgEngine.todayDateKey()

    fun observeProfile(): Flow<UserProfileEntity> =
        dao.observeProfile().map { it ?: UserProfileEntity() }

    fun observeTodayQuests(): Flow<List<DailyQuestEntity>> =
        dao.observeDailyQuests(todayKey)

    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>> =
        dao.observeWorkoutLogs()

    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>> =
        dao.observeMeasurements()

    fun observeAchievements(): Flow<List<AchievementEntity>> =
        dao.observeAchievements()

    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>> =
        dao.observeLeaderboard()

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        val existingProfile = dao.getProfileOnce()
        val profile = existingProfile ?: UserProfileEntity().also { dao.upsertProfile(it) }

        val todayQuests = dao.getDailyQuestsOnce(todayKey)
        if (todayQuests.isEmpty()) {
            dao.upsertQuests(RpgEngine.defaultDailyQuests(todayKey))
        }

        val existingAchievements = dao.getAchievementsOnce()
        if (existingAchievements.isEmpty()) {
            dao.upsertAchievements(RpgEngine.defaultAchievements())
        }

        syncLeaderboardWithProfile(profile, dailyXpEarned = 0, weeklyXpEarned = 0, ensureRivals = true)
    }

    suspend fun completeOnboarding(username: String, avatarIndex: Int) = withContext(Dispatchers.IO) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val trimmed = username.trim().ifBlank { "Shadow Hunter" }
        val updated = current.copy(
            username = trimmed,
            avatarIndex = avatarIndex.coerceIn(0, 3),
            onboardingCompleted = true
        )
        dao.upsertProfile(updated)
        syncLeaderboardWithProfile(updated, dailyXpEarned = 0, weeklyXpEarned = 0, ensureRivals = true)
    }

    suspend fun updateProfileIdentity(username: String, avatarIndex: Int) = withContext(Dispatchers.IO) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val updated = current.copy(
            username = username.trim().ifBlank { current.username },
            avatarIndex = avatarIndex.coerceIn(0, 3)
        )
        dao.upsertProfile(updated)
        syncLeaderboardWithProfile(updated, dailyXpEarned = 0, weeklyXpEarned = 0)
    }

    suspend fun updateSettings(darkTheme: Boolean, notifications: Boolean) = withContext(Dispatchers.IO) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                darkThemeEnabled = darkTheme,
                notificationsEnabled = notifications
            )
        )
    }

    suspend fun updateHeight(heightCm: Double) = withContext(Dispatchers.IO) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(heightCm = heightCm.coerceIn(100.0, 250.0)))
    }

    suspend fun logMeasurement(
        weightKg: Double,
        heightCm: Double,
        chestCm: Double,
        waistCm: Double,
        armsCm: Double,
        note: String
    ): AwardResult = withContext(Dispatchers.IO) {
        val safeWeight = weightKg.coerceIn(25.0, 300.0)
        val safeHeight = heightCm.coerceIn(100.0, 250.0)
        val safeChest = chestCm.coerceIn(40.0, 200.0)
        val safeWaist = waistCm.coerceIn(40.0, 200.0)
        val safeArms = armsCm.coerceIn(15.0, 80.0)

        dao.insertMeasurement(
            BodyMeasurementEntity(
                dateKey = todayKey,
                timestamp = System.currentTimeMillis(),
                weightKg = safeWeight,
                chestCm = safeChest,
                waistCm = safeWaist,
                armsCm = safeArms,
                note = note.trim()
            )
        )
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                weightKg = safeWeight,
                heightCm = safeHeight,
                chestCm = safeChest,
                waistCm = safeWaist,
                armsCm = safeArms
            )
        )
        awardXp(baseXp = 25, reason = "Body Check-in Logged", isWorkout = false, addMinutes = 0, addCalories = 0)
    }

    suspend fun saveTransformationPhoto(uri: Uri, isBefore: Boolean): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = if (isBefore) {
                "transform_before_${System.currentTimeMillis()}.jpg"
            } else {
                "transform_after_${System.currentTimeMillis()}.jpg"
            }
            val destFile = File(appContext.filesDir, fileName)
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            val current = dao.getProfileOnce() ?: UserProfileEntity()
            val updated = if (isBefore) {
                current.copy(beforePhotoPath = destFile.absolutePath)
            } else {
                current.copy(afterPhotoPath = destFile.absolutePath)
            }
            dao.upsertProfile(updated)
            true
        }.getOrDefault(false)
    }

    suspend fun advanceQuest(questId: String, completeNow: Boolean = false): AwardResult? = withContext(Dispatchers.IO) {
        val quests = dao.getDailyQuestsOnce(todayKey)
        val quest = quests.firstOrNull { it.id == questId } ?: return@withContext null
        if (quest.isCompleted) return@withContext null

        val nextValue = if (completeNow) {
            quest.targetValue
        } else {
            (quest.currentValue + quest.incrementStep).coerceAtMost(quest.targetValue)
        }
        val completed = nextValue >= quest.targetValue
        dao.upsertQuest(
            quest.copy(
                currentValue = nextValue,
                isCompleted = completed
            )
        )
        if (completed) {
            awardXp(
                baseXp = quest.xpReward,
                reason = "Quest Cleared: ${quest.title}",
                isWorkout = false,
                addMinutes = 0,
                addCalories = 0
            )
        } else {
            null
        }
    }

    suspend fun completeExercise(exercise: ExerciseItem): AwardResult = withContext(Dispatchers.IO) {
        dao.insertWorkoutLog(
            WorkoutLogEntity(
                dateKey = todayKey,
                timestamp = System.currentTimeMillis(),
                category = exercise.category,
                exerciseName = exercise.name,
                sets = exercise.sets,
                reps = exercise.reps,
                durationMinutes = exercise.estimatedMinutes,
                caloriesBurned = exercise.calories,
                xpEarned = exercise.xpReward
            )
        )

        val questBonusXp = autoProgressQuestsFromWorkout(exercise)
        awardXp(
            baseXp = exercise.xpReward + questBonusXp,
            reason = "${exercise.name} Completed",
            isWorkout = true,
            addMinutes = exercise.estimatedMinutes,
            addCalories = exercise.calories
        )
    }

    private suspend fun autoProgressQuestsFromWorkout(exercise: ExerciseItem): Int {
        val quests = dao.getDailyQuestsOnce(todayKey).toMutableList()
        var bonusXp = 0

        suspend fun bumpQuest(id: String, delta: Int) {
            val idx = quests.indexOfFirst { it.id == id }
            if (idx == -1) return
            val q = quests[idx]
            if (q.isCompleted) return
            val next = (q.currentValue + delta).coerceAtMost(q.targetValue)
            val nowDone = next >= q.targetValue
            val updated = q.copy(currentValue = next, isCompleted = nowDone)
            quests[idx] = updated
            dao.upsertQuest(updated)
            if (nowDone) bonusXp += q.xpReward
        }

        bumpQuest("quest_daily_complete", 1)
        bumpQuest("quest_workout_20", exercise.estimatedMinutes)
        if (exercise.category.equals("Cardio", ignoreCase = true) || exercise.name.contains("Run", ignoreCase = true)) {
            bumpQuest("quest_run_10", exercise.estimatedMinutes)
        }
        if (exercise.name.contains("Push-up", ignoreCase = true)) {
            bumpQuest("quest_pushups", 20)
        }
        if (exercise.name.contains("Squat", ignoreCase = true)) {
            bumpQuest("quest_squats", 30)
        }
        return bonusXp
    }

    private suspend fun awardXp(
        baseXp: Int,
        reason: String,
        isWorkout: Boolean,
        addMinutes: Int,
        addCalories: Int
    ): AwardResult {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        val oldLevelInfo = RpgEngine.computeLevelInfo(profile.totalXp)

        val today = todayKey
        val yesterday = RpgEngine.yesterdayDateKey()
        val newStreak = when {
            !isWorkout && profile.lastActiveDateKey == today -> profile.streakDays
            profile.lastActiveDateKey == today -> profile.streakDays.coerceAtLeast(1)
            profile.lastActiveDateKey == yesterday -> profile.streakDays + 1
            else -> 1
        }
        val newBestStreak = maxOf(profile.bestStreakDays, newStreak)
        val newWorkouts = profile.totalWorkouts + if (isWorkout) 1 else 0
        val newMinutes = profile.totalMinutes + addMinutes
        val newCalories = profile.totalCalories + addCalories

        // First evaluate XP without achievement bonus
        var tentativeTotalXp = profile.totalXp + baseXp
        var tentativeLevelInfo = RpgEngine.computeLevelInfo(tentativeTotalXp)

        // Check and unlock achievements
        val achievements = dao.getAchievementsOnce()
        val newlyUnlocked = mutableListOf<String>()
        var achievementBonus = 0
        val updatedAchievements = achievements.map { ach ->
            val progress = when (ach.id) {
                "ach_first_workout" -> newWorkouts
                "ach_7_day_streak" -> newBestStreak
                "ach_30_day_warrior" -> newBestStreak
                "ach_100_workouts" -> newWorkouts
                "ach_10000_xp" -> tentativeTotalXp
                "ach_legendary" -> tentativeLevelInfo.level
                else -> ach.currentCount
            }.coerceAtMost(ach.targetCount)

            if (!ach.isUnlocked && progress >= ach.targetCount) {
                newlyUnlocked.add(ach.title)
                achievementBonus += ach.xpBonus
                ach.copy(
                    currentCount = progress,
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis()
                )
            } else {
                ach.copy(currentCount = progress)
            }
        }
        if (updatedAchievements.isNotEmpty()) {
            dao.upsertAchievements(updatedAchievements)
        }

        val totalGained = baseXp + achievementBonus
        tentativeTotalXp = profile.totalXp + totalGained
        tentativeLevelInfo = RpgEngine.computeLevelInfo(tentativeTotalXp)

        val updatedProfile = profile.copy(
            totalXp = tentativeTotalXp,
            streakDays = newStreak,
            bestStreakDays = newBestStreak,
            lastActiveDateKey = today,
            totalWorkouts = newWorkouts,
            totalMinutes = newMinutes,
            totalCalories = newCalories
        )
        dao.upsertProfile(updatedProfile)
        syncLeaderboardWithProfile(
            profile = updatedProfile,
            dailyXpEarned = totalGained,
            weeklyXpEarned = totalGained
        )

        val levelUpEvent = if (tentativeLevelInfo.level > oldLevelInfo.level) {
            LevelUpEvent(
                previousLevel = oldLevelInfo.level,
                newLevel = tentativeLevelInfo.level,
                newRank = tentativeLevelInfo.rank,
                rankChanged = tentativeLevelInfo.rank != oldLevelInfo.rank,
                xpGained = totalGained,
                reason = reason
            )
        } else null

        return AwardResult(
            xpGained = totalGained,
            levelUpEvent = levelUpEvent,
            newlyUnlockedAchievements = newlyUnlocked
        )
    }

    private suspend fun syncLeaderboardWithProfile(
        profile: UserProfileEntity,
        dailyXpEarned: Int,
        weeklyXpEarned: Int,
        ensureRivals: Boolean = false
    ) {
        if (ensureRivals) {
            dao.upsertLeaderboard(RpgEngine.defaultLeaderboardRivals())
        }
        val levelInfo = RpgEngine.computeLevelInfo(profile.totalXp)
        val entryId = "player_self"
        val currentSelf = LeaderboardEntryEntity(
            id = entryId,
            playerName = profile.username,
            avatarIndex = profile.avatarIndex,
            dailyXp = (profile.totalXp.coerceAtMost(600)) + dailyXpEarned,
            weeklyXp = (profile.totalXp.coerceAtMost(3500)) + weeklyXpEarned,
            globalXp = profile.totalXp,
            level = levelInfo.level,
            rankTitle = levelInfo.rank.title,
            isCurrentUser = true
        )
        dao.upsertLeaderboardEntry(currentSelf)
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.clearWorkoutLogs()
        dao.clearMeasurements()
        dao.clearQuests()
        dao.clearAchievements()
        dao.clearLeaderboard()

        val resetProfile = current.copy(
            totalXp = 0,
            streakDays = 0,
            bestStreakDays = 0,
            lastActiveDateKey = "",
            totalWorkouts = 0,
            totalCalories = 0,
            totalMinutes = 0,
            beforePhotoPath = null,
            afterPhotoPath = null
        )
        dao.upsertProfile(resetProfile)
        dao.upsertQuests(RpgEngine.defaultDailyQuests(todayKey))
        dao.upsertAchievements(RpgEngine.defaultAchievements())
        syncLeaderboardWithProfile(resetProfile, dailyXpEarned = 0, weeklyXpEarned = 0, ensureRivals = true)
    }
}
