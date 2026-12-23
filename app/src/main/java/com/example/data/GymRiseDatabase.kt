package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        DailyQuestEntity::class,
        WorkoutLogEntity::class,
        BodyMeasurementEntity::class,
        AchievementEntity::class,
        LeaderboardEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GymRiseDatabase : RoomDatabase() {
    abstract fun gymRiseDao(): GymRiseDao

    companion object {
        @Volatile
        private var INSTANCE: GymRiseDatabase? = null

        fun getInstance(context: Context): GymRiseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GymRiseDatabase::class.java,
                    "gym_rise.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
