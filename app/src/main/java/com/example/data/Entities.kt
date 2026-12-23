package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Shadow Hunter",
    val avatarIndex: Int = 0,
    val onboardingCompleted: Boolean = false,
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val lastActiveDateKey: String = "",
    val totalWorkouts: Int = 0,
    val totalCalories: Int = 0,
    val totalMinutes: Int = 0,
    val weightKg: Double = 74.0,
    val heightCm: Double = 178.0,
    val chestCm: Double = 98.0,
    val waistCm: Double = 82.0,
    val armsCm: Double = 36.0,
    val beforePhotoPath: String? = null,
    val afterPhotoPath: String? = null,
    val darkThemeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true
)

@Entity(tableName = "daily_quests")
data class DailyQuestEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val title: String,
    val subtitle: String,
    val targetValue: Int,
    val currentValue: Int,
    val incrementStep: Int,
    val unit: String,
    val xpReward: Int,
    val iconKey: String,
    val isCompleted: Boolean
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateKey: String,
    val timestamp: Long,
    val category: String,
    val exerciseName: String,
    val sets: Int,
    val reps: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val xpEarned: Int
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateKey: String,
    val timestamp: Long,
    val weightKg: Double,
    val chestCm: Double,
    val waistCm: Double,
    val armsCm: Double,
    val note: String
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val xpBonus: Int,
    val targetCount: Int,
    val currentCount: Int,
    val iconKey: String,
    val isUnlocked: Boolean,
    val unlockedAt: Long? = null
)

@Entity(tableName = "leaderboard_entries")
data class LeaderboardEntryEntity(
    @PrimaryKey val id: String,
    val playerName: String,
    val avatarIndex: Int,
    val dailyXp: Int,
    val weeklyXp: Int,
    val globalXp: Int,
    val level: Int,
    val rankTitle: String,
    val isCurrentUser: Boolean = false
)
