package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AchievementEntity
import com.example.data.BodyMeasurementEntity
import com.example.data.LeaderboardEntryEntity
import com.example.ui.components.GlowButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RpgCard
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.LocalGymColors
import com.example.viewmodel.GymRiseUiState
import java.io.File
import java.util.Locale

@Composable
fun ProgressScreen(
    state: GymRiseUiState,
    onLogMeasurement: (Double, Double, Double, Double, Double, String) -> Unit,
    onPickPhoto: (Uri, Boolean) -> Unit
) {
    val gym = LocalGymColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    val beforePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPickPhoto(uri, true) }

    val afterPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPickPhoto(uri, false) }

    val tabs = listOf("Body Stats", "Photos", "Badges", "Rankings")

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
                        text = "EVOLUTION TRACKER",
                        style = MaterialTheme.typography.labelSmall,
                        color = gym.cyan
                    )
                    Text(
                        text = "Your Transformation",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Segmented sub-tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = idx == selectedTab
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedTab = idx }
                                .testTag("progress_tab_${label.lowercase().replace(" ", "_")}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) gym.cyan.copy(alpha = 0.2f) else gym.cardSurface,
                            border = BorderStroke(1.dp, if (active) gym.cyan else gym.cardBorder)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) gym.cyan else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        BodyStatsOverviewCard(
                            weightKg = state.profile.weightKg,
                            heightCm = state.profile.heightCm,
                            chestCm = state.profile.chestCm,
                            waistCm = state.profile.waistCm,
                            armsCm = state.profile.armsCm,
                            onAddClick = { showAddDialog = true }
                        )
                    }
                    item {
                        WeightChartCard(
                            measurements = state.measurements,
                            currentWeightKg = state.profile.weightKg
                        )
                    }
                    item {
                        Text(
                            text = "CHECK-IN HISTORY",
                            style = MaterialTheme.typography.labelLarge,
                            color = gym.cyan
                        )
                    }
                    if (state.measurements.isEmpty()) {
                        item {
                            RpgCard {
                                Text(
                                    text = "No check-ins logged yet. Tap 'Log Check-in' above to start your body transformation graph and earn +25 XP!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(state.measurements, key = { it.id }) { m ->
                            MeasurementHistoryRow(m)
                        }
                    }
                }

                1 -> {
                    item {
                        TransformationPhotosCard(
                            beforePath = state.profile.beforePhotoPath,
                            afterPath = state.profile.afterPhotoPath,
                            onSelectBefore = {
                                beforePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onSelectAfter = {
                                afterPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                    }
                }

                2 -> {
                    val unlocked = state.achievements.count { it.isUnlocked }
                    item {
                        RpgCard(accentColor = gym.gold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "ACHIEVEMENTS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gym.gold
                                    )
                                    Text(
                                        text = "$unlocked / ${state.achievements.size} Unlocked",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = gym.gold,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    items(state.achievements, key = { it.id }) { ach ->
                        AchievementCard(ach)
                    }
                }

                3 -> {
                    item {
                        LeaderboardSection(entries = state.leaderboard)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMeasurementDialog(
            initialWeight = state.profile.weightKg,
            initialHeight = state.profile.heightCm,
            initialChest = state.profile.chestCm,
            initialWaist = state.profile.waistCm,
            initialArms = state.profile.armsCm,
            onDismiss = { showAddDialog = false },
            onSave = { w, h, c, wa, a, note ->
                onLogMeasurement(w, h, c, wa, a, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun BodyStatsOverviewCard(
    weightKg: Double,
    heightCm: Double,
    chestCm: Double,
    waistCm: Double,
    armsCm: Double,
    onAddClick: () -> Unit
) {
    val gym = LocalGymColors.current
    val heightM = (heightCm / 100.0).coerceAtLeast(1.0)
    val bmi = weightKg / (heightM * heightM)

    RpgCard(accentColor = gym.cyan, cornerRadius = 22.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CURRENT WEIGHT", style = MaterialTheme.typography.labelSmall, color = gym.cyan)
                Text(
                    text = String.format(Locale.US, "%.1f kg", weightKg),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("BMI INDEX", style = MaterialTheme.typography.labelSmall, color = gym.purple)
                Text(
                    text = String.format(Locale.US, "%.1f", bmi),
                    style = MaterialTheme.typography.headlineMedium,
                    color = gym.purple
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MeasurePill("Height", "${heightCm.toInt()} cm", Modifier.weight(1f))
            MeasurePill("Chest", "${chestCm.toInt()} cm", Modifier.weight(1f))
            MeasurePill("Waist", "${waistCm.toInt()} cm", Modifier.weight(1f))
            MeasurePill("Arms", "${armsCm.toInt()} cm", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(14.dp))
        GlowButton(
            text = "Log Check-in (+25 XP)",
            onClick = onAddClick,
            icon = Icons.Rounded.Add,
            modifier = Modifier.fillMaxWidth(),
            testTag = "log_measurement_button"
        )
    }
}

@Composable
private fun MeasurePill(label: String, value: String, modifier: Modifier = Modifier) {
    val gym = LocalGymColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(gym.cardElevated)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeightChartCard(
    measurements: List<BodyMeasurementEntity>,
    currentWeightKg: Double
) {
    val gym = LocalGymColors.current
    val ordered = measurements.reversed().takeLast(8)

    RpgCard(accentColor = gym.blue) {
        Text("WEIGHT TREND", style = MaterialTheme.typography.labelLarge, color = gym.cyan)
        Spacer(modifier = Modifier.height(12.dp))

        if (ordered.size < 2) {
            Text(
                text = "Current: ${String.format(Locale.US, "%.1f kg", currentWeightKg)}. Add at least 2 check-ins to plot your transformation line chart.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val minW = ordered.minOf { it.weightKg } - 1.5
            val maxW = ordered.maxOf { it.weightKg } + 1.5
            val range = (maxW - minW).coerceAtLeast(1.0)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val path = Path()
                val stepX = size.width / (ordered.size - 1).coerceAtLeast(1)
                val pts = ordered.mapIndexed { i, m ->
                    val x = stepX * i
                    val norm = ((m.weightKg - minW) / range).toFloat()
                    val y = size.height - norm * (size.height - 20f) - 10f
                    Offset(x, y)
                }
                pts.forEachIndexed { idx, p ->
                    if (idx == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(gym.cyan, gym.purple)),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                pts.forEach { p ->
                    drawCircle(color = gym.cyan, radius = 5.dp.toPx(), center = p)
                    drawCircle(color = gym.cardSurface, radius = 2.5.dp.toPx(), center = p)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = ordered.first().dateKey.takeLast(5),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Range: ${String.format(Locale.US, "%.1f", minW + 1.5)}–${String.format(Locale.US, "%.1f", maxW - 1.5)} kg",
                    style = MaterialTheme.typography.labelSmall,
                    color = gym.cyan
                )
                Text(
                    text = ordered.last().dateKey.takeLast(5),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MeasurementHistoryRow(m: BodyMeasurementEntity) {
    val gym = LocalGymColors.current
    RpgCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = String.format(Locale.US, "%.1f kg", m.weightKg),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Chest ${m.chestCm.toInt()} • Waist ${m.waistCm.toInt()} • Arms ${m.armsCm.toInt()} cm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (m.note.isNotBlank()) {
                    Text(
                        text = m.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = gym.cyan
                    )
                }
            }
            Text(
                text = m.dateKey,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransformationPhotosCard(
    beforePath: String?,
    afterPath: String?,
    onSelectBefore: () -> Unit,
    onSelectAfter: () -> Unit
) {
    val gym = LocalGymColors.current
    RpgCard(accentColor = gym.purple, cornerRadius = 22.dp) {
        Text("BEFORE & AFTER PHOTOS", style = MaterialTheme.typography.labelLarge, color = gym.cyan)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Stored privately on your device using Android Photo Picker.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PhotoSlot(
                label = "BEFORE",
                path = beforePath,
                accent = gym.blue,
                onClick = onSelectBefore,
                modifier = Modifier.weight(1f).testTag("photo_before_slot")
            )
            PhotoSlot(
                label = "AFTER",
                path = afterPath,
                accent = gym.emerald,
                onClick = onSelectAfter,
                modifier = Modifier.weight(1f).testTag("photo_after_slot")
            )
        }
    }
}

@Composable
private fun PhotoSlot(
    label: String,
    path: String?,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gym = LocalGymColors.current
    val file = path?.let { File(it) }?.takeIf { it.exists() }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = gym.cardElevated,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
        ) {
            if (file != null) {
                AsyncImage(
                    model = file,
                    contentDescription = "$label transformation photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Select $label photo",
                        tint = accent,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap to Add",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = accent)
    }
}

@Composable
private fun AchievementCard(ach: AchievementEntity) {
    val gym = LocalGymColors.current
    val progress = if (ach.targetCount > 0) ach.currentCount.toFloat() / ach.targetCount.toFloat() else 0f
    val accent = if (ach.isUnlocked) gym.gold else gym.cardBorder
    val icon: ImageVector = when (ach.iconKey) {
        "flame" -> Icons.Rounded.LocalFireDepartment
        "shield" -> Icons.Rounded.Shield
        "dumbbell" -> Icons.Rounded.FitnessCenter
        "sparkles" -> Icons.Rounded.AutoAwesome
        "crown" -> Icons.Rounded.WorkspacePremium
        else -> Icons.Rounded.Bolt
    }

    RpgCard(accentColor = if (ach.isUnlocked) gym.gold else null, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (ach.isUnlocked) Brush.linearGradient(listOf(gym.gold, gym.streak))
                        else Brush.linearGradient(listOf(gym.cardElevated, gym.cardBorder))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (ach.isUnlocked) icon else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (ach.isUnlocked) Color(0xFF04060D) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ach.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (ach.isUnlocked) gym.gold else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = ach.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                XpProgressBar(
                    progress = progress,
                    height = 6.dp,
                    startColor = if (ach.isUnlocked) gym.gold else gym.cyan,
                    endColor = if (ach.isUnlocked) gym.streak else gym.purple
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (ach.isUnlocked) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = gym.emerald, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = "+${ach.xpBonus}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (ach.isUnlocked) gym.emerald else accent
                )
                Text(
                    text = "${ach.currentCount}/${ach.targetCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LeaderboardSection(entries: List<LeaderboardEntryEntity>) {
    val gym = LocalGymColors.current
    var mode by rememberSaveable { mutableIntStateOf(2) } // 0=Daily, 1=Weekly, 2=Global
    val modes = listOf("Daily", "Weekly", "Global")

    val sorted = entries.sortedByDescending {
        when (mode) {
            0 -> it.dailyXp
            1 -> it.weeklyXp
            else -> it.globalXp
        }
    }
    val topXp = sorted.firstOrNull()?.let {
        when (mode) {
            0 -> it.dailyXp
            1 -> it.weeklyXp
            else -> it.globalXp
        }
    }?.coerceAtLeast(1) ?: 1

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RpgCard(accentColor = gym.purple) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.local_league_badge).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = gym.purple
                    )
                    Text(
                        text = "Rival XP Rankings",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = gym.cyan.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "OFFLINE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = gym.cyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modes.forEachIndexed { idx, label ->
                    val active = mode == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { mode = idx },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) gym.purple.copy(alpha = 0.25f) else gym.cardElevated,
                        border = BorderStroke(1.dp, if (active) gym.purple else gym.cardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) gym.cyan else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        sorted.forEachIndexed { index, entry ->
            val xp = when (mode) {
                0 -> entry.dailyXp
                1 -> entry.weeklyXp
                else -> entry.globalXp
            }
            val pos = index + 1
            val posColor = when (pos) {
                1 -> gym.gold
                2 -> Color(0xFFCBD5E1)
                3 -> gym.streak
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            RpgCard(
                accentColor = if (entry.isCurrentUser) gym.cyan else null,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#$pos",
                        style = MaterialTheme.typography.titleLarge,
                        color = posColor,
                        modifier = Modifier.width(38.dp)
                    )
                    PlayerAvatar(
                        avatarIndex = entry.avatarIndex,
                        size = 40.dp,
                        borderColor = if (entry.isCurrentUser) gym.cyan else posColor
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (entry.isCurrentUser) "${entry.playerName} (You)" else entry.playerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (entry.isCurrentUser) gym.cyan else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Lv. ${entry.level} • ${entry.rankTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        XpProgressBar(
                            progress = xp.toFloat() / topXp.toFloat(),
                            height = 5.dp,
                            startColor = if (entry.isCurrentUser) gym.cyan else gym.blue,
                            endColor = if (entry.isCurrentUser) gym.emerald else gym.purple
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "$xp XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (entry.isCurrentUser) gym.cyan else gym.gold
                    )
                }
            }
        }
    }
}

@Composable
private fun AddMeasurementDialog(
    initialWeight: Double,
    initialHeight: Double,
    initialChest: Double,
    initialWaist: Double,
    initialArms: Double,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Double, Double, Double, String) -> Unit
) {
    var weight by rememberSaveable { mutableStateOf(initialWeight.toString()) }
    var height by rememberSaveable { mutableStateOf(initialHeight.toString()) }
    var chest by rememberSaveable { mutableStateOf(initialChest.toString()) }
    var waist by rememberSaveable { mutableStateOf(initialWaist.toString()) }
    var arms by rememberSaveable { mutableStateOf(initialArms.toString()) }
    var note by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Check-in", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField("Weight (kg)", weight, { weight = it }, Modifier.weight(1f))
                    NumericField("Height (cm)", height, { height = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField("Chest (cm)", chest, { chest = it }, Modifier.weight(1f))
                    NumericField("Waist (cm)", waist, { waist = it }, Modifier.weight(1f))
                }
                NumericField("Arms (cm)", arms, { arms = it }, Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        weight.toDoubleOrNull() ?: initialWeight,
                        height.toDoubleOrNull() ?: initialHeight,
                        chest.toDoubleOrNull() ?: initialChest,
                        waist.toDoubleOrNull() ?: initialWaist,
                        arms.toDoubleOrNull() ?: initialArms,
                        note
                    )
                },
                modifier = Modifier.testTag("save_measurement_confirm")
            ) { Text("SAVE") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        }
    )
}

@Composable
private fun NumericField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}
