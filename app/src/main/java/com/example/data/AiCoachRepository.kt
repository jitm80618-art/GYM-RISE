package com.example.data

import kotlinx.coroutines.delay

data class AiCoachResponse(
    val title: String,
    val body: String,
    val isSamplePreview: Boolean = true
)

/**
 * Single AI boundary interface.
 * Firebase setup was declined in this session, so no live Gemini call is performed.
 * Swap in a Firebase AI Logic implementation here if Firebase is later enabled.
 */
interface AiRepository {
    suspend fun askCoach(
        prompt: String,
        playerLevel: Int,
        rankTitle: String,
        streakDays: Int
    ): Result<AiCoachResponse>
}

class PlaceholderAiRepository : AiRepository {
    override suspend fun askCoach(
        prompt: String,
        playerLevel: Int,
        rankTitle: String,
        streakDays: Int
    ): Result<AiCoachResponse> {
        delay(550)
        val q = prompt.lowercase()
        val response = when {
            "plan" in q || "routine" in q && "beginner" !in q -> AiCoachResponse(
                title = "Sample Preview • 4-Day Rise Split",
                body = "[Sample Preview — Connect Firebase AI Logic for live Gemini coaching]\n\n" +
                    "Tailored sample plan for Lv.$playerLevel ($rankTitle):\n" +
                    "• Day 1 (Push): Incline DB Press 4×10, Overhead Titan Press 4×8, Bench Dips 3×12\n" +
                    "• Day 2 (Pull): Shadow Pull-ups 4×8, Single-Arm Row 3×10, Supinated Curl 3×12\n" +
                    "• Day 3 (Legs + Abs): Goblet Squats 4×12, Walking Lunges 3×12, Core Lock Plank 3×60s\n" +
                    "• Day 4 (Cardio + Full Body): Thruster Flow 4×10, Neon Interval Sprints 6×30s\n\n" +
                    "Rest 45–60s between sets and log each workout in the Workout tab to earn XP."
            )

            "beginner" in q -> AiCoachResponse(
                title = "Sample Preview • Beginner Awakening Routine",
                body = "[Sample Preview — Connect Firebase AI Logic for live Gemini coaching]\n\n" +
                    "Start strong with 3 full-body sessions per week:\n" +
                    "• Explosive Push-ups (or incline push-ups): 3×10\n" +
                    "• Goblet Titan Squats: 3×12\n" +
                    "• Single-Arm Dumbbell Row: 3×10 each side\n" +
                    "• Core Lock Plank: 3×30–45s\n" +
                    "• Finish with 10 min brisk walk or Sector Run.\n\n" +
                    "Focus on crisp form first — consistency builds your streak bonus faster than ego lifting."
            )

            "recover" in q || "rest" in q || "sore" in q -> AiCoachResponse(
                title = "Sample Preview • Recovery Protocol",
                body = "[Sample Preview — Connect Firebase AI Logic for live Gemini coaching]\n\n" +
                    "Active recovery beats skipping momentum:\n" +
                    "• Sleep 7.5–9 hours for optimal muscle repair.\n" +
                    "• Complete your Drink Enough Water quest (8 cups baseline).\n" +
                    "• Take a 15-minute easy walk + gentle hip/shoulder mobility work.\n" +
                    "• Train a fresh muscle group or take a scheduled rest day if soreness exceeds 7/10."
            )

            "motivat" in q || "push" in q || "tired" in q -> AiCoachResponse(
                title = "Sample Preview • Hunter Mindset",
                body = "[Sample Preview — Connect Firebase AI Logic for live Gemini coaching]\n\n" +
                    "You're holding Level $playerLevel ($rankTitle) with a $streakDays-day streak.\n\n" +
                    "Every rep you finish when you don't feel like it is double armor for your discipline. " +
                    "Commit to just the first 5 minutes — complete one set of push-ups or squats, and momentum will carry the rest."
            )

            "suggest" in q || "exercise" in q -> AiCoachResponse(
                title = "Sample Preview • High-XP Exercise Picks",
                body = "[Sample Preview — Connect Firebase AI Logic for live Gemini coaching]\n\n" +
                    "Top compound picks from your catalog:\n" +
                    "• Full Body: Dumbbell Thruster Flow (165 XP)\n" +
                    "• Legs: Goblet Titan Squats (145 XP)\n" +
                    "• Back: Shadow Pull-ups (150 XP)\n" +
                    "• Cardio: Endurance Sector Run (170 XP)\n\n" +
                    "Pair any of these with your Daily Quests to stack XP rapidly."
            )

            else -> AiCoachResponse(
                title = "Sample Preview • Coach Guidance",
                body = "[Sample Preview — Connect Firebase AI Logic for live Gemini coaching]\n\n" +
                    "Regarding \"$prompt\":\n" +
                    "For sustainable fitness progress, aim for 2–4 quality strength sessions plus 2 light cardio sessions each week. " +
                    "Use progressive overload (add 1–2 reps or slight weight each week), hit protein at every meal, and keep 45–75s rest timers inside Gym Rise.\n\n" +
                    "Enable Firebase AI Logic to unlock real-time personalized Gemini responses."
            )
        }
        return Result.success(response)
    }
}
