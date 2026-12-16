package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PlayerWalletState
import com.example.game.ActiveSlot
import com.example.game.BoardThemeStyle
import com.example.game.GameUiState
import com.example.game.PlayStatus
import com.example.game.SpoolItem
import com.example.game.YarnColor
import com.example.ui.components.KnitTapestryCanvas
import com.example.ui.components.OceanCrochetArtworkCanvas
import com.example.ui.components.OceanHorizontalSpindleDock
import com.example.ui.components.OceanReefBackdrop
import com.example.ui.components.OceanShapedTrayBoard
import com.example.ui.components.OutlinedArcadeText
import com.example.ui.components.TutorialHandOverlay
import com.example.ui.components.YarnSpool3D
import com.example.ui.theme.CardCream
import com.example.ui.theme.CoralYarnPrimary
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MintPlusGreenDark
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SlotEmptyTan
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.SunGoldTertiary
import com.example.ui.theme.TealStitchSecondary
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.YarnBlue
import com.example.ui.theme.YarnBlueDark
import com.example.ui.theme.YarnBlueLight
import com.example.ui.theme.YarnOrange
import com.example.ui.theme.YarnOrangeDark
import com.example.ui.theme.YarnOrangeLight
import com.example.ui.theme.YarnPurple
import com.example.ui.theme.YarnPurpleDark
import com.example.ui.theme.YarnPurpleLight
import com.example.ui.theme.YarnYellow

@Composable
fun PlayScreen(
    gameState: GameUiState,
    wallet: PlayerWalletState,
    activity: Activity?,
    onTapFrontSpool: (Int, android.view.View?) -> Unit,
    onTapTapestryColor: (YarnColor, android.view.View?) -> Unit,
    onUnlockExtraSlotAd: () -> Unit,
    onUnlockExtraSlotCoins: () -> Unit,
    onUseShuffle: (android.view.View?) -> Unit,
    onUseMagnet: (android.view.View?) -> Unit,
    onUseClearSlot: (android.view.View?) -> Unit,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onContinueWithAd: () -> Unit,
    onContinueWithCoins: () -> Unit,
    onOpenMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val isOceanTheme = gameState.level.themeStyle == BoardThemeStyle.OCEAN_REEF

    Box(modifier = modifier.fillMaxSize()) {
        if (isOceanTheme) {
            OceanReefBackdrop(modifier = Modifier.fillMaxSize())
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(MaterialTheme.colorScheme.background, WarmLinen),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        // Minimal distraction-free top controls (Menu on left, Restart on right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = CircleShape,
                color = if (isOceanTheme) Color.White.copy(alpha = 0.22f) else CardCream.copy(alpha = 0.92f),
                shadowElevation = 2.dp,
                modifier = Modifier.border(
                    1.5.dp,
                    if (isOceanTheme) Color.White.copy(alpha = 0.55f) else SoftWheat,
                    CircleShape,
                ),
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("game_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Menu",
                        tint = if (isOceanTheme) Color.White else DeepCocoa,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isOceanTheme) Color.White.copy(alpha = 0.22f) else CardCream.copy(alpha = 0.92f),
                shadowElevation = 2.dp,
                modifier = Modifier.border(
                    1.5.dp,
                    if (isOceanTheme) Color.White.copy(alpha = 0.55f) else SoftWheat,
                    CircleShape,
                ),
            ) {
                IconButton(
                    onClick = onReplay,
                    modifier = Modifier.testTag("restart_level_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.btn_restart_level),
                        tint = if (isOceanTheme) Color.White else DeepCocoa,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Enlarged Top Centerpiece Artwork (Classic Knit Tapestry OR Organic 3D Ocean Crochet Sculpture)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .weight(1.30f),
            contentAlignment = Alignment.Center,
        ) {
            if (isOceanTheme) {
                OceanCrochetArtworkCanvas(
                    rows = gameState.rows,
                    cols = gameState.cols,
                    cells = gameState.cells,
                    flyingStrands = gameState.flyingStrands,
                    totalSlots = gameState.activeSlots.size,
                    baseTint = gameState.level.badgeColor.light,
                    onTapColor = { color -> onTapTapestryColor(color, view) },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                KnitTapestryCanvas(
                    rows = gameState.rows,
                    cols = gameState.cols,
                    cells = gameState.cells,
                    flyingStrands = gameState.flyingStrands,
                    totalSlots = gameState.activeSlots.size,
                    onTapColor = { color -> onTapTapestryColor(color, view) },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            val latestCallout = gameState.callouts.lastOrNull()
            androidx.compose.animation.AnimatedVisibility(
                visible = latestCallout != null,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp),
            ) {
                if (latestCallout != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = latestCallout.color.base.copy(alpha = 0.94f),
                        shadowElevation = 6.dp,
                        modifier = Modifier.border(2.5.dp, Color.White, RoundedCornerShape(18.dp)),
                    ) {
                        OutlinedArcadeText(
                            text = latestCallout.text,
                            fontSize = 22.sp,
                            fillColor = YarnYellow,
                            outlineColor = DeepCocoa,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Active Spool Dock (Horizontal Winding Spindles for Ocean Reef OR Sculpted Trays for Classic)
        if (isOceanTheme) {
            OceanHorizontalSpindleDock(
                slots = gameState.activeSlots,
                onUnlockExtraSlot = {
                    if (activity != null) onUnlockExtraSlotAd() else onUnlockExtraSlotCoins()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        } else {
            ActiveSpoolDockRow(
                slots = gameState.activeSlots,
                onUnlockExtraSlot = {
                    if (activity != null) onUnlockExtraSlotAd() else onUnlockExtraSlotCoins()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Spool Board (Shaped Translucent Layered Tray for Ocean Reef OR 5-Column Grid for Classic)
        if (isOceanTheme) {
            OceanShapedTrayBoard(
                trayShape = gameState.level.trayShape,
                columns = gameState.boardColumns,
                showTutorialHand = gameState.showTutorialHand,
                highlightedColumnIndex = gameState.highlightedColumnIndex,
                onTapFrontSpool = { colIdx -> onTapFrontSpool(colIdx, view) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .weight(1.10f),
            )
        } else {
            SpoolBoardGrid(
                columns = gameState.boardColumns,
                showTutorialHand = gameState.showTutorialHand,
                highlightedColumnIndex = gameState.highlightedColumnIndex,
                onTapFrontSpool = { colIdx -> onTapFrontSpool(colIdx, view) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .weight(1.06f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ONLY Shuffle, Magnet, Clear Slot at bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ArcadeBoosterButton(
                label = stringResource(R.string.booster_shuffle),
                count = wallet.shuffleBoosters,
                fallbackCoinCost = 80,
                icon = Icons.Filled.Shuffle,
                lightColor = YarnBlueLight,
                baseColor = YarnBlue,
                darkColor = YarnBlueDark,
                onClick = { onUseShuffle(view) },
                testTagName = "booster_shuffle_button",
                modifier = Modifier.weight(1f),
            )
            ArcadeBoosterButton(
                label = stringResource(R.string.booster_magnet),
                count = wallet.magnetBoosters,
                fallbackCoinCost = 100,
                icon = Icons.Filled.AutoAwesome,
                lightColor = YarnPurpleLight,
                baseColor = YarnPurple,
                darkColor = YarnPurpleDark,
                onClick = { onUseMagnet(view) },
                testTagName = "booster_magnet_button",
                modifier = Modifier.weight(1f),
            )
            ArcadeBoosterButton(
                label = stringResource(R.string.booster_undo),
                count = wallet.clearSlotBoosters,
                fallbackCoinCost = 100,
                icon = Icons.Filled.CleaningServices,
                lightColor = YarnOrangeLight,
                baseColor = YarnOrange,
                darkColor = YarnOrangeDark,
                onClick = { onUseClearSlot(view) },
                testTagName = "booster_clear_slot_button",
                modifier = Modifier.weight(1f),
            )
        }
        }
    }

    if (gameState.status == PlayStatus.WON) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = CardCream,
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SunGoldTertiary,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.level_complete_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepCocoa,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.level_complete_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WarmLinen,
                    ) {
                        Text(
                            text = "Score: ${gameState.score + 250}  •  +60 Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralYarnPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onNextLevel,
                    colors = ButtonDefaults.buttonColors(containerColor = MintPlusGreen),
                    modifier = Modifier.testTag("next_level_button"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_next_level))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onReplay,
                    modifier = Modifier.testTag("replay_win_button"),
                ) {
                    Text(stringResource(R.string.btn_replay))
                }
            },
        )
    }

    if (gameState.status == PlayStatus.DOCK_FULL) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = CardCream,
            title = {
                Text(
                    text = stringResource(R.string.level_failed_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepCocoa,
                )
            },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.level_failed_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onContinueWithAd,
                        colors = ButtonDefaults.buttonColors(containerColor = MintPlusGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("watch_ad_continue_button"),
                    ) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_watch_ad_continue))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onContinueWithCoins,
                        colors = ButtonDefaults.buttonColors(containerColor = TealStitchSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coins_continue_button"),
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_coins_continue))
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = onReplay,
                    modifier = Modifier.testTag("restart_from_fail_button"),
                ) {
                    Text(stringResource(R.string.btn_restart_level))
                }
            },
        )
    }
}

@Composable
private fun ActiveSpoolDockRow(
    slots: List<ActiveSlot>,
    onUnlockExtraSlot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(22.dp), ambientColor = DeepCocoa.copy(alpha = 0.16f))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFCF5), WarmLinen),
                ),
            )
            .border(2.dp, SoftWheat, RoundedCornerShape(22.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        slots.forEach { slot ->
            if (!slot.isUnlocked && slot.isExtraSlot) {
                // Glossy 3D Emerald "+1" button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MintPlusGreenDark)
                        .padding(bottom = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF7BE86E), MintPlusGreen),
                            ),
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                        .testTag("unlock_plus_one_slot")
                        .clickable(role = Role.Button, onClick = onUnlockExtraSlot),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OutlinedArcadeText(
                            text = stringResource(R.string.unlock_slot_plus_one),
                            fontSize = 20.sp,
                            fillColor = Color.White,
                            outlineColor = MintPlusGreenDark,
                        )
                        Text(
                            text = "AD / 150",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontSize = 10.sp,
                        )
                    }
                }
            } else {
                // Sculpted recessed felt tray slot
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    SlotEmptyTan.copy(alpha = 0.72f),
                                    SlotEmptyTan.copy(alpha = 0.35f),
                                ),
                            ),
                        )
                        .border(1.5.dp, SoftWheat, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (slot.spool != null) {
                        YarnSpool3D(
                            spool = slot.spool,
                            isInteractive = false,
                            isRolling = slot.isRolling,
                            sizeDp = 52.dp,
                            testTagName = "dock_spool_${slot.index}",
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(SoftWheat.copy(alpha = 0.7f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpoolBoardGrid(
    columns: List<List<SpoolItem>>,
    showTutorialHand: Boolean,
    highlightedColumnIndex: Int?,
    onTapFrontSpool: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstNonEmptyCol = columns.indexOfFirst { it.isNotEmpty() }

    Column(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(24.dp), ambientColor = DeepCocoa.copy(alpha = 0.14f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CardCream.copy(alpha = 0.85f), WarmLinen.copy(alpha = 0.7f)),
                ),
            )
            .border(2.dp, SoftWheat.copy(alpha = 0.9f), RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        for (depth in 0 until 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (colIdx in 0 until 5) {
                    val spool = columns.getOrNull(colIdx)?.getOrNull(depth)
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (spool != null) {
                            val isFront = depth == 0
                            YarnSpool3D(
                                spool = spool,
                                isInteractive = isFront,
                                isHighlighted = isFront && highlightedColumnIndex == colIdx,
                                sizeDp = if (isFront) 68.dp else 56.dp,
                                onClick = if (isFront) {
                                    { onTapFrontSpool(colIdx) }
                                } else {
                                    null
                                },
                                testTagName = if (isFront) "front_spool_col_$colIdx" else null,
                            )

                            if (showTutorialHand && isFront && colIdx == firstNonEmptyCol) {
                                TutorialHandOverlay(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeBoosterButton(
    label: String,
    count: Int,
    fallbackCoinCost: Int,
    icon: ImageVector,
    lightColor: Color,
    baseColor: Color,
    darkColor: Color,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset = if (isPressed) 3.dp else 0.dp

    Box(
        modifier = modifier
            .height(60.dp)
            .testTag(testTagName)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        // 3D Extruded Bottom Bevel Base
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp)
                .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = darkColor)
                .clip(RoundedCornerShape(18.dp))
                .background(darkColor),
        )

        // Glossy Raised Top Face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp, bottom = 5.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(17.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(lightColor, baseColor, darkColor.copy(alpha = 0.9f)),
                    ),
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(17.dp)),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle top glossy sheen strip
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(16.dp)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.24f)),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }

        // Top-Right Floating Count or Coin Badge
        Surface(
            shape = RoundedCornerShape(50),
            color = if (count > 0) CardCream else SunGoldTertiary,
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = pressOffset)
                .border(1.5.dp, DeepCocoa, RoundedCornerShape(50)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (count <= 0) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = DeepCocoa,
                        modifier = Modifier.size(11.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = if (count > 0) "x$count" else "$fallbackCoinCost",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DeepCocoa,
                )
            }
        }
    }
}
