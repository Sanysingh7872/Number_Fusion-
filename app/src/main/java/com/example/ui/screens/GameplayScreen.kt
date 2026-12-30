package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimationIntensity
import com.example.data.UserPrefs
import com.example.engine.BOARD_SIZE
import com.example.engine.BoosterType
import com.example.engine.Direction
import com.example.engine.GameEngine
import com.example.engine.GameMode
import com.example.engine.GameState
import com.example.engine.GameStatus
import com.example.engine.GridPos
import com.example.ui.UiEvent
import com.example.ui.components.ConfettiBurst
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.StarRow
import com.example.ui.theme.CoinGold
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.LocalGameTheme
import com.example.ui.theme.RibbonCoral
import com.example.ui.theme.StoneObstacle
import com.example.ui.theme.StoneObstacleTop
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GameplayScreen(
    gameState: GameState,
    prefs: UserPrefs,
    pendingBooster: BoosterType?,
    showPauseOverlay: Boolean,
    lastRewardCoins: Int,
    latestScorePopup: UiEvent.FloatingScore?,
    onSwipe: (Direction) -> Unit,
    onTileTapped: (Int, Int) -> Unit,
    onCancelBooster: () -> Unit,
    onBoosterClick: (BoosterType) -> Unit,
    onPauseToggle: () -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit,
    onReturnMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onNextLevel: () -> Unit,
    onReviveWithCoins: () -> Unit,
    onRescueZen: () -> Unit
) {
    val theme = LocalGameTheme.current
    val animEnabled = prefs.animationIntensity != AnimationIntensity.REDUCED

    // Subtle board nudge on swipe
    val nudgeX = remember { Animatable(0f) }
    val nudgeY = remember { Animatable(0f) }
    LaunchedEffect(gameState.moves, gameState.lastDirection) {
        if (animEnabled && gameState.moves > 0) {
            val amount = if (prefs.animationIntensity == AnimationIntensity.HIGH) 9f else 4f
            when (gameState.lastDirection) {
                Direction.LEFT -> {
                    nudgeX.snapTo(-amount); nudgeX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                }
                Direction.RIGHT -> {
                    nudgeX.snapTo(amount); nudgeX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                }
                Direction.UP -> {
                    nudgeY.snapTo(-amount); nudgeY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                }
                Direction.DOWN -> {
                    nudgeY.snapTo(amount); nudgeY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                }
                null -> Unit
            }
        }
    }

    // Floating score toast state
    var activePopup by remember { mutableStateOf<UiEvent.FloatingScore?>(null) }
    LaunchedEffect(latestScorePopup?.key) {
        if (latestScorePopup != null) {
            activePopup = latestScorePopup
            delay(750L)
            if (activePopup?.key == latestScorePopup.key) {
                activePopup = null
            }
        }
    }

    val badgeTitle = when (gameState.mode) {
        GameMode.LEVEL -> "Level ${gameState.levelConfig?.id ?: 1}"
        GameMode.ENDLESS -> "Endless Mode"
        GameMode.DAILY -> "Daily Puzzle"
        GameMode.ZEN -> "Zen Mode"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(theme.cardSurface)
                        .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), CircleShape)
                        .testTag("game_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.textPrimary
                    )
                }

                Surface(
                    color = when (gameState.mode) {
                        GameMode.DAILY -> Color(0xFF289CB5)
                        GameMode.ZEN -> Color(0xFFD96495)
                        GameMode.ENDLESS -> Color(0xFF7A4ED4)
                        GameMode.LEVEL -> Color(0xFF8C62D9)
                    },
                    shape = RoundedCornerShape(50),
                    shadowElevation = 4.dp,
                    modifier = Modifier.border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = badgeTitle,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 7.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(theme.cardSurface)
                            .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), CircleShape)
                            .testTag("game_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Restart board",
                            tint = theme.textPrimary
                        )
                    }
                    IconButton(
                        onClick = onPauseToggle,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(theme.cardSurface)
                            .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), CircleShape)
                            .testTag("game_pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = "Pause game",
                            tint = theme.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Target & Moves cards (for Level / Daily) or calm tagline (Endless / Zen)
            if (gameState.levelConfig != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val targetLabel = if ((gameState.targetScore ?: 0L) > 0L) {
                        "${gameState.targetTile}  •  ${gameState.targetScore} pts"
                    } else {
                        "${gameState.targetTile ?: 2048}"
                    }
                    StatPillCard(
                        label = "Target",
                        value = targetLabel,
                        valueColor = if (gameState.highestTile >= (gameState.targetTile ?: Int.MAX_VALUE)) {
                            Color(0xFF2E9C5C)
                        } else {
                            theme.textPrimary
                        },
                        modifier = Modifier.weight(1.15f)
                    )
                    StatPillCard(
                        label = "Moves Left",
                        value = "${gameState.movesRemaining ?: 0}",
                        valueColor = if ((gameState.movesRemaining ?: 99) <= 5) {
                            Color(0xFFD93B4E)
                        } else {
                            theme.textPrimary
                        },
                        modifier = Modifier.weight(0.85f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = theme.cardSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, theme.boardBorder.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (gameState.mode == GameMode.ZEN) Icons.Rounded.Spa else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (gameState.mode == GameMode.ZEN) {
                                    "Relax • No move limit"
                                } else {
                                    "Moves: ${gameState.moves} • Best Tile: ${gameState.highestTile}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = theme.textSecondary
                            )
                        }
                        if (gameState.mode == GameMode.ZEN && !GameEngine.hasValidMoves(gameState.grid, gameState.obstacles, gameState.frozenTurns)) {
                            TextButton(onClick = onRescueZen) {
                                Text("Tidy Board", fontFamily = FredokaFontFamily, color = theme.accentPrimary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Score & Best row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Score",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "%,d".format(gameState.score),
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = theme.textPrimary
                        )
                        if (gameState.doubleScoreMovesLeft > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = CoinGold,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "2× (${gameState.doubleScoreMovesLeft})",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF3E2C12),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Best score",
                        tint = CoinGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Best",
                            style = MaterialTheme.typography.labelMedium,
                            color = theme.textSecondary
                        )
                        Text(
                            text = "%,d".format(gameState.bestScore),
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = theme.textPrimary
                        )
                    }
                }
            }

            // Pending booster prompt OR level hint
            AnimatedVisibility(visible = pendingBooster != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = theme.accentPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = when (pendingBooster) {
                                BoosterType.HAMMER -> "Tap any tile to remove it"
                                BoosterType.FREEZE -> "Tap any tile to freeze for 3 moves"
                                else -> ""
                            },
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        IconButton(onClick = onCancelBooster) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel booster",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Responsive 5x5 Game Board
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val boardSide = minOf(maxWidth, maxHeight)
                var dragX by remember { mutableFloatStateOf(0f) }
                var dragY by remember { mutableFloatStateOf(0f) }
                var swipeFired by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .size(boardSide)
                        .offset { IntOffset(nudgeX.value.roundToInt(), nudgeY.value.roundToInt()) }
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(theme.boardOuter)
                        .border(3.dp, theme.boardBorder, RoundedCornerShape(24.dp))
                        .pointerInput(gameState.status, pendingBooster) {
                            detectDragGestures(
                                onDragStart = {
                                    dragX = 0f
                                    dragY = 0f
                                    swipeFired = false
                                },
                                onDragEnd = {
                                    dragX = 0f
                                    dragY = 0f
                                    swipeFired = false
                                },
                                onDragCancel = {
                                    dragX = 0f
                                    dragY = 0f
                                    swipeFired = false
                                },
                                onDrag = { change, dragAmount ->
                                    if (swipeFired || pendingBooster != null) return@detectDragGestures
                                    change.consume()
                                    dragX += dragAmount.x
                                    dragY += dragAmount.y
                                    val threshold = 42f
                                    if (abs(dragX) > threshold || abs(dragY) > threshold) {
                                        val dir = if (abs(dragX) > abs(dragY)) {
                                            if (dragX > 0) Direction.RIGHT else Direction.LEFT
                                        } else {
                                            if (dragY > 0) Direction.DOWN else Direction.UP
                                        }
                                        swipeFired = true
                                        onSwipe(dir)
                                    }
                                }
                            )
                        }
                        .padding(10.dp)
                        .testTag("game_board_5x5")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        for (r in 0 until BOARD_SIZE) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                for (c in 0 until BOARD_SIZE) {
                                    val pos = GridPos(r, c)
                                    val isObstacle = pos in gameState.obstacles
                                    val value = gameState.grid[r][c]
                                    val frozen = gameState.frozenTurns[r][c]
                                    val isMerged = pos in gameState.lastMergedPositions
                                    val isNew = pos == gameState.lastSpawnedPosition
                                    val selectable = pendingBooster != null && !isObstacle && value > 0

                                    BoardCell(
                                        value = value,
                                        isObstacle = isObstacle,
                                        frozenTurns = frozen,
                                        isMerged = isMerged,
                                        isNew = isNew,
                                        isSelectable = selectable,
                                        animate = animEnabled,
                                        onClick = { if (selectable) onTileTapped(r, c) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Floating score popup
                    val popup = activePopup
                    if (popup != null && animEnabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = 8.dp)
                                .shadow(4.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(CoinGold)
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+${popup.points}",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color(0xFF3E2C12)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Subtle level tip text when no moves made yet
            if (gameState.moves == 0 && !gameState.levelConfig?.hint.isNullOrBlank()) {
                Text(
                    text = gameState.levelConfig!!.hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Bottom Power-Up Bar
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = theme.cardSurface,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, theme.boardBorder.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BoosterButton(
                        type = BoosterType.UNDO,
                        count = prefs.undoCount,
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        colorTop = Color(0xFF9C72F5),
                        colorBottom = Color(0xFF6B3EC4),
                        selected = false,
                        enabled = gameState.canUndo && prefs.undoCount > 0,
                        onClick = { onBoosterClick(BoosterType.UNDO) }
                    )
                    BoosterButton(
                        type = BoosterType.HAMMER,
                        count = prefs.hammerCount,
                        icon = Icons.Rounded.Build,
                        colorTop = Color(0xFFF6995C),
                        colorBottom = Color(0xFFD95B38),
                        selected = pendingBooster == BoosterType.HAMMER,
                        enabled = prefs.hammerCount > 0,
                        onClick = { onBoosterClick(BoosterType.HAMMER) }
                    )
                    BoosterButton(
                        type = BoosterType.SHUFFLE,
                        count = prefs.shuffleCount,
                        icon = Icons.Rounded.Shuffle,
                        colorTop = Color(0xFF5FB8F5),
                        colorBottom = Color(0xFF287FD1),
                        selected = false,
                        enabled = prefs.shuffleCount > 0,
                        onClick = { onBoosterClick(BoosterType.SHUFFLE) }
                    )
                    BoosterButton(
                        type = BoosterType.FREEZE,
                        count = prefs.freezeCount,
                        icon = Icons.Rounded.AcUnit,
                        colorTop = Color(0xFF66DCEB),
                        colorBottom = Color(0xFF1D9EB8),
                        selected = pendingBooster == BoosterType.FREEZE,
                        enabled = prefs.freezeCount > 0,
                        onClick = { onBoosterClick(BoosterType.FREEZE) }
                    )
                    BoosterButton(
                        type = BoosterType.DOUBLE_SCORE,
                        count = prefs.doubleScoreCount,
                        icon = Icons.Rounded.AutoAwesome,
                        colorTop = Color(0xFFFFCA4D),
                        colorBottom = Color(0xFFE08C12),
                        selected = gameState.doubleScoreMovesLeft > 0,
                        enabled = prefs.doubleScoreCount > 0,
                        onClick = { onBoosterClick(BoosterType.DOUBLE_SCORE) }
                    )
                }
            }
        }

        // Overlays
        AnimatedVisibility(
            visible = showPauseOverlay && gameState.status == GameStatus.PLAYING,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            PauseOverlay(
                onResume = onPauseToggle,
                onRestart = onRestart,
                onSettings = onOpenSettings,
                onMainMenu = onReturnMenu
            )
        }

        AnimatedVisibility(
            visible = gameState.status == GameStatus.VICTORY,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(180))
        ) {
            VictoryOverlay(
                gameState = gameState,
                rewardCoins = lastRewardCoins,
                animateConfetti = animEnabled,
                onNextLevel = onNextLevel,
                onReplay = onRestart,
                onHome = onReturnMenu
            )
        }

        AnimatedVisibility(
            visible = gameState.status == GameStatus.GAME_OVER,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(tween(180))
        ) {
            GameOverOverlay(
                gameState = gameState,
                coins = prefs.coins,
                onRetry = onRestart,
                onRevive = onReviveWithCoins,
                onMenu = onReturnMenu
            )
        }
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val theme = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.cardSurface,
        shadowElevation = 2.dp,
        modifier = modifier.border(1.dp, theme.boardBorder.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary
            )
            Text(
                text = value,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BoardCell(
    value: Int,
    isObstacle: Boolean,
    frozenTurns: Int,
    isMerged: Boolean,
    isNew: Boolean,
    isSelectable: Boolean,
    animate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGameTheme.current

    val popScale by animateFloatAsState(
        targetValue = if (isMerged || isNew) 1.0f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "cell_pop"
    )
    val dynamicAnim = remember { Animatable(1f) }
    LaunchedEffect(value, isMerged, isNew) {
        if (!animate) {
            dynamicAnim.snapTo(1f)
        } else if (isMerged) {
            dynamicAnim.snapTo(1.18f)
            dynamicAnim.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        } else if (isNew && value > 0) {
            dynamicAnim.snapTo(0.45f)
            dynamicAnim.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 460f))
        } else {
            dynamicAnim.snapTo(1f)
        }
    }

    if (isObstacle) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(StoneObstacleTop, StoneObstacle)))
                .border(2.dp, Color(0xFF544E49), RoundedCornerShape(12.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.48f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            )
        }
        return
    }

    if (value == 0) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(theme.emptyCell)
        )
        return
    }

    val tileStyle = theme.tileStyleFor(value)
    val fontSize = when {
        value >= 1024 -> 17.sp
        value >= 128 -> 20.sp
        value >= 16 -> 24.sp
        else -> 26.sp
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(dynamicAnim.value * popScale)
            .shadow(elevation = if (value >= 128) 5.dp else 3.dp, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(tileStyle.bgTop, tileStyle.bgBottom)))
            .border(
                width = when {
                    isSelectable -> 3.dp
                    frozenTurns > 0 -> 2.5.dp
                    else -> 1.5.dp
                },
                color = when {
                    isSelectable -> CoinGold
                    frozenTurns > 0 -> IceBlue
                    else -> Color.White.copy(alpha = 0.35f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = isSelectable, onClick = onClick)
    ) {
        // Subtle glossy top sheen
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.84f)
                .height(8.dp)
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.22f))
        )

        Text(
            text = "$value",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = tileStyle.textColor,
            maxLines = 1
        )

        if (frozenTurns > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(IceBlueDeep)
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Text(
                    text = "$frozenTurns",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun BoosterButton(
    type: BoosterType,
    count: Int,
    icon: ImageVector,
    colorTop: Color,
    colorBottom: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalGameTheme.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .alpha(if (enabled || selected) 1f else 0.52f)
            .testTag("booster_${type.name.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .shadow(if (selected) 7.dp else 3.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(colorTop, colorBottom)))
                    .border(
                        width = if (selected) 3.dp else 1.5.dp,
                        color = if (selected) CoinGold else Color.White.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = type.displayName,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = if (count > 0) Color(0xFF292929) else Color(0xFF8C8279),
                modifier = Modifier
                    .offset(x = 4.dp, y = (-4).dp)
                    .border(1.5.dp, Color.White, CircleShape)
            ) {
                Text(
                    text = "$count",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (type == BoosterType.DOUBLE_SCORE) "2×" else type.displayName,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = theme.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onMainMenu: () -> Unit
) {
    val theme = LocalGameTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA1F1633))
            .clickable(enabled = false) {}
            .padding(24.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = theme.cardSurface,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(26.dp)
            ) {
                Text(
                    text = "Paused",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = theme.textPrimary
                )
                Spacer(modifier = Modifier.height(20.dp))
                GlossyPillButton(
                    text = "Resume",
                    leadingIcon = Icons.Rounded.PlayArrow,
                    topColor = Color(0xFF5FC78A),
                    bottomColor = Color(0xFF2D9C62),
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp,
                    testTag = "pause_resume_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlossyPillButton(
                    text = "Restart",
                    leadingIcon = Icons.Rounded.Refresh,
                    topColor = Color(0xFFFFB24A),
                    bottomColor = Color(0xFFF0782F),
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth(),
                    height = 52.dp,
                    testTag = "pause_restart_button"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSettings,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Settings", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onMainMenu,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Menu", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun VictoryOverlay(
    gameState: GameState,
    rewardCoins: Int,
    animateConfetti: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDD281B47))
            .padding(22.dp)
    ) {
        ConfettiBurst(active = animateConfetti)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
        ) {
            StarRow(
                stars = gameState.starsEarned.coerceIn(1, 3),
                starSize = 48.dp,
                animate = animateConfetti
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Coral victory ribbon
            Surface(
                color = RibbonCoral,
                shape = RoundedCornerShape(50),
                shadowElevation = 8.dp,
                modifier = Modifier.border(2.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Text(
                    text = if (gameState.mode == GameMode.DAILY) "Daily Completed!" else "Level Completed!",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFFFFFCF7),
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(22.dp)
                ) {
                    Text(
                        text = gameState.levelConfig?.title ?: "Well Done!",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF292929)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SummaryRow("Score", "%,d".format(gameState.score))
                    SummaryRow("Moves Used", "${gameState.moves}")
                    SummaryRow("Highest Tile", "${gameState.highestTile}")
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFFFFF2C2),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = Color(0xFFE08C12),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+$rewardCoins Coins Earned!",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color(0xFF5A3D08)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (gameState.mode == GameMode.LEVEL && (gameState.levelConfig?.id ?: 100) < 100) {
                GlossyPillButton(
                    text = "Next Level",
                    trailingIcon = Icons.Rounded.PlayArrow,
                    topColor = Color(0xFFFFDC5E),
                    bottomColor = Color(0xFFF0A61A),
                    contentColor = Color(0xFF3E2C12),
                    onClick = onNextLevel,
                    modifier = Modifier.fillMaxWidth(),
                    height = 58.dp,
                    testTag = "victory_next_level_button"
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onReplay,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF292929)),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("victory_replay_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Replay", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onHome,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C6BFF), contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("victory_home_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Menu", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    gameState: GameState,
    coins: Int,
    onRetry: () -> Unit,
    onRevive: () -> Unit,
    onMenu: () -> Unit
) {
    val theme = LocalGameTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC241936))
            .padding(24.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = theme.cardSurface,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(26.dp)
            ) {
                Text(
                    text = if (gameState.levelConfig?.moveLimit != null && (gameState.movesRemaining ?: 1) == 0) {
                        "Out of Moves"
                    } else {
                        "Board Full"
                    },
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = theme.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Great run! Try again to beat your best.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                SummaryRow("Final Score", "%,d".format(gameState.score))
                SummaryRow("Best Score", "%,d".format(gameState.bestScore))
                SummaryRow("Highest Tile", "${gameState.highestTile}")
                Spacer(modifier = Modifier.height(18.dp))

                GlossyPillButton(
                    text = "Try Again",
                    leadingIcon = Icons.Rounded.Refresh,
                    topColor = Color(0xFFFFB24A),
                    bottomColor = Color(0xFFF0782F),
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp,
                    testTag = "gameover_retry_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlossyPillButton(
                    text = "Revive • 80 Coins",
                    subtitle = "Clear 2 small tiles + 10 moves",
                    leadingIcon = Icons.Rounded.MonetizationOn,
                    topColor = if (coins >= 80) Color(0xFF5FC78A) else Color(0xFF9C948A),
                    bottomColor = if (coins >= 80) Color(0xFF2D9C62) else Color(0xFF736C63),
                    onClick = onRevive,
                    modifier = Modifier.fillMaxWidth(),
                    height = 56.dp,
                    testTag = "gameover_revive_button"
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onMenu,
                    modifier = Modifier.testTag("gameover_menu_button")
                ) {
                    Text("Return to Menu", fontFamily = FredokaFontFamily, color = theme.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val theme = LocalGameTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = theme.textSecondary)
        Text(
            text = value,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = theme.textPrimary
        )
    }
}
