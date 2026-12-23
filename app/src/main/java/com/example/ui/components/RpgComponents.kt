package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerRank
import com.example.ui.theme.LocalGymColors

@Composable
fun RpgBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val gym = LocalGymColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(gym.bgTop, gym.bgBottom, gym.bgBottom)
                )
            )
            .drawBehind {
                if (gym.isDark) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(gym.purple.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.08f),
                            radius = size.width * 0.72f
                        ),
                        radius = size.width * 0.72f,
                        center = Offset(size.width * 0.9f, size.height * 0.08f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(gym.cyan.copy(alpha = 0.11f), Color.Transparent),
                            center = Offset(size.width * 0.1f, size.height * 0.38f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.1f, size.height * 0.38f)
                    )
                }
            }
    ) {
        content()
    }
}

@Composable
fun RpgCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val gym = LocalGymColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (accentColor != null) {
        Brush.linearGradient(
            listOf(accentColor.copy(alpha = 0.65f), gym.cardBorder.copy(alpha = 0.55f))
        )
    } else {
        Brush.linearGradient(
            listOf(gym.cardBorder.copy(alpha = 0.85f), gym.cardBorder.copy(alpha = 0.3f))
        )
    }

    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .then(clickableModifier),
        shape = shape,
        color = gym.cardSurface.copy(alpha = if (gym.isDark) 0.86f else 1f),
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
    colors: List<Color>? = null
) {
    val gym = LocalGymColors.current
    val gradient = colors ?: listOf(gym.cyan, gym.blue, gym.purple)
    val shape = RoundedCornerShape(16.dp)
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = tagged
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(gradient)
                } else {
                    Brush.horizontalGradient(listOf(gym.cardElevated, gym.cardBorder))
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color(0xFF04060D) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = if (enabled) Color(0xFF04060D) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun XpProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    startColor: Color? = null,
    endColor: Color? = null
) {
    val gym = LocalGymColors.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "xp_progress"
    )
    val infinite = rememberInfiniteTransition(label = "xp_shimmer")
    val shimmer by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "xp_shimmer_pos"
    )
    val c1 = startColor ?: gym.cyan
    val c2 = endColor ?: gym.purple

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(gym.cardElevated)
            .border(0.5.dp, gym.cardBorder.copy(alpha = 0.6f), CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillWidth = size.width * animated
            if (fillWidth > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(c1, c2), startX = 0f, endX = size.width),
                    size = Size(fillWidth, size.height)
                )
                val sheenCenter = size.width * shimmer
                if (sheenCenter in -20f..(fillWidth + 20f)) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.35f), Color.Transparent),
                            startX = sheenCenter - 40f,
                            endX = sheenCenter + 40f
                        ),
                        size = Size(fillWidth, size.height)
                    )
                }
            }
        }
    }
}

@Composable
fun LevelArc(
    level: Int,
    progress: Float,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 92.dp
) {
    val gym = LocalGymColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "level_arc"
    )
    Box(
        modifier = modifier.size(sizeDp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = gym.cardElevated,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(gym.cyan, gym.blue, gym.purple, gym.cyan)
                ),
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LVL",
                style = MaterialTheme.typography.labelSmall,
                color = gym.cyan
            )
            Text(
                text = level.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun RankColor(rank: PlayerRank): Color {
    val gym = LocalGymColors.current
    return when (rank) {
        PlayerRank.BEGINNER -> gym.cyan
        PlayerRank.WARRIOR -> gym.blue
        PlayerRank.ELITE -> gym.purple
        PlayerRank.MASTER -> gym.streak
        PlayerRank.LEGEND -> gym.gold
    }
}

@Composable
fun RankBadge(
    rank: PlayerRank,
    modifier: Modifier = Modifier
) {
    val color = RankColor(rank)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rank.badgeCode,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = rank.title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun PlayerAvatar(
    avatarIndex: Int,
    size: Dp = 48.dp,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val gym = LocalGymColors.current
    val ring = borderColor ?: gym.cyan
    val shape = CircleShape

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(2.dp, ring, shape),
        contentAlignment = Alignment.Center
    ) {
        when (avatarIndex % 4) {
            0 -> Image(
                painter = painterResource(id = R.drawable.img_avatar_hunter),
                contentDescription = "Player avatar portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            1 -> AvatarEmblem(
                colors = listOf(gym.purple, gym.blue),
                icon = Icons.Rounded.Bolt,
                iconTint = Color.White,
                size = size
            )
            2 -> AvatarEmblem(
                colors = listOf(gym.streak, gym.purple),
                icon = Icons.Rounded.LocalFireDepartment,
                iconTint = Color.White,
                size = size
            )
            else -> AvatarEmblem(
                colors = listOf(gym.cyan, gym.emerald),
                icon = Icons.Rounded.Shield,
                iconTint = Color(0xFF04060D),
                size = size
            )
        }
    }
}

@Composable
private fun AvatarEmblem(
    colors: List<Color>,
    icon: ImageVector,
    iconTint: Color,
    size: Dp
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Stylized player avatar",
            tint = iconTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    RpgCard(
        modifier = modifier,
        accentColor = accent,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val gym = LocalGymColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(gym.cyan, gym.purple)))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = gym.cyan
                )
            }
        }
    }
}
