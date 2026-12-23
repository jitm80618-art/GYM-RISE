package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LevelUpOverlay
import com.example.ui.components.RpgBackdrop
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.GymRiseTheme
import com.example.ui.theme.LocalGymColors
import com.example.viewmodel.GymRiseViewModel

enum class GymTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    WORKOUT("workout", "Workout", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    QUESTS("quests", "Quests", Icons.Rounded.AssignmentTurnedIn, Icons.Outlined.AssignmentTurnedIn),
    PROGRESS("progress", "Progress", Icons.Rounded.Leaderboard, Icons.Outlined.Leaderboard),
    PROFILE("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun GymRiseApp(viewModel: GymRiseViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(GymTab.HOME) }
    var showAiCoach by rememberSaveable { mutableStateOf(false) }

    GymRiseTheme(darkTheme = state.profile.darkThemeEnabled) {
        val gym = LocalGymColors.current

        if (!state.isReady) {
            RpgBackdrop {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = gym.cyan)
                }
            }
            return@GymRiseTheme
        }

        if (!state.profile.onboardingCompleted) {
            OnboardingScreen(
                initialUsername = state.profile.username,
                initialAvatar = state.profile.avatarIndex,
                onStart = { name, avatar -> viewModel.completeOnboarding(name, avatar) }
            )
            return@GymRiseTheme
        }

        RpgBackdrop {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                val useRail = maxWidth >= 840.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail && !showAiCoach) {
                        NavigationRail(
                            containerColor = gym.cardSurface.copy(alpha = 0.94f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            GymTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = gym.cyan,
                                        selectedTextColor = gym.cyan,
                                        indicatorColor = gym.cyan.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${tab.route}")
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (showAiCoach) {
                            AiCoachScreen(
                                aiState = aiState,
                                onSendPrompt = { viewModel.sendAiMessage(it) },
                                onBack = { showAiCoach = false }
                            )
                        } else {
                            when (currentTab) {
                                GymTab.HOME -> DashboardScreen(
                                    state = state,
                                    onNavigateWorkouts = { currentTab = GymTab.WORKOUT },
                                    onNavigateQuests = { currentTab = GymTab.QUESTS },
                                    onOpenAiCoach = { showAiCoach = true },
                                    onAdvanceQuest = { viewModel.advanceQuest(it, completeNow = false) }
                                )

                                GymTab.WORKOUT -> WorkoutScreen(
                                    state = state,
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onOpenExercise = { viewModel.openExercise(it) },
                                    onCloseExercise = { viewModel.closeExercise() },
                                    onToggleSet = { viewModel.toggleSetChecked(it) },
                                    onStartTimer = { viewModel.startRestTimer() },
                                    onPauseTimer = { viewModel.pauseRestTimer() },
                                    onResetTimer = { viewModel.resetRestTimer() },
                                    onAddTimerSeconds = { viewModel.addRestSeconds(it) },
                                    onCompleteExercise = { viewModel.completeActiveExercise() }
                                )

                                GymTab.QUESTS -> QuestsScreen(
                                    state = state,
                                    onAdvanceQuest = { id, doneNow -> viewModel.advanceQuest(id, doneNow) },
                                    onOpenAiCoach = { showAiCoach = true }
                                )

                                GymTab.PROGRESS -> ProgressScreen(
                                    state = state,
                                    onLogMeasurement = { w, h, c, wa, a, note ->
                                        viewModel.logMeasurement(w, h, c, wa, a, note)
                                    },
                                    onPickPhoto = { uri, isBefore ->
                                        viewModel.saveTransformationPhoto(uri, isBefore)
                                    }
                                )

                                GymTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    onUpdateIdentity = { name, avatar ->
                                        viewModel.updateProfileIdentity(name, avatar)
                                    },
                                    onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                                    onToggleNotifications = { viewModel.toggleNotifications(it) },
                                    onResetProgress = { viewModel.resetProgress() },
                                    onOpenAiCoach = { showAiCoach = true }
                                )
                            }
                        }

                        // Compact Bottom Navigation Bar (5 tabs)
                        if (!useRail && !showAiCoach) {
                            Surface(
                                color = gym.cardSurface.copy(alpha = 0.96f),
                                border = BorderStroke(1.dp, gym.cardBorder.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                            ) {
                                NavigationBar(
                                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets(0, 0, 0, 0)
                                ) {
                                    GymTab.entries.forEach { tab ->
                                        val selected = tab == currentTab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = gym.cyan,
                                                selectedTextColor = gym.cyan,
                                                indicatorColor = gym.cyan.copy(alpha = 0.16f),
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag("nav_bar_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }

                        // Animated XP Gain Toast Banner
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.xpBannerMessage != null,
                            enter = slideInVertically { -it } + fadeIn(),
                            exit = slideOutVertically { -it } + fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                        ) {
                            state.xpBannerMessage?.let { msg ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = gym.cardElevated.copy(alpha = 0.96f),
                                    border = BorderStroke(1.dp, gym.emerald.copy(alpha = 0.8f)),
                                    shadowElevation = 8.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = gym.emerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Exciting Level-Up Celebration Overlay
            LevelUpOverlay(
                event = state.levelUpEvent,
                onDismiss = { viewModel.dismissLevelUp() }
            )
        }
    }
}
