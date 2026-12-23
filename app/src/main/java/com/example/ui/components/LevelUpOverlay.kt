package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LevelUpEvent
import com.example.ui.theme.LocalGymColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LevelUpOverlay(
    event: LevelUpEvent?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        if (event != null) {
            val gym = LocalGymColors.current
            val scaleAnim = remember { Animatable(0.6f) }
            val infinite = rememberInfiniteTransition(label = "level_up_pulse")
            val ringPulse by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "pulse_ring"
            )
            val orbitAngle by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "orbit"
            )

            LaunchedEffect(event) {
                scaleAnim.snapTo(0.55f)
                scaleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE804060D)),
                contentAlignment = Alignment.Center
            ) {
                // Expanding futuristic burst rings + orbiting sparkles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height * 0.44f)
                    val maxR = size.minDimension * 0.56f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(gym.cyan.copy(alpha = 0.25f), gym.purple.copy(alpha = 0.08f), Color.Transparent),
                            center = center,
                            radius = maxR
                        ),
                        radius = maxR,
                        center = center
                    )
                    drawCircle(
                        color = gym.cyan.copy(alpha = (1f - ringPulse) * 0.65f),
                        radius = 80f + ringPulse * maxR * 0.85f,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    val delayedPulse = (ringPulse + 0.5f) % 1f
                    drawCircle(
                        color = gym.purple.copy(alpha = (1f - delayedPulse) * 0.55f),
                        radius = 70f + delayedPulse * maxR * 0.78f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    repeat(12) { idx ->
                        val angle = ((idx * 30f + orbitAngle) * PI / 180.0)
                        val r = size.minDimension * (0.28f + (idx % 3) * 0.06f)
                        val px = center.x + (cos(angle) * r).toFloat()
                        val py = center.y + (sin(angle) * r).toFloat()
                        drawCircle(
                            color = if (idx % 2 == 0) gym.cyan else gym.gold,
                            radius = if (idx % 3 == 0) 5f else 3f,
                            center = Offset(px, py)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .scale(scaleAnim.value)
                        .background(
                            color = gym.cardSurface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(gym.cyan, gym.purple, gym.gold)),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.linearGradient(listOf(gym.cyan, gym.purple)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (event.rankChanged) Icons.Rounded.AutoAwesome else Icons.Rounded.Bolt,
                            contentDescription = "Level up emblem",
                            tint = Color(0xFF04060D),
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (event.rankChanged) "RANK ASCENDED!" else "LEVEL UP!",
                        style = MaterialTheme.typography.displaySmall,
                        color = gym.cyan,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "LV. ${event.previousLevel}  →  LV. ${event.newLevel}",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    RankBadge(rank = event.newRank)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (event.rankChanged) {
                            "New Rank Unlocked: ${event.newRank.title} — ${event.newRank.tagline}"
                        } else {
                            "+${event.xpGained} XP • ${event.reason}"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    GlowButton(
                        text = "Claim Power",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "level_up_dismiss_button",
                        colors = listOf(gym.cyan, gym.emerald, gym.purple)
                    )
                }
            }
        }
    }
}
