package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyQuestEntity
import com.example.ui.components.GlowButton
import com.example.ui.components.RpgCard
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.LocalGymColors
import com.example.viewmodel.GymRiseUiState

@Composable
fun QuestsScreen(
    state: GymRiseUiState,
    onAdvanceQuest: (String, Boolean) -> Unit,
    onOpenAiCoach: () -> Unit
) {
    val gym = LocalGymColors.current
    val doneCount = state.quests.count { it.isCompleted }
    val totalCount = state.quests.size.coerceAtLeast(1)
    val totalXpAvailable = state.quests.sumOf { it.xpReward }
    val earnedToday = state.quests.filter { it.isCompleted }.sumOf { it.xpReward }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "DAILY SYSTEM QUESTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = gym.cyan
                    )
                    Text(
                        text = "Complete Your Trials",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Daily summary card
            item {
                RpgCard(accentColor = gym.cyan, cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$doneCount / ${state.quests.size} CLEARED",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (doneCount == state.quests.size && state.quests.isNotEmpty()) gym.emerald else gym.cyan
                            )
                            Text(
                                text = "$earnedToday / $totalXpAvailable Daily XP Claimed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = gym.purple.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, gym.purple.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "RESETS DAILY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = gym.purple,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    XpProgressBar(
                        progress = doneCount.toFloat() / totalCount.toFloat(),
                        height = 10.dp,
                        startColor = gym.emerald,
                        endColor = gym.cyan
                    )
                }
            }

            items(state.quests, key = { it.id }) { quest ->
                QuestDetailCard(
                    quest = quest,
                    onIncrement = { onAdvanceQuest(quest.id, false) },
                    onCompleteNow = { onAdvanceQuest(quest.id, true) }
                )
            }

            // Ask AI Coach CTA
            item {
                Spacer(modifier = Modifier.height(4.dp))
                GlowButton(
                    text = "Need a Routine? Open AI Coach",
                    onClick = onOpenAiCoach,
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.fillMaxWidth(),
                    colors = listOf(gym.purple, gym.blue, gym.cyan)
                )
            }
        }
    }
}

@Composable
private fun QuestDetailCard(
    quest: DailyQuestEntity,
    onIncrement: () -> Unit,
    onCompleteNow: () -> Unit
) {
    val gym = LocalGymColors.current
    val progress = if (quest.targetValue > 0) {
        quest.currentValue.toFloat() / quest.targetValue.toFloat()
    } else 0f
    val icon = questIconFor(quest.iconKey)
    val accent = if (quest.isCompleted) gym.emerald else gym.cyan

    RpgCard(
        accentColor = accent,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth().testTag("quest_card_${quest.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            if (quest.isCompleted) listOf(gym.emerald.copy(alpha = 0.25f), gym.cyan.copy(alpha = 0.15f))
                            else listOf(gym.cyan.copy(alpha = 0.22f), gym.purple.copy(alpha = 0.18f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (quest.isCompleted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = quest.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (quest.isCompleted) gym.emerald.copy(alpha = 0.18f) else gym.gold.copy(alpha = 0.18f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (quest.isCompleted) gym.emerald else gym.gold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (quest.isCompleted) "DONE" else "+${quest.xpReward} XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (quest.isCompleted) gym.emerald else gym.gold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Progress",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${quest.currentValue} / ${quest.targetValue} ${quest.unit}",
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        XpProgressBar(
            progress = progress,
            height = 8.dp,
            startColor = if (quest.isCompleted) gym.emerald else gym.cyan,
            endColor = if (quest.isCompleted) gym.cyan else gym.purple
        )

        if (!quest.isCompleted) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (quest.targetValue > quest.incrementStep) {
                    OutlinedButton(
                        onClick = onIncrement,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quest_inc_${quest.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, gym.cyan.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = gym.cyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${quest.incrementStep} ${quest.unit}",
                            style = MaterialTheme.typography.labelMedium,
                            color = gym.cyan
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(gym.cyan, gym.purple)))
                        .clickable(onClick = onCompleteNow)
                        .testTag("quest_complete_${quest.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "COMPLETE",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF04060D)
                    )
                }
            }
        }
    }
}

private fun questIconFor(iconKey: String): ImageVector = when (iconKey) {
    "pushups" -> Icons.Rounded.FitnessCenter
    "squats" -> Icons.Rounded.SportsMartialArts
    "timer" -> Icons.Rounded.Schedule
    "run" -> Icons.Rounded.DirectionsRun
    "water" -> Icons.Rounded.LocalDrink
    else -> Icons.Rounded.Bolt
}
