package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExerciseItem
import com.example.data.ExerciseVisualType
import com.example.data.WorkoutCatalog
import com.example.ui.components.GlowButton
import com.example.ui.components.RpgCard
import com.example.ui.theme.LocalGymColors
import com.example.viewmodel.GymRiseUiState
import com.example.viewmodel.RestTimerState

@Composable
fun WorkoutScreen(
    state: GymRiseUiState,
    onSelectCategory: (String) -> Unit,
    onOpenExercise: (ExerciseItem) -> Unit,
    onCloseExercise: () -> Unit,
    onToggleSet: (Int) -> Unit,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddTimerSeconds: (Int) -> Unit,
    onCompleteExercise: () -> Unit
) {
    val active = state.activeExercise
    if (active != null) {
        BackHandler(onBack = onCloseExercise)
        ExerciseSessionScreen(
            exercise = active,
            checkedSets = state.checkedSets,
            restTimer = state.restTimer,
            onBack = onCloseExercise,
            onToggleSet = onToggleSet,
            onStartTimer = onStartTimer,
            onPauseTimer = onPauseTimer,
            onResetTimer = onResetTimer,
            onAddSeconds = onAddTimerSeconds,
            onComplete = onCompleteExercise
        )
        return
    }

    val gym = LocalGymColors.current
    val filtered = remember(state.selectedCategory) {
        WorkoutCatalog.byCategory(state.selectedCategory)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "TRAINING ARENA",
                        style = MaterialTheme.typography.labelSmall,
                        color = gym.cyan
                    )
                    Text(
                        text = "Choose Your Battle",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "9 workout categories • Clear sets & earn instant RPG XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 9 Categories Horizontal Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkoutCatalog.categories.forEach { cat ->
                        val selected = cat == state.selectedCategory
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectCategory(cat) }
                                .testTag("category_chip_${cat.lowercase().replace(" ", "_")}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) gym.cyan.copy(alpha = 0.2f) else gym.cardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) gym.cyan else gym.cardBorder
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = cat.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) gym.cyan else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onClick = { onOpenExercise(exercise) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: ExerciseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gym = LocalGymColors.current
    val imageRes = if (exercise.visualType == ExerciseVisualType.CARDIO) {
        R.drawable.img_workout_cardio
    } else {
        R.drawable.img_workout_strength
    }

    RpgCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}"),
        accentColor = if (exercise.visualType == ExerciseVisualType.CARDIO) gym.cyan else gym.purple,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = stringResource(id = R.string.desc_workout_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x3304060D), Color(0xEE090E1E))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xBB04060D),
                    border = BorderStroke(1.dp, gym.cyan.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = exercise.difficulty.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = gym.cyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = gym.gold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, gym.gold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = gym.gold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "+${exercise.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = gym.gold
                        )
                    }
                }
            }
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${exercise.sets} sets × ${exercise.reps}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${exercise.estimatedMinutes} min • ${exercise.calories} kcal • Rest ${exercise.restSeconds}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = gym.cyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, gym.cyan.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "START",
                    style = MaterialTheme.typography.labelLarge,
                    color = gym.cyan,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ExerciseSessionScreen(
    exercise: ExerciseItem,
    checkedSets: Set<Int>,
    restTimer: RestTimerState,
    onBack: () -> Unit,
    onToggleSet: (Int) -> Unit,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddSeconds: (Int) -> Unit,
    onComplete: () -> Unit
) {
    val gym = LocalGymColors.current
    val imageRes = if (exercise.visualType == ExerciseVisualType.CARDIO) {
        R.drawable.img_workout_cardio
    } else {
        R.drawable.img_workout_strength
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("exercise_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to workout categories",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = exercise.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = gym.cyan
                        )
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Hero Illustration
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, gym.cyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(170.dp)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = exercise.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC04060D)))
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = exercise.targetMuscles,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "+${exercise.xpReward} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = gym.gold
                            )
                        }
                    }
                }
            }

            // Metrics strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChip(Icons.Rounded.Bolt, "${exercise.sets} Sets", gym.cyan, Modifier.weight(1f))
                    MetricChip(Icons.Rounded.Schedule, "${exercise.estimatedMinutes} min", gym.purple, Modifier.weight(1f))
                    MetricChip(Icons.Rounded.Whatshot, "${exercise.calories} kcal", gym.streak, Modifier.weight(1f))
                }
            }

            // Instructions
            item {
                RpgCard(accentColor = gym.blue) {
                    Text(
                        text = "EXECUTION PROTOCOL",
                        style = MaterialTheme.typography.labelLarge,
                        color = gym.cyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    exercise.instructions.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "0${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = gym.purple
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Set Tracker Checkboxes
            item {
                RpgCard(accentColor = gym.emerald) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SET TRACKER",
                            style = MaterialTheme.typography.labelLarge,
                            color = gym.emerald
                        )
                        Text(
                            text = "${checkedSets.size} / ${exercise.sets} DONE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    (1..exercise.sets).forEach { setNum ->
                        val done = setNum in checkedSets
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (done) gym.emerald.copy(alpha = 0.14f) else gym.cardElevated)
                                .clickable { onToggleSet(setNum) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (done) "Set completed" else "Mark set complete",
                                    tint = if (done) gym.emerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Set $setNum",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = exercise.reps,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (done) gym.emerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (setNum < exercise.sets) Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // Built-in Rest Timer
            item {
                RestTimerCard(
                    timer = restTimer,
                    onStart = onStartTimer,
                    onPause = onPauseTimer,
                    onReset = onResetTimer,
                    onAddSeconds = onAddSeconds
                )
            }

            // Complete Workout Button
            item {
                GlowButton(
                    text = "${stringResource(id = R.string.action_complete_workout)} (+${exercise.xpReward} XP)",
                    onClick = onComplete,
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "complete_workout_button",
                    colors = listOf(gym.emerald, gym.cyan, gym.blue)
                )
            }
        }
    }
}

@Composable
private fun RestTimerCard(
    timer: RestTimerState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onAddSeconds: (Int) -> Unit
) {
    val gym = LocalGymColors.current
    val fraction = if (timer.totalSeconds > 0) {
        timer.remainingSeconds.toFloat() / timer.totalSeconds.toFloat()
    } else 0f
    val animProgress by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "rest_timer_ring"
    )
    val mins = timer.remainingSeconds / 60
    val secs = timer.remainingSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)

    RpgCard(accentColor = if (timer.isFinished) gym.emerald else gym.cyan) {
        Text(
            text = "REST TIMER",
            style = MaterialTheme.typography.labelLarge,
            color = if (timer.isFinished) gym.emerald else gym.cyan
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 8.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = gym.cardElevated,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(gym.cyan, gym.purple, gym.cyan)),
                        startAngle = -90f,
                        sweepAngle = 360f * animProgress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (timer.isFinished) "GO!" else formatted,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (timer.isFinished) gym.emerald else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (timer.isRunning) "ACTIVE" else "READY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlowButton(
                    text = if (timer.isRunning) "Pause" else "Start Rest",
                    onClick = if (timer.isRunning) onPause else onStart,
                    icon = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "rest_timer_toggle_button"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAddSeconds(15) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, gym.cardBorder)
                    ) {
                        Text("+15s", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, gym.cardBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset rest timer",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = gymColorSurface(),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun gymColorSurface(): Color = LocalGymColors.current.cardSurface
