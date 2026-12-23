package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GymRiseDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM daily_quests WHERE dateKey = :dateKey ORDER BY isCompleted ASC, xpReward DESC")
    fun observeDailyQuests(dateKey: String): Flow<List<DailyQuestEntity>>

    @Query("SELECT * FROM daily_quests WHERE dateKey = :dateKey")
    suspend fun getDailyQuestsOnce(dateKey: String): List<DailyQuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuests(quests: List<DailyQuestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuest(quest: DailyQuestEntity)

    @Query("DELETE FROM daily_quests")
    suspend fun clearQuests()

    @Query("SELECT * FROM workout_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs")
    suspend fun clearWorkoutLogs()

    @Query("SELECT * FROM body_measurements ORDER BY timestamp DESC LIMIT 50")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements")
    suspend fun clearMeasurements()

    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, targetCount ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("SELECT * FROM leaderboard_entries")
    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboard(entries: List<LeaderboardEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntryEntity)

    @Query("DELETE FROM leaderboard_entries")
    suspend fun clearLeaderboard()
}
