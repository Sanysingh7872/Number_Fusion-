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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AchievementCatalog
import com.example.data.AchievementMetric
import com.example.data.AnimationIntensity
import com.example.data.UserPrefs
import com.example.engine.BoosterType
import com.example.engine.LevelCatalog
import com.example.ui.components.CoinBadge
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.CoinGold
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GameThemes
import com.example.ui.theme.LocalGameTheme

@Composable
fun ThemesScreen(
    prefs: UserPrefs,
    onBack: () -> Unit,
    onSelectOrUnlockTheme: (String) -> Unit,
    onOpenShop: () -> Unit
) {
    val theme = LocalGameTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(
            title = "Themes",
            onBack = onBack,
            trailing = { CoinBadge(coins = prefs.coins, onClick = onOpenShop) }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            items(GameThemes.all, key = { it.id }) { spec ->
                val isSelected = spec.id == prefs.selectedThemeId
                val isUnlocked = spec.id in prefs.unlockedThemeIds

                Surface(
                    onClick = { onSelectOrUnlockTheme(spec.id) },
                    shape = RoundedCornerShape(22.dp),
                    color = theme.cardSurface,
                    shadowElevation = if (isSelected) 5.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) theme.accentPrimary else theme.boardBorder.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .testTag("theme_item_${spec.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        // Mini 2x2 tile preview swatch
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(spec.boardOuter)
                                .border(1.5.dp, spec.boardBorder, RoundedCornerShape(14.dp))
                                .padding(5.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                    Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(4.dp)).background(spec.previewSwatches[0]))
                                    Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(4.dp)).background(spec.previewSwatches[1]))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                    Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(4.dp)).background(spec.previewSwatches[2]))
                                    Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(4.dp)).background(spec.previewSwatches[3]))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spec.name,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = theme.textPrimary
                            )
                            Text(
                                text = spec.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )
                        }

                        when {
                            isSelected -> Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active theme",
                                tint = Color(0xFF34B36A),
                                modifier = Modifier.size(30.dp)
                            )
                            isUnlocked -> Surface(
                                color = Color(0xFF8C62D9),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Apply",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                            else -> Surface(
                                color = theme.boardOuter,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = theme.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${spec.unlockCost}",
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = theme.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    unlockedIds: Set<String>,
    progressProvider: (AchievementMetric) -> Long,
    onBack: () -> Unit
) {
    val theme = LocalGameTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = "Achievements", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = theme.cardSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column {
                            Text("Unlocked Milestones", style = MaterialTheme.typography.labelLarge, color = theme.textSecondary)
                            Text(
                                "${unlockedIds.size} / ${AchievementCatalog.all.size}",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = theme.textPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            items(AchievementCatalog.all, key = { it.id }) { def ->
                val unlocked = def.id in unlockedIds
                val current = progressProvider(def.metric).coerceAtMost(def.target)
                val fraction = (current.toFloat() / def.target.coerceAtLeast(1L)).coerceIn(0f, 1f)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = theme.cardSurface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (unlocked) Color(0xFF43B875) else theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (unlocked) Color(0xFFFFE07A) else theme.boardOuter)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (unlocked) Color(0xFFC97800) else theme.textSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = def.title,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = theme.textPrimary
                            )
                            Text(
                                text = def.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (unlocked) Color(0xFF3CB878) else theme.accentPrimary,
                                trackColor = theme.boardOuter
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$current / ${def.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary
                                )
                                Text(
                                    text = "+${def.coinReward} coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFC97800)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Unlocked",
                                tint = Color(0xFF34B36A),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    prefs: UserPrefs,
    levelsCompleted: Int,
    totalStars: Int,
    onBack: () -> Unit
) {
    val theme = LocalGameTheme.current
    val minutes = prefs.totalPlayTimeSeconds / 60L
    val seconds = prefs.totalPlayTimeSeconds % 60L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = "Statistics", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Best Score", "%,d".format(prefs.bestOverallScore), Color(0xFFF47E68), Modifier.weight(1f))
                StatTile("Highest Tile", "${prefs.highestTileEver}", Color(0xFF9C6BFF), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Levels Cleared", "$levelsCompleted / 100", Color(0xFF39B07F), Modifier.weight(1f))
                StatTile("Stars Earned", "$totalStars / 300", Color(0xFFE69F14), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Games Played", "${prefs.totalGamesPlayed}", Color(0xFF339DD1), Modifier.weight(1f))
                StatTile("Total Merges", "%,d".format(prefs.totalMerges), Color(0xFFD7558B), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Play Time", "${minutes}m ${seconds}s", Color(0xFF6B6258), Modifier.weight(1f))
                StatTile("Daily Streak", "${prefs.dailyStreak} days", Color(0xFF1F93AA), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = theme.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Mode High Scores",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = theme.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Endless Best", style = MaterialTheme.typography.bodyLarge, color = theme.textSecondary)
                        Text("%,d".format(prefs.bestEndlessScore), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Zen Best", style = MaterialTheme.typography.bodyLarge, color = theme.textSecondary)
                        Text("%,d".format(prefs.bestZenScore), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daily Challenges", style = MaterialTheme.typography.bodyLarge, color = theme.textSecondary)
                        Text("${prefs.dailyChallengesCompleted}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val theme = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = theme.cardSurface,
        shadowElevation = 2.dp,
        modifier = modifier.border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = theme.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = theme.textSecondary
            )
        }
    }
}

@Composable
fun ShopAndRewardsScreen(
    prefs: UserPrefs,
    onBack: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onBuyBooster: (BoosterType) -> Unit
) {
    val theme = LocalGameTheme.current
    val claimedToday = prefs.lastDailyRewardDate == LevelCatalog.todayKey()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(
            title = "Shop & Rewards",
            onBack = onBack,
            trailing = { CoinBadge(coins = prefs.coins, onClick = {}) }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF4A336D),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = CoinGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Daily Login Bonus",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Day ${(prefs.dailyRewardDay % 7) + 1} of 7 • Free coins & boosters",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        GlossyPillButton(
                            text = if (claimedToday) "Claimed Today ✓" else "Claim Daily Reward",
                            topColor = if (claimedToday) Color(0xFF7D746D) else Color(0xFFFFDC5E),
                            bottomColor = if (claimedToday) Color(0xFF5D564F) else Color(0xFFF0A61A),
                            contentColor = if (claimedToday) Color.White else Color(0xFF3E2C12),
                            onClick = onClaimDailyReward,
                            modifier = Modifier.fillMaxWidth(),
                            height = 50.dp,
                            testTag = "shop_claim_daily_button"
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Power-Ups (In-Game Coins)",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = theme.textPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(BoosterType.entries) { type ->
                val icon = when (type) {
                    BoosterType.UNDO -> Icons.AutoMirrored.Rounded.Undo
                    BoosterType.HAMMER -> Icons.Rounded.Build
                    BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
                    BoosterType.FREEZE -> Icons.Rounded.AcUnit
                    BoosterType.DOUBLE_SCORE -> Icons.Rounded.AutoAwesome
                }
                val tint = when (type) {
                    BoosterType.UNDO -> Color(0xFF7A4ED4)
                    BoosterType.HAMMER -> Color(0xFFD95B38)
                    BoosterType.SHUFFLE -> Color(0xFF287FD1)
                    BoosterType.FREEZE -> Color(0xFF1D9EB8)
                    BoosterType.DOUBLE_SCORE -> Color(0xFFE08C12)
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = theme.cardSurface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tint)
                        ) {
                            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${type.displayName}  (Owned: ${prefs.countFor(type)})",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = theme.textPrimary
                            )
                            Text(
                                text = type.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onBuyBooster(type) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = Color(0xFF3E2C12)),
                            modifier = Modifier.testTag("buy_booster_${type.name.lowercase()}")
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${type.coinCost}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Earn coins naturally by clearing levels, completing Daily Challenges, and unlocking achievements. Real-money purchases and rewarded ads are disabled in this offline build.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPrefs,
    onBack: () -> Unit,
    onMusicChange: (Boolean) -> Unit,
    onSfxChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onAnimIntensityChange: (AnimationIntensity) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onResetProgress: () -> Unit
) {
    val theme = LocalGameTheme.current
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = "Settings", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = theme.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    SettingsToggleRow(Icons.Rounded.MusicNote, "Music", prefs.musicEnabled, onMusicChange, "toggle_music")
                    SettingsToggleRow(Icons.Rounded.GraphicEq, "Sound Effects", prefs.sfxEnabled, onSfxChange, "toggle_sfx")
                    SettingsToggleRow(Icons.Rounded.Vibration, "Haptic Feedback", prefs.hapticsEnabled, onHapticsChange, "toggle_haptics")
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = theme.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Animation, contentDescription = null, tint = theme.accentPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Animation Intensity",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = theme.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AnimationIntensity.entries.forEachIndexed { idx, level ->
                            SegmentedButton(
                                selected = prefs.animationIntensity == level,
                                onClick = { onAnimIntensityChange(level) },
                                shape = SegmentedButtonDefaults.itemShape(idx, AnimationIntensity.entries.size)
                            ) {
                                Text(level.displayName, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = theme.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Rounded.Palette,
                        title = "Theme",
                        trailingText = GameThemes.byId(prefs.selectedThemeId).name,
                        onClick = onOpenThemes
                    )
                    SettingsNavRow(
                        icon = Icons.Rounded.Policy,
                        title = "Privacy Policy",
                        onClick = onOpenPrivacyPolicy
                    )
                    SettingsNavRow(
                        icon = Icons.Rounded.Description,
                        title = "Terms of Use",
                        onClick = onOpenTerms
                    )
                }
            }

            Surface(
                onClick = { showResetDialog = true },
                shape = RoundedCornerShape(22.dp),
                color = theme.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE0535E).copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .testTag("settings_reset_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = Color(0xFFD93B4E)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Reset Progress",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color(0xFFD93B4E)
                    )
                }
            }

            Text(
                text = "Number Fusion: Merge & Evolve • v1.0.0\nOffline-first • No account required",
                style = MaterialTheme.typography.bodyMedium,
                color = theme.textSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all progress?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text("This clears your completed levels, stars, saved boards, statistics, and unlocked themes. Audio and display settings stay intact.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD93B4E))
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val theme = LocalGameTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, tint = theme.accentPrimary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = theme.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    val theme = LocalGameTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = theme.accentPrimary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = theme.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = theme.textSecondary
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = theme.textSecondary
        )
    }
}

@Composable
fun LegalDocumentScreen(
    title: String,
    content: String,
    onBack: () -> Unit
) {
    val theme = LocalGameTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = title, onBack = onBack)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = theme.cardSurface,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
                .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        ) {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                color = theme.textPrimary,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            )
        }
    }
}
