package com.example.data

enum class ExerciseVisualType { STRENGTH, CARDIO }

data class ExerciseItem(
    val id: String,
    val category: String,
    val name: String,
    val difficulty: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val estimatedMinutes: Int,
    val calories: Int,
    val xpReward: Int,
    val instructions: List<String>,
    val targetMuscles: String,
    val visualType: ExerciseVisualType
)

object WorkoutCatalog {
    val categories = listOf(
        "Chest",
        "Back",
        "Biceps",
        "Triceps",
        "Shoulders",
        "Legs",
        "Abs",
        "Full Body",
        "Cardio"
    )

    val exercises: List<ExerciseItem> = listOf(
        // Chest
        ExerciseItem(
            id = "chest_pushup",
            category = "Chest",
            name = "Explosive Push-ups",
            difficulty = "Beginner",
            sets = 3,
            reps = "12-15 reps",
            restSeconds = 45,
            estimatedMinutes = 8,
            calories = 75,
            xpReward = 95,
            targetMuscles = "Pectorals, Triceps, Front Delts",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Set hands slightly wider than shoulder-width with core braced tight.",
                "Lower your chest cleanly under control until elbows reach ~90 degrees.",
                "Drive forcefully through the palms to rise back to lockout without sagging hips."
            )
        ),
        ExerciseItem(
            id = "chest_db_press",
            category = "Chest",
            name = "Incline Dumbbell Press",
            difficulty = "Intermediate",
            sets = 4,
            reps = "10-12 reps",
            restSeconds = 60,
            estimatedMinutes = 14,
            calories = 115,
            xpReward = 135,
            targetMuscles = "Upper Chest, Shoulders, Triceps",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Set bench to a 30-degree incline and plant both feet solidly.",
                "Lower dumbbells beside your upper chest with forearms vertical.",
                "Press upward in a smooth arc, squeezing the chest near the top."
            )
        ),
        ExerciseItem(
            id = "chest_fly",
            category = "Chest",
            name = "Cyber Cable / DB Fly",
            difficulty = "Intermediate",
            sets = 3,
            reps = "12-15 reps",
            restSeconds = 45,
            estimatedMinutes = 10,
            calories = 80,
            xpReward = 105,
            targetMuscles = "Inner & Outer Pectorals",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Hold weights out wide with a slight, locked bend in both elbows.",
                "Open arms until you feel a controlled stretch across your chest.",
                "Bring palms together overhead in a hugging motion and pause 1 second."
            )
        ),

        // Back
        ExerciseItem(
            id = "back_pullup",
            category = "Back",
            name = "Shadow Pull-ups",
            difficulty = "Intermediate",
            sets = 4,
            reps = "6-10 reps",
            restSeconds = 75,
            estimatedMinutes = 12,
            calories = 110,
            xpReward = 150,
            targetMuscles = "Lats, Rhomboids, Biceps",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Grip the bar just outside shoulder width and engage your shoulders down.",
                "Pull your chest toward the bar by driving elbows down to your ribs.",
                "Lower all the way to full stretch with steady control."
            )
        ),
        ExerciseItem(
            id = "back_row",
            category = "Back",
            name = "Single-Arm Dumbbell Row",
            difficulty = "Beginner",
            sets = 3,
            reps = "10-12 / side",
            restSeconds = 60,
            estimatedMinutes = 12,
            calories = 100,
            xpReward = 120,
            targetMuscles = "Lats, Mid-Back, Rear Delts",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Brace one knee and hand on a bench, keeping your spine neutral and flat.",
                "Pull the dumbbell toward your hip pocket rather than straight up to your chest.",
                "Hold the contraction briefly, then lower smoothly to feel a full lat stretch."
            )
        ),
        ExerciseItem(
            id = "back_superman",
            category = "Back",
            name = "Superman Pulses",
            difficulty = "Beginner",
            sets = 3,
            reps = "15 reps",
            restSeconds = 40,
            estimatedMinutes = 8,
            calories = 60,
            xpReward = 85,
            targetMuscles = "Lower Back, Glutes, Upper Back",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Lie face down with arms extended overhead and neck neutral.",
                "Lift chest, arms, and thighs off the floor simultaneously.",
                "Pause for 2 seconds at the peak and lower softly with zero momentum."
            )
        ),

        // Biceps
        ExerciseItem(
            id = "biceps_curl",
            category = "Biceps",
            name = "Supinated Dumbbell Curl",
            difficulty = "Beginner",
            sets = 3,
            reps = "12 reps",
            restSeconds = 45,
            estimatedMinutes = 9,
            calories = 65,
            xpReward = 95,
            targetMuscles = "Biceps Brachii",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Stand tall with elbows pinned lightly near your torso.",
                "Curl dumbbells up while rotating palms upward at the midpoint.",
                "Lower slowly over 3 full seconds to maximize muscle tension."
            )
        ),
        ExerciseItem(
            id = "biceps_hammer",
            category = "Biceps",
            name = "Hammer Strike Curls",
            difficulty = "Intermediate",
            sets = 4,
            reps = "10-12 reps",
            restSeconds = 45,
            estimatedMinutes = 11,
            calories = 75,
            xpReward = 110,
            targetMuscles = "Brachialis, Forearms, Biceps",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Hold dumbbells in a neutral grip with thumbs pointing forward.",
                "Lift smoothly toward shoulder height without swinging your lower back.",
                "Squeeze at the top and lower with full eccentric control."
            )
        ),
        ExerciseItem(
            id = "biceps_conc",
            category = "Biceps",
            name = "Peak Concentration Curl",
            difficulty = "Intermediate",
            sets = 3,
            reps = "10 / arm",
            restSeconds = 45,
            estimatedMinutes = 10,
            calories = 60,
            xpReward = 100,
            targetMuscles = "Biceps Peak",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Sit on a bench and anchor the back of your elbow against your inner thigh.",
                "Curl strictly using the bicep without shoulder shift.",
                "Pause for 1 second at top contraction before lowering completely."
            )
        ),

        // Triceps
        ExerciseItem(
            id = "triceps_dips",
            category = "Triceps",
            name = "Power Bench Dips",
            difficulty = "Beginner",
            sets = 3,
            reps = "12-15 reps",
            restSeconds = 45,
            estimatedMinutes = 9,
            calories = 70,
            xpReward = 95,
            targetMuscles = "Triceps, Front Shoulders",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Grip bench edge behind you with feet planted out front.",
                "Keep elbows tucked straight back as you lower to 90 degrees.",
                "Drive upward smoothly to lock out the triceps."
            )
        ),
        ExerciseItem(
            id = "triceps_oh",
            category = "Triceps",
            name = "Overhead Extension",
            difficulty = "Intermediate",
            sets = 4,
            reps = "12 reps",
            restSeconds = 50,
            estimatedMinutes = 11,
            calories = 75,
            xpReward = 115,
            targetMuscles = "Triceps Long Head",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Hold a dumbbell overhead with both palms cradling the top plate.",
                "Bend only at the elbows, lowering the weight behind your head.",
                "Extend upward firmly while keeping upper arms vertical."
            )
        ),
        ExerciseItem(
            id = "triceps_diamond",
            category = "Triceps",
            name = "Diamond Push-ups",
            difficulty = "Intermediate",
            sets = 3,
            reps = "10-12 reps",
            restSeconds = 60,
            estimatedMinutes = 9,
            calories = 80,
            xpReward = 110,
            targetMuscles = "Triceps, Inner Chest",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Bring index fingers and thumbs together under your sternum.",
                "Lower chest directly over your hands with elbows close to sides.",
                "Press powerfully back up while keeping abs braced."
            )
        ),

        // Shoulders
        ExerciseItem(
            id = "shld_press",
            category = "Shoulders",
            name = "Overhead Titan Press",
            difficulty = "Intermediate",
            sets = 4,
            reps = "8-10 reps",
            restSeconds = 60,
            estimatedMinutes = 13,
            calories = 105,
            xpReward = 135,
            targetMuscles = "Anterior & Lateral Delts, Triceps",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Start weights at shoulder height with forearms stacked under wrists.",
                "Press vertically overhead while bracing glutes and core.",
                "Lower deliberately back to ear level before the next rep."
            )
        ),
        ExerciseItem(
            id = "shld_lateral",
            category = "Shoulders",
            name = "Neon Lateral Raises",
            difficulty = "Beginner",
            sets = 4,
            reps = "15 reps",
            restSeconds = 40,
            estimatedMinutes = 10,
            calories = 65,
            xpReward = 100,
            targetMuscles = "Lateral Deltoids",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Stand with light dumbbells at your sides and slight forward lean.",
                "Raise arms out until parallel with the floor, leading with elbows.",
                "Control the descent smoothly without dropping the tension."
            )
        ),
        ExerciseItem(
            id = "shld_pike",
            category = "Shoulders",
            name = "Pike Push-up Hold",
            difficulty = "Advanced",
            sets = 3,
            reps = "8-10 reps",
            restSeconds = 60,
            estimatedMinutes = 10,
            calories = 90,
            xpReward = 125,
            targetMuscles = "Deltoids, Upper Traps, Triceps",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Form an inverted V with hips lifted high and heels pushing down.",
                "Lower the top of your head forward between your hands.",
                "Press back strongly through your shoulders to return to peak height."
            )
        ),

        // Legs
        ExerciseItem(
            id = "legs_squat",
            category = "Legs",
            name = "Goblet Titan Squats",
            difficulty = "Beginner",
            sets = 4,
            reps = "12-15 reps",
            restSeconds = 60,
            estimatedMinutes = 14,
            calories = 140,
            xpReward = 145,
            targetMuscles = "Quads, Glutes, Core",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Hold a dumbbell close to your chest with feet shoulder-width apart.",
                "Sit hips down and back, keeping knees tracking cleanly over toes.",
                "Drive hard through midfoot to stand tall and lock glutes."
            )
        ),
        ExerciseItem(
            id = "legs_lunge",
            category = "Legs",
            name = "Walking Power Lunges",
            difficulty = "Intermediate",
            sets = 3,
            reps = "12 / leg",
            restSeconds = 60,
            estimatedMinutes = 12,
            calories = 125,
            xpReward = 130,
            targetMuscles = "Quads, Hamstrings, Glutes",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Step forward smoothly and drop back knee just shy of the floor.",
                "Keep your torso upright and core actively braced.",
                "Drive through the front heel directly into the next stride."
            )
        ),
        ExerciseItem(
            id = "legs_rdl",
            category = "Legs",
            name = "Romanian Hinge Deadlift",
            difficulty = "Intermediate",
            sets = 4,
            reps = "10 reps",
            restSeconds = 75,
            estimatedMinutes = 14,
            calories = 135,
            xpReward = 145,
            targetMuscles = "Hamstrings, Glutes, Lower Back",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Hold weights in front of thighs with soft knees and proud chest.",
                "Push hips straight back while sliding weights close along your legs.",
                "Stop at mid-shin hamstring tension, then snap hips forward upright."
            )
        ),

        // Abs
        ExerciseItem(
            id = "abs_plank",
            category = "Abs",
            name = "Core Lock Plank",
            difficulty = "Beginner",
            sets = 3,
            reps = "60 sec hold",
            restSeconds = 40,
            estimatedMinutes = 7,
            calories = 55,
            xpReward = 90,
            targetMuscles = "Transverse Abs, Obliques, Lower Back",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Align elbows directly beneath shoulders with body in one laser line.",
                "Tuck pelvis slightly, squeeze glutes, and brace hard like taking a punch.",
                "Breathe calmly through your nose while holding steady posture."
            )
        ),
        ExerciseItem(
            id = "abs_legraise",
            category = "Abs",
            name = "Hanging / Floor Leg Raise",
            difficulty = "Intermediate",
            sets = 3,
            reps = "12-15 reps",
            restSeconds = 45,
            estimatedMinutes = 9,
            calories = 65,
            xpReward = 105,
            targetMuscles = "Lower Abs, Hip Flexors",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Press lower back flush against the mat with hands bracing at sides.",
                "Lift straight legs smoothly toward 90 degrees with zero swinging.",
                "Lower slowly to just above the floor before initiating the next rep."
            )
        ),
        ExerciseItem(
            id = "abs_twist",
            category = "Abs",
            name = "Cyber Russian Twists",
            difficulty = "Beginner",
            sets = 3,
            reps = "20 total twists",
            restSeconds = 40,
            estimatedMinutes = 8,
            calories = 70,
            xpReward = 95,
            targetMuscles = "Obliques, Rectus Abdominis",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Sit back at 45 degrees with spine long and feet lightly elevated.",
                "Rotate torso fully left and right, touching hands near each hip.",
                "Keep movement rhythmic and controlled through your obliques."
            )
        ),

        // Full Body
        ExerciseItem(
            id = "full_burpee",
            category = "Full Body",
            name = "Apex Burpee Blitz",
            difficulty = "Advanced",
            sets = 4,
            reps = "10-12 reps",
            restSeconds = 60,
            estimatedMinutes = 12,
            calories = 165,
            xpReward = 175,
            targetMuscles = "Full Body, Conditioning, Core",
            visualType = ExerciseVisualType.CARDIO,
            instructions = listOf(
                "Drop hands flat to the floor and kick feet straight into a crisp plank.",
                "Lower chest to the ground, push back up, and jump feet under hands.",
                "Explode vertically into a soft-landing jump with arms overhead."
            )
        ),
        ExerciseItem(
            id = "full_thruster",
            category = "Full Body",
            name = "Dumbbell Thruster Flow",
            difficulty = "Intermediate",
            sets = 4,
            reps = "10 reps",
            restSeconds = 60,
            estimatedMinutes = 14,
            calories = 155,
            xpReward = 165,
            targetMuscles = "Legs, Core, Shoulders",
            visualType = ExerciseVisualType.STRENGTH,
            instructions = listOf(
                "Rack dumbbells at shoulders and sink into a deep, upright squat.",
                "Drive violently upward using leg momentum to press overhead.",
                "Receive weights back smoothly at shoulders directly into rep two."
            )
        ),
        ExerciseItem(
            id = "full_climber",
            category = "Full Body",
            name = "Hyper Mountain Climbers",
            difficulty = "Beginner",
            sets = 3,
            reps = "40 sec burst",
            restSeconds = 40,
            estimatedMinutes = 9,
            calories = 120,
            xpReward = 120,
            targetMuscles = "Core, Shoulders, Quads, Cardio",
            visualType = ExerciseVisualType.CARDIO,
            instructions = listOf(
                "Begin in a strong high plank with hands under shoulders.",
                "Alternate driving knees toward your chest rapidly while keeping hips level.",
                "Maintain steady breaths throughout the entire speed interval."
            )
        ),

        // Cardio
        ExerciseItem(
            id = "cardio_sprint",
            category = "Cardio",
            name = "Neon Interval Sprints",
            difficulty = "Intermediate",
            sets = 6,
            reps = "30 sec sprint",
            restSeconds = 45,
            estimatedMinutes = 12,
            calories = 180,
            xpReward = 160,
            targetMuscles = "Cardiovascular Engine, Legs",
            visualType = ExerciseVisualType.CARDIO,
            instructions = listOf(
                "Warm up with 2 minutes of light jogging or brisk walking.",
                "Sprint at 85-90% intensity for 30 seconds with strong arm drive.",
                "Walk or jog gently during the 45-second active recovery countdown."
            )
        ),
        ExerciseItem(
            id = "cardio_rope",
            category = "Cardio",
            name = "Phantom Jump Rope",
            difficulty = "Beginner",
            sets = 5,
            reps = "60 sec rounds",
            restSeconds = 30,
            estimatedMinutes = 10,
            calories = 140,
            xpReward = 125,
            targetMuscles = "Calves, Coordination, Endurance",
            visualType = ExerciseVisualType.CARDIO,
            instructions = listOf(
                "Stay light on the balls of your feet with quick, low rebounds.",
                "Rotate wrists smoothly beside your hips rather than swinging arms.",
                "Keep posture tall and eyes locked forward."
            )
        ),
        ExerciseItem(
            id = "cardio_hiit_run",
            category = "Cardio",
            name = "Endurance Sector Run",
            difficulty = "Beginner",
            sets = 1,
            reps = "10-20 min steady",
            restSeconds = 60,
            estimatedMinutes = 15,
            calories = 190,
            xpReward = 170,
            targetMuscles = "Heart, Lungs, Lower Body",
            visualType = ExerciseVisualType.CARDIO,
            instructions = listOf(
                "Set a sustainable pace where you can still speak short phrases.",
                "Relax shoulders, land softly beneath your center of mass.",
                "Log this session to boost your daily running quest automatically!"
            )
        )
    )

    fun byCategory(category: String): List<ExerciseItem> =
        exercises.filter { it.category.equals(category, ignoreCase = true) }
}
