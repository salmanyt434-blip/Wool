package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerWalletState
import com.example.game.BoardThemeStyle
import com.example.game.KnitLevelDefinition
import com.example.game.LevelCatalog
import com.example.ui.components.MiniKnitPreviewCanvas
import com.example.ui.components.MiniOceanPreviewCanvas
import com.example.ui.components.OutlinedArcadeText
import com.example.ui.theme.CardCream
import com.example.ui.theme.CoralYarnDark
import com.example.ui.theme.CoralYarnPrimary
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MintPlusGreenDark
import com.example.ui.theme.MutedCocoa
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
fun HomeScreen(
    currentLevel: KnitLevelDefinition,
    wallet: PlayerWalletState,
    levelProgress: List<LevelProgressEntity>,
    onPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onShopClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalStars = levelProgress.sumOf { it.starsEarned }
    val maxStars = LevelCatalog.levels.size * 3
    val oceanPreviewLevel = remember {
        LevelCatalog.levels.firstOrNull { it.themeStyle == BoardThemeStyle.OCEAN_REEF } ?: currentLevel
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CreamCanvas, WarmLinen),
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Stats Pill Row (Stars + Coins)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = CardCream,
                shadowElevation = 3.dp,
                modifier = Modifier.border(1.5.dp, SoftWheat, RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Stars",
                        tint = SunGoldTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$totalStars / $maxStars",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepCocoa,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = CardCream,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .border(1.5.dp, SunGoldTertiary.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onShopClick),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = "Coins",
                        tint = SunGoldTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = wallet.coins.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepCocoa,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Brand Title & Dual Style Preview Showcase
        OutlinedArcadeText(
            text = stringResource(R.string.app_name),
            fontSize = 36.sp,
            fillColor = Color.White,
            outlineColor = CoralYarnDark,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedCocoa,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Tilted Dual-Artwork Showcase (Classic Tapestry + Ocean Crochet Reef)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShowcaseArtworkFrame(
                level = if (currentLevel.themeStyle == BoardThemeStyle.WARM_STUDIO) currentLevel else LevelCatalog.levels.first(),
                tiltDeg = -4f,
                onClick = onPlayClick,
                modifier = Modifier.weight(1f),
            )
            ShowcaseArtworkFrame(
                level = if (currentLevel.themeStyle == BoardThemeStyle.OCEAN_REEF) currentLevel else oceanPreviewLevel,
                tiltDeg = 4f,
                onClick = onLevelsClick,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Primary Hero PLAY Button
        HomeArcadeButton(
            title = stringResource(R.string.nav_play),
            subtitle = "${stringResource(R.string.home_play_cta, currentLevel.levelNumber)} • ${currentLevel.title}",
            icon = Icons.Filled.PlayArrow,
            lightColor = Color(0xFF7BE86E),
            baseColor = MintPlusGreen,
            darkColor = MintPlusGreenDark,
            heightDp = 76.dp,
            onClick = onPlayClick,
            testTagName = "home_play_button",
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Secondary Menu Buttons: Levels, Shop, Settings right on Home Screen
        HomeArcadeButton(
            title = stringResource(R.string.nav_levels),
            subtitle = "Classic Tapestries & Ocean Reef",
            icon = Icons.Filled.GridView,
            lightColor = YarnBlueLight,
            baseColor = YarnBlue,
            darkColor = YarnBlueDark,
            heightDp = 64.dp,
            onClick = onLevelsClick,
            testTagName = "home_levels_button",
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HomeArcadeButton(
                title = stringResource(R.string.nav_shop),
                subtitle = "Coins & Ads",
                icon = Icons.Filled.Storefront,
                lightColor = YarnOrangeLight,
                baseColor = YarnOrange,
                darkColor = YarnOrangeDark,
                heightDp = 64.dp,
                onClick = onShopClick,
                testTagName = "home_shop_button",
                modifier = Modifier.weight(1f),
            )

            HomeArcadeButton(
                title = stringResource(R.string.nav_settings),
                subtitle = "Sound & Info",
                icon = Icons.Filled.Settings,
                lightColor = YarnPurpleLight,
                baseColor = YarnPurple,
                darkColor = YarnPurpleDark,
                heightDp = 64.dp,
                onClick = onSettingsClick,
                testTagName = "home_settings_button",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ShowcaseArtworkFrame(
    level: KnitLevelDefinition,
    tiltDeg: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardCream,
        shadowElevation = 6.dp,
        modifier = modifier
            .rotate(tiltDeg)
            .border(2.5.dp, Color.White, RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp)),
            ) {
                if (level.themeStyle == BoardThemeStyle.OCEAN_REEF) {
                    MiniOceanPreviewCanvas(level = level, modifier = Modifier.fillMaxSize())
                } else {
                    MiniKnitPreviewCanvas(level = level, modifier = Modifier.fillMaxSize())
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = level.title,
                style = MaterialTheme.typography.labelLarge,
                color = DeepCocoa,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HomeArcadeButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    lightColor: Color,
    baseColor: Color,
    darkColor: Color,
    heightDp: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset = if (isPressed) 4.dp else 0.dp

    Box(
        modifier = modifier
            .height(heightDp)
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
                .shadow(5.dp, RoundedCornerShape(22.dp), ambientColor = darkColor)
                .clip(RoundedCornerShape(22.dp))
                .background(darkColor),
        )

        // Glossy Top Button Face
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 6.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(lightColor, baseColor, darkColor.copy(alpha = 0.88f)),
                    ),
                )
                .border(2.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.26f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (heightDp >= 72.dp) 20.sp else 16.sp,
                    color = Color.White,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = 1,
                )
            }
        }
    }
}
