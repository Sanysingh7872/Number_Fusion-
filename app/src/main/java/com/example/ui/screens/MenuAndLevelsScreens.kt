package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LevelProgressEntity
import com.example.engine.Difficulty
import com.example.engine.LevelCatalog
import com.example.engine.LevelConfig
import com.example.ui.components.CoinBadge
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.NumberFusionLogo
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StarRow
import com.example.ui.components.TwilightMountainBackground
import com.example.ui.theme.DailyTealBottom
import com.example.ui.theme.DailyTealTop
import com.example.ui.theme.EndlessPurpleBottom
import com.example.ui.theme.EndlessPurpleTop
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalGameTheme
import com.example.ui.theme.PlayOrangeBottom
import com.example.ui.theme.PlayOrangeTop
import com.example.ui.theme.ZenPinkBottom
import com.example.ui.theme.ZenPinkTop

@Composable
fun MainMenuScreen(
    coins: Int,
    hasContinueGame: Boolean,
    continueLabel: String,
    dailyCompletedToday: Boolean,
    animateBackground: Boolean,
    onPlayLevels: () -> Unit,
    onContinue: () -> Unit,
    onEndless: () -> Unit,
    onDailyChallenge: () -> Unit,
    onZenMode: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShop: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        TwilightMountainBackground(animateStars = animateBackground)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Coin Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinBadge(coins = coins, onClick = onOpenShop)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NumberFusionLogo()

                Spacer(modifier = Modifier.height(26.dp))

                GlossyPillButton(
                    text = "Play Levels",
                    trailingIcon = Icons.Rounded.PlayArrow,
                    topColor = PlayOrangeTop,
                    bottomColor = PlayOrangeBottom,
                    onClick = onPlayLevels,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    height = 60.dp,
                    testTag = "menu_play_levels_button"
                )

                if (hasContinueGame) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlossyPillButton(
                        text = "Continue",
                        subtitle = continueLabel.ifBlank { null },
                        leadingIcon = Icons.Rounded.Restore,
                        topColor = Color(0xFF5FC78A),
                        bottomColor = Color(0xFF2D9C62),
                        onClick = onContinue,
                        modifier = Modifier.fillMaxWidth(0.9f),
                        height = 56.dp,
                        testTag = "menu_continue_button"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                GlossyPillButton(
                    text = "Endless Mode",
                    trailingIcon = Icons.Rounded.AllInclusive,
                    topColor = EndlessPurpleTop,
                    bottomColor = EndlessPurpleBottom,
                    onClick = onEndless,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    height = 56.dp,
                    testTag = "menu_endless_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                GlossyPillButton(
                    text = if (dailyCompletedToday) "Daily Done ✓" else "Daily Challenge",
                    trailingIcon = Icons.Rounded.CalendarMonth,
                    topColor = DailyTealTop,
                    bottomColor = DailyTealBottom,
                    onClick = onDailyChallenge,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    height = 56.dp,
                    testTag = "menu_daily_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                GlossyPillButton(
                    text = "Zen Mode",
                    trailingIcon = Icons.Rounded.Spa,
                    topColor = ZenPinkTop,
                    bottomColor = ZenPinkBottom,
                    onClick = onZenMode,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    height = 56.dp,
                    testTag = "menu_zen_button"
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Bottom rounded dock matching the warm casual game aesthetic
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xF5FBF6EE),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MenuDockItem("Themes", Icons.Rounded.Palette, Color(0xFF9C6BFF), onOpenThemes, "dock_themes_button")
                    MenuDockItem("Awards", Icons.Rounded.EmojiEvents, Color(0xFFF5B22A), onOpenAchievements, "dock_achievements_button")
                    MenuDockItem("Stats", Icons.Rounded.BarChart, Color(0xFFEA5C78), onOpenStats, "dock_stats_button")
                    MenuDockItem("Settings", Icons.Rounded.Settings, Color(0xFF5D6A8A), onOpenSettings, "dock_settings_button")
                }
            }
        }
    }
}

@Composable
private fun MenuDockItem(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.14f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = Color(0xFF3E3530),
            maxLines = 1
        )
    }
}

@Composable
fun LevelSelectionScreen(
    highestUnlockedLevel: Int,
    levelProgress: Map<Int, LevelProgressEntity>,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit
) {
    val theme = LocalGameTheme.current
    var selectedDifficulty by remember {
        mutableStateOf(Difficulty.forLevel(highestUnlockedLevel))
    }
    val levels = remember(selectedDifficulty) {
        LevelCatalog.levelsForDifficulty(selectedDifficulty)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = "Levels", onBack = onBack)

        // Difficulty tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Difficulty.entries) { diff ->
                val selected = diff == selectedDifficulty
                Surface(
                    onClick = { selectedDifficulty = diff },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) theme.accentPrimary else theme.boardOuter,
                    shadowElevation = if (selected) 4.dp else 0.dp,
                    modifier = Modifier.testTag("difficulty_tab_${diff.name.lowercase()}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = diff.rangeLabel,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) Color.White else theme.textPrimary
                        )
                        Text(
                            text = diff.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White.copy(alpha = 0.9f) else theme.textSecondary
                        )
                    }
                }
            }
        }

        // Progress summary pill
        val completedCount = levelProgress.values.count { it.completed }
        val totalStars = levelProgress.values.sumOf { it.stars }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$completedCount / 100 Completed",
                style = MaterialTheme.typography.labelLarge,
                color = theme.textSecondary
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = theme.cardSurface,
                modifier = Modifier.border(1.dp, theme.boardBorder, RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    StarRow(stars = 1, maxStars = 1, starSize = 16.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$totalStars / 300",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = theme.textPrimary
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 92.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            items(levels, key = { it.id }) { level ->
                val progress = levelProgress[level.id]
                val isUnlocked = level.id <= highestUnlockedLevel || progress?.completed == true
                val isCurrent = level.id == highestUnlockedLevel && progress?.completed != true
                LevelTileCard(
                    config = level,
                    stars = progress?.stars ?: 0,
                    isUnlocked = isUnlocked,
                    isCurrent = isCurrent,
                    onClick = { if (isUnlocked) onSelectLevel(level.id) }
                )
            }
        }
    }
}

@Composable
private fun LevelTileCard(
    config: LevelConfig,
    stars: Int,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalGameTheme.current
    val bgBrush = when {
        isCurrent -> Brush.verticalGradient(listOf(Color(0xFFFF6E80), Color(0xFFE03E58)))
        isUnlocked -> Brush.verticalGradient(listOf(Color(0xFFFFDC66), Color(0xFFF2B529)))
        else -> Brush.verticalGradient(listOf(theme.emptyCell, theme.boardOuter))
    }
    val borderCol = when {
        isCurrent -> Color.White.copy(alpha = 0.85f)
        isUnlocked -> Color(0xFFE69F14).copy(alpha = 0.55f)
        else -> theme.boardBorder.copy(alpha = 0.6f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .aspectRatio(1f)
            .shadow(if (isCurrent) 8.dp else if (isUnlocked) 4.dp else 1.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(if (isCurrent) 3.dp else 1.5.dp, borderCol, RoundedCornerShape(20.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_card_${config.id}")
    ) {
        if (!isUnlocked) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked level ${config.id}",
                    tint = theme.textSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "${config.id}",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = theme.textSecondary.copy(alpha = 0.65f)
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(6.dp)
            ) {
                Text(
                    text = "${config.id}",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = if (isCurrent) Color.White else Color(0xFF3E2C12),
                    textAlign = TextAlign.Center
                )
                if (isCurrent) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play current level",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    StarRow(
                        stars = stars,
                        starSize = 16.dp,
                        filledColor = Color(0xFFE07B00),
                        emptyColor = Color(0x998C6A2A)
                    )
                }
                if (config.obstacles.isNotEmpty() && !isCurrent) {
                    Text(
                        text = "STONE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5E431B)
                    )
                }
            }
        }
    }
}
