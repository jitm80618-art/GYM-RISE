package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyQuestEntity
import com.example.ui.components.GlowButton
import com.example.ui.components.LevelArc
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RankBadge
import com.example.ui.components.RpgCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.LocalGymColors
import com.example.viewmodel.DayActivityPoint
import com.example.viewmodel.GymRiseUiState

@Composable
fun DashboardScreen(
    state: GymRiseUiState,
    onNavigateWorkouts: () -> Unit,
    onNavigateQuests: () -> Unit,
    onOpenAiCoach: () -> Unit,
    onAdvanceQuest: (String) -> Unit
) {
    val gym = LocalGymColors.current
    val completedQuests = state.quests.count { it.isCompleted }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        PlayerAvatar(
                            avatarIndex = state.profile.avatarIndex,
                            size = 50.dp,
                            borderColor = gym.cyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "WELCOME BACK",
                                style = MaterialTheme.typography.labelSmall,
                                color = gym.cyan
                            )
                            Text(
                                text = state.profile.username,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Streak Badge
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = gym.streak.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, gym.streak.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Workout streak",
                                tint = gym.streak,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.profile.streakDays}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = gym.streak
                            )
                        }
                    }
                }
            }

            // Hero RPG Level & XP Card
            item {
                RpgCard(
                    accentColor = gym.cyan,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelArc(
                            level = state.levelInfo.level,
                            progress = state.levelInfo.progressFraction,
                            sizeDp = 96.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            RankBadge(rank = state.levelInfo.rank)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${state.levelInfo.totalXp} Total XP",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = state.levelInfo.nextRank?.let {
                                    "Next rank: ${it.title} at LV. ${it.minLevel}"
                                } ?: "Max rank achieved — Legend",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LEVEL ${state.levelInfo.level} PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = gym.cyan
                        )
                        Text(
                            text = "${state.levelInfo.xpIntoCurrentLevel} / ${state.levelInfo.xpRequiredForNextLevel} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    XpProgressBar(progress = state.levelInfo.progressFraction, height = 11.dp)
                }
            }

            // Core Stats Trio
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Workouts",
                        value = "${state.profile.totalWorkouts}",
                        icon = Icons.Rounded.FitnessCenter,
                        accent = gym.cyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Calories",
                        value = "${state.profile.totalCalories}",
                        icon = Icons.Rounded.Whatshot,
                        accent = gym.streak,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Minutes",
                        value = "${state.profile.totalMinutes}",
                        icon = Icons.Rounded.Schedule,
                        accent = gym.purple,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Action Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = gym.cardSurface,
                    border = BorderStroke(1.dp, gym.purple.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(146.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onNavigateWorkouts)
                        .testTag("dashboard_start_workout_banner")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_workout_strength),
                            contentDescription = "Start strength training",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xEE04060D), Color(0xAA080D1C), Color(0x4404060D))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "DAILY RAID",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = gym.cyan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Enter Training Arena",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "9 muscle groups • Live rest timer • Stack XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "START NOW",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = gym.cyan
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = gym.cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // AI Fitness Coach CTA Card
            item {
                RpgCard(
                    accentColor = gym.purple,
                    onClick = onOpenAiCoach,
                    modifier = Modifier.fillMaxWidth().testTag("dashboard_ai_coach_card"),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(gym.purple, gym.blue))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "AI Fitness Coach",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI Fitness Coach",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = gym.gold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "PREVIEW",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = gym.gold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Plans, routines, recovery & motivation (Sample Preview)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = gym.purple
                        )
                    }
                }
            }

            // Weekly Progress Chart
            item {
                WeeklyXpChartCard(points = state.weeklyActivity)
            }

            // Daily Missions Preview
            item {
                SectionHeader(
                    title = "Daily Missions ($completedQuests/${state.quests.size})",
                    actionLabel = "View All",
                    onAction = onNavigateQuests
                )
            }

            val previewQuests = state.quests.take(3)
            items(previewQuests.size) { idx ->
                val quest = previewQuests[idx]
                MiniQuestRow(
                    quest = quest,
                    onTapProgress = { onAdvanceQuest(quest.id) }
                )
            }

            item {
                GlowButton(
                    text = "Open All Daily Quests",
                    onClick = onNavigateQuests,
                    icon = Icons.Rounded.Bolt,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "dashboard_all_quests_button"
                )
            }
        }
    }
}

@Composable
private fun WeeklyXpChartCard(points: List<DayActivityPoint>) {
    val gym = LocalGymColors.current
    val maxXp = (points.maxOfOrNull { it.xp } ?: 0).coerceAtLeast(100)
    val totalWeeklyXp = points.sumOf { it.xp }

    RpgCard(accentColor = gym.blue) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "WEEKLY PROGRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = gym.cyan
                )
                Text(
                    text = "$totalWeeklyXp XP earned",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${points.sumOf { it.workouts }} sessions",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (points.isEmpty()) {
            Text(
                text = "Complete your first workout to ignite the weekly energy graph.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val count = points.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.48f).coerceAtMost(36.dp.toPx())
                val chartHeight = size.height - 6.dp.toPx()

                points.forEachIndexed { i, point ->
                    val centerX = slotWidth * i + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    // Background track bar
                    drawRoundRect(
                        color = gym.cardElevated,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    val ratio = if (point.xp == 0) 0.06f else (point.xp.toFloat() / maxXp.toFloat()).coerceIn(0.1f, 1f)
                    val barH = chartHeight * ratio
                    val top = chartHeight - barH
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (point.xp > 0) listOf(gym.cyan, gym.purple) else listOf(gym.cardBorder, gym.cardElevated),
                            startY = top,
                            endY = chartHeight
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { point ->
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (point.xp > 0) gym.cyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniQuestRow(
    quest: DailyQuestEntity,
    onTapProgress: () -> Unit
) {
    val gym = LocalGymColors.current
    val progress = if (quest.targetValue > 0) {
        quest.currentValue.toFloat() / quest.targetValue.toFloat()
    } else 0f

    RpgCard(
        accentColor = if (quest.isCompleted) gym.emerald else null,
        onClick = if (quest.isCompleted) null else onTapProgress,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (quest.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                contentDescription = null,
                tint = if (quest.isCompleted) gym.emerald else gym.cyan,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                XpProgressBar(
                    progress = progress,
                    height = 6.dp,
                    startColor = if (quest.isCompleted) gym.emerald else gym.cyan,
                    endColor = if (quest.isCompleted) gym.cyan else gym.purple
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.heightIn(min = 40.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "+${quest.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (quest.isCompleted) gym.emerald else gym.gold
                )
                Text(
                    text = "${quest.currentValue}/${quest.targetValue}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
