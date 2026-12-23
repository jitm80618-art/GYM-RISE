package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PlayerRank(
    val title: String,
    val minLevel: Int,
    val badgeCode: String,
    val tagline: String
) {
    BEGINNER("Beginner", 1, "E-RANK", "First spark awakened"),
    WARRIOR("Warrior", 5, "C-RANK", "Forged through iron"),
    ELITE("Elite", 10, "A-RANK", "Beyond human limits"),
    MASTER("Master", 20, "S-RANK", "Commander of discipline"),
    LEGEND("Legend", 35, "SS-RANK", "Ascended apex titan");

    companion object {
        fun forLevel(level: Int): PlayerRank {
            return entries.lastOrNull { level >= it.minLevel } ?: BEGINNER
        }
    }
}

data class LevelInfo(
    val level: Int,
    val totalXp: Int,
    val xpIntoCurrentLevel: Int,
    val xpRequiredForNextLevel: Int,
    val progressFraction: Float,
    val rank: PlayerRank,
    val nextRank: PlayerRank?
)

data class LevelUpEvent(
    val previousLevel: Int,
    val newLevel: Int,
    val newRank: PlayerRank,
    val rankChanged: Boolean,
    val xpGained: Int,
    val reason: String
)

object RpgEngine {

    /**
     * Smooth RPG XP curve:
     * Lv 1 -> 2 requires 250 XP, Lv 2 -> 3 requires 350 XP, etc.
     */
    fun xpRequiredToAdvance(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return 250 + (safeLevel - 1) * 100
    }

    fun computeLevelInfo(totalXp: Int): LevelInfo {
        var remaining = totalXp.coerceAtLeast(0)
        var level = 1
        var req = xpRequiredToAdvance(level)

        while (remaining >= req) {
            remaining -= req
            level++
            req = xpRequiredToAdvance(level)
        }

        val rank = PlayerRank.forLevel(level)
        val nextRank = PlayerRank.entries.firstOrNull { it.minLevel > level }
        val fraction = if (req > 0) (remaining.toFloat() / req.toFloat()).coerceIn(0f, 1f) else 0f

        return LevelInfo(
            level = level,
            totalXp = totalXp.coerceAtLeast(0),
            xpIntoCurrentLevel = remaining,
            xpRequiredForNextLevel = req,
            progressFraction = fraction,
            rank = rank,
            nextRank = nextRank
        )
    }

    fun todayDateKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }

    fun lastSevenDateKeys(): List<Pair<String, String>> {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return (0..6).map {
            val key = keyFmt.format(cal.time)
            val label = labelFmt.format(cal.time).take(3)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            key to label
        }
    }

    fun defaultDailyQuests(dateKey: String): List<DailyQuestEntity> = listOf(
        DailyQuestEntity(
            id = "quest_pushups",
            dateKey = dateKey,
            title = "Complete 20 Push-ups",
            subtitle = "Upper-body power trial",
            targetValue = 20,
            currentValue = 0,
            incrementStep = 5,
            unit = "reps",
            xpReward = 80,
            iconKey = "pushups",
            isCompleted = false
        ),
        DailyQuestEntity(
            id = "quest_squats",
            dateKey = dateKey,
            title = "Complete 30 Squats",
            subtitle = "Lower-body foundation",
            targetValue = 30,
            currentValue = 0,
            incrementStep = 10,
            unit = "reps",
            xpReward = 90,
            iconKey = "squats",
            isCompleted = false
        ),
        DailyQuestEntity(
            id = "quest_workout_20",
            dateKey = dateKey,
            title = "20-Minute Workout",
            subtitle = "Log focused training time",
            targetValue = 20,
            currentValue = 0,
            incrementStep = 5,
            unit = "min",
            xpReward = 120,
            iconKey = "timer",
            isCompleted = false
        ),
        DailyQuestEntity(
            id = "quest_run_10",
            dateKey = dateKey,
            title = "10-Minute Running",
            subtitle = "Boost stamina & engine",
            targetValue = 10,
            currentValue = 0,
            incrementStep = 5,
            unit = "min",
            xpReward = 100,
            iconKey = "run",
            isCompleted = false
        ),
        DailyQuestEntity(
            id = "quest_water",
            dateKey = dateKey,
            title = "Drink Enough Water",
            subtitle = "Hydration recovery protocol",
            targetValue = 8,
            currentValue = 0,
            incrementStep = 1,
            unit = "cups",
            xpReward = 50,
            iconKey = "water",
            isCompleted = false
        ),
        DailyQuestEntity(
            id = "quest_daily_complete",
            dateKey = dateKey,
            title = "Complete Daily Workout",
            subtitle = "Clear any full exercise session",
            targetValue = 1,
            currentValue = 0,
            incrementStep = 1,
            unit = "session",
            xpReward = 150,
            iconKey = "sword",
            isCompleted = false
        )
    )

    fun defaultAchievements(): List<AchievementEntity> = listOf(
        AchievementEntity(
            id = "ach_first_workout",
            title = "First Workout",
            description = "Complete your very first training session",
            xpBonus = 150,
            targetCount = 1,
            currentCount = 0,
            iconKey = "bolt",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "ach_7_day_streak",
            title = "7-Day Streak",
            description = "Maintain your fitness streak for 7 days",
            xpBonus = 300,
            targetCount = 7,
            currentCount = 0,
            iconKey = "flame",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "ach_30_day_warrior",
            title = "30-Day Warrior",
            description = "Build an unstoppable 30-day streak",
            xpBonus = 750,
            targetCount = 30,
            currentCount = 0,
            iconKey = "shield",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "ach_100_workouts",
            title = "100 Workouts",
            description = "Finish 100 total workout sessions",
            xpBonus = 1000,
            targetCount = 100,
            currentCount = 0,
            iconKey = "dumbbell",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "ach_10000_xp",
            title = "10,000 XP",
            description = "Accumulate 10,000 lifetime RPG XP",
            xpBonus = 500,
            targetCount = 10000,
            currentCount = 0,
            iconKey = "sparkles",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "ach_legendary",
            title = "Legendary Player",
            description = "Ascend to Legend rank at Level 35",
            xpBonus = 1500,
            targetCount = 35,
            currentCount = 1,
            iconKey = "crown",
            isUnlocked = false
        )
    )

    fun defaultLeaderboardRivals(): List<LeaderboardEntryEntity> = listOf(
        LeaderboardEntryEntity("rival_1", "Apex Kai", 0, 520, 2940, 18420, 22, "Master"),
        LeaderboardEntryEntity("rival_2", "Valkyrie Nova", 1, 460, 2510, 14850, 19, "Elite"),
        LeaderboardEntryEntity("rival_3", "Iron Jin", 2, 390, 2180, 11200, 16, "Elite"),
        LeaderboardEntryEntity("rival_4", "Cyber Wren", 3, 310, 1740, 8640, 14, "Elite"),
        LeaderboardEntryEntity("rival_5", "Pulse Zero", 0, 240, 1320, 5400, 10, "Elite"),
        LeaderboardEntryEntity("rival_6", "Storm Mira", 1, 180, 960, 2920, 7, "Warrior"),
        LeaderboardEntryEntity("rival_7", "Vortex Leo", 2, 120, 620, 1450, 5, "Warrior"),
        LeaderboardEntryEntity("rival_8", "Rookie Ash", 3, 60, 280, 420, 2, "Beginner")
    )
}
