package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerRank
import com.example.ui.components.GlowButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RankBadge
import com.example.ui.components.RankColor
import com.example.ui.components.RpgCard
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.LocalGymColors
import com.example.viewmodel.GymRiseUiState

@Composable
fun ProfileScreen(
    state: GymRiseUiState,
    onUpdateIdentity: (String, Int) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onOpenAiCoach: () -> Unit
) {
    val gym = LocalGymColors.current
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Player Hero Card
            item {
                RpgCard(accentColor = gym.cyan, cornerRadius = 24.dp, contentPadding = PaddingValues(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatar(
                            avatarIndex = state.profile.avatarIndex,
                            size = 76.dp,
                            borderColor = gym.cyan
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.profile.username,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            RankBadge(rank = state.levelInfo.rank)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = gym.streak,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${state.profile.streakDays}d Streak • Best ${state.profile.bestStreakDays}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gym.streak
                                )
                            }
                        }
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("profile_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = gym.cyan
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LEVEL ${state.levelInfo.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = gym.cyan
                        )
                        Text(
                            text = "${state.levelInfo.totalXp} Total XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    XpProgressBar(progress = state.levelInfo.progressFraction, height = 10.dp)
                }
            }

            // Rank Ladder
            item {
                RpgCard(accentColor = gym.purple) {
                    Text(
                        text = "RANK ASCENSION LADDER",
                        style = MaterialTheme.typography.labelLarge,
                        color = gym.purple
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PlayerRank.entries.forEach { rank ->
                        val unlocked = state.levelInfo.level >= rank.minLevel
                        val isCurrent = state.levelInfo.rank == rank
                        val color = RankColor(rank)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isCurrent) color.copy(alpha = 0.16f) else Color.Transparent
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) color else gym.cardBorder)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${rank.badgeCode} • ${rank.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = rank.tagline,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "LV. ${rank.minLevel}+",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (unlocked) color else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // AI Coach button
            item {
                GlowButton(
                    text = stringResource(id = R.string.action_open_ai_coach),
                    onClick = onOpenAiCoach,
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.fillMaxWidth(),
                    colors = listOf(gym.purple, gym.blue, gym.cyan)
                )
            }

            // Settings Card
            item {
                RpgCard {
                    Text(
                        text = "SETTINGS",
                        style = MaterialTheme.typography.labelLarge,
                        color = gym.cyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Dark Mode Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = gym.cyan)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(id = R.string.label_dark_theme),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Obsidian & neon navy theme",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.profile.darkThemeEnabled,
                            onCheckedChange = onToggleDarkTheme,
                            modifier = Modifier.testTag("settings_dark_theme_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF04060D), checkedTrackColor = gym.cyan)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Notifications Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = gym.purple)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(id = R.string.label_notifications),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Track daily quest reminder preference",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.profile.notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            modifier = Modifier.testTag("settings_notifications_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF04060D), checkedTrackColor = gym.purple)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_reset_progress_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, gym.danger.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = gym.danger, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.label_reset_progress).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = gym.danger
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = state.profile.username,
            initialAvatar = state.profile.avatarIndex,
            onDismiss = { showEditDialog = false },
            onSave = { name, avatar ->
                onUpdateIdentity(name, avatar)
                showEditDialog = false
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Progress?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This clears all workout history, quests, measurements, photos, XP, and achievements back to Level 1.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("RESET", color = gym.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("CANCEL") }
            }
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialAvatar: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    val gym = LocalGymColors.current
    var name by rememberSaveable { mutableStateOf(initialName) }
    var avatar by rememberSaveable { mutableIntStateOf(initialAvatar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Player Profile", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    (0..3).forEach { idx ->
                        val selected = idx == avatar
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .clickable { avatar = idx }
                                .then(
                                    if (selected) Modifier.border(2.dp, gym.cyan, CircleShape).padding(3.dp)
                                    else Modifier.padding(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            PlayerAvatar(avatarIndex = idx, size = 46.dp, borderColor = if (selected) gym.cyan else gym.cardBorder)
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, avatar) }) { Text("SAVE") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        }
    )
}
