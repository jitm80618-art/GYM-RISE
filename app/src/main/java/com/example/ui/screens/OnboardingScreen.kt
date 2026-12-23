package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlowButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.LocalGymColors

@Composable
fun OnboardingScreen(
    initialUsername: String,
    initialAvatar: Int,
    onStart: (String, Int) -> Unit
) {
    val gym = LocalGymColors.current
    var username by rememberSaveable { mutableStateOf(initialUsername) }
    var selectedAvatar by rememberSaveable { mutableIntStateOf(initialAvatar) }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF04060D))) {
        Image(
            painter = painterResource(id = R.drawable.img_onboarding_hero),
            contentDescription = stringResource(id = R.string.desc_onboarding_hero),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x8804060D),
                        0.32f to Color(0x5504060D),
                        0.58f to Color(0xD804060D),
                        1.0f to Color(0xFA04060D)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = gym.cyan.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, gym.cyan.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "SYSTEM AWAKENING • LV. 1",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = gym.cyan,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "GYM RISE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 46.sp,
                        letterSpacing = 4.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Transform real workouts into unstoppable RPG power. Complete quests, stack XP, and ascend from Beginner to Legend.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Feature highlights strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeaturePill(Icons.Rounded.FitnessCenter, "9 Categories", gym.cyan, Modifier.weight(1f))
                    FeaturePill(Icons.Rounded.Bolt, "XP & Levels", gym.purple, Modifier.weight(1f))
                    FeaturePill(Icons.Rounded.EmojiEvents, "Daily Quests", gym.emerald, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Player identity card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xDD0B1124))
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(gym.cyan.copy(alpha = 0.6f), gym.purple.copy(alpha = 0.6f))),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CHOOSE YOUR AVATAR",
                        style = MaterialTheme.typography.labelLarge,
                        color = gym.cyan
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        (0..3).forEach { idx ->
                            val isSelected = selectedAvatar == idx
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedAvatar = idx }
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.5.dp, gym.cyan, CircleShape).padding(3.dp)
                                        } else {
                                            Modifier.padding(5.dp)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PlayerAvatar(
                                    avatarIndex = idx,
                                    size = if (isSelected) 54.dp else 48.dp,
                                    borderColor = if (isSelected) gym.cyan else Color(0xFF334155)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { if (it.length <= 20) username = it },
                        label = { Text("Player Callsign") },
                        placeholder = { Text("Shadow Hunter") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_username_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gym.cyan,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = gym.cyan,
                            unfocusedLabelColor = Color(0xFF94A3B8),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = gym.cyan
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    GlowButton(
                        text = stringResource(id = R.string.action_awaken),
                        onClick = { onStart(username, selectedAvatar) },
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "onboarding_start_button"
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun FeaturePill(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xBB0B1124))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1
        )
    }
}
