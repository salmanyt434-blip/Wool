package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.example.ui.theme.OceanMidAzure
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.SunGoldTertiary
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.YarnBlue
import com.example.ui.theme.YarnBlueDark
import com.example.ui.theme.YarnBlueLight
import com.example.ui.theme.YarnOrange
import com.example.ui.theme.YarnOrangeDark
import com.example.ui.theme.YarnOrangeLight
import com.example.ui.theme.YarnPink
import com.example.ui.theme.YarnPurple
import com.example.ui.theme.YarnPurpleDark
import com.example.ui.theme.YarnPurpleLight
import com.example.ui.theme.YarnTeal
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
    onOpenMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val totalStars = levelProgress.sumOf { it.starsEarned }
    val maxStars = LevelCatalog.levels.size * 3
    val classicPreviewLevel = remember(currentLevel) {
        if (currentLevel.themeStyle == BoardThemeStyle.WARM_STUDIO) currentLevel else LevelCatalog.levels.first()
    }
    val oceanPreviewLevel = remember(currentLevel) {
        if (currentLevel.themeStyle == BoardThemeStyle.OCEAN_REEF) {
            currentLevel
        } else {
            LevelCatalog.levels.firstOrNull { it.themeStyle == BoardThemeStyle.OCEAN_REEF } ?: currentLevel
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "homePulse")
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.024f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "playBtnPulse",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Textured Warm Studio Canvas Backdrop with subtle ambient yarn waves & stitch weave
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFBF2), CreamCanvas, WarmLinen),
                ),
            )
            // Soft sunlit studio glow behind center hero
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(YarnYellow.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.30f),
                    radius = w * 0.72f,
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.5f, h * 0.30f),
            )
            // Decorative flowing pastel yarn ribbons across background
            val topRibbon = Path().apply {
                moveTo(-w * 0.1f, h * 0.20f)
                cubicTo(w * 0.25f, h * 0.10f, w * 0.70f, h * 0.32f, w * 1.1f, h * 0.18f)
            }
            drawPath(
                path = topRibbon,
                color = CoralYarnPrimary.copy(alpha = 0.10f),
                style = Stroke(width = 24f, cap = StrokeCap.Round),
            )
            val oceanRibbon = Path().apply {
                moveTo(-w * 0.1f, h * 0.48f)
                cubicTo(w * 0.30f, h * 0.58f, w * 0.65f, h * 0.38f, w * 1.1f, h * 0.50f)
            }
            drawPath(
                path = oceanRibbon,
                color = YarnTeal.copy(alpha = 0.11f),
                style = Stroke(width = 20f, cap = StrokeCap.Round),
            )
            // Soft ambient yarn dots
            drawCircle(color = YarnPink.copy(alpha = 0.10f), radius = w * 0.14f, center = Offset(w * 0.08f, h * 0.12f))
            drawCircle(color = YarnBlue.copy(alpha = 0.10f), radius = w * 0.16f, center = Offset(w * 0.94f, h * 0.26f))
            drawCircle(color = YarnOrange.copy(alpha = 0.09f), radius = w * 0.18f, center = Offset(w * 0.88f, h * 0.86f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Studio Status Bar (Menu button + Stars & Coins Pills)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardCream,
                    shadowElevation = 4.dp,
                    modifier = Modifier.border(1.5.dp, SoftWheat, CircleShape),
                ) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("home_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Open Menu",
                            tint = DeepCocoa,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardCream,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .border(1.5.dp, SoftWheat, RoundedCornerShape(50))
                            .clickable(role = Role.Button, onClick = onLevelsClick),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Stars",
                                tint = SunGoldTertiary,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$totalStars/$maxStars",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepCocoa,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardCream,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .border(1.5.dp, SunGoldTertiary.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .clickable(role = Role.Button, onClick = onShopClick),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Coins",
                                tint = SunGoldTertiary,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = wallet.coins.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepCocoa,
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MintPlusGreen),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Get Coins",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Studio Brand Emblem (Crossed Knitting Needles + Yarn Ball Crest + Outlined Arcade Title)
            YarnCrestEmblem(modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedArcadeText(
                text = stringResource(R.string.app_name),
                fontSize = 36.sp,
                fillColor = Color.White,
                outlineColor = CoralYarnDark,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = CoralYarnPrimary.copy(alpha = 0.12f),
                modifier = Modifier.border(1.dp, CoralYarnPrimary.copy(alpha = 0.25f), RoundedCornerShape(50)),
            ) {
                Text(
                    text = stringResource(R.string.home_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = CoralYarnDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Layered Studio Easel Showcase (Classic Knit + Ocean Reef overlapping with Current Active Centerpiece)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .height(184.dp),
                contentAlignment = Alignment.Center,
            ) {
                ShowcaseArtworkFrame(
                    level = classicPreviewLevel,
                    badgeText = "KNIT",
                    badgeColor = CoralYarnPrimary,
                    tiltDeg = -10f,
                    onClick = onLevelsClick,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 18.dp)
                        .size(134.dp),
                )

                ShowcaseArtworkFrame(
                    level = oceanPreviewLevel,
                    badgeText = "OCEAN",
                    badgeColor = OceanMidAzure,
                    tiltDeg = 10f,
                    onClick = onLevelsClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 18.dp)
                        .size(134.dp),
                )

                // Center Active Stage Spotlight
                ShowcaseArtworkFrame(
                    level = currentLevel,
                    badgeText = "LVL ${currentLevel.levelNumber}",
                    badgeColor = MintPlusGreen,
                    tiltDeg = 0f,
                    onClick = onPlayClick,
                    isFeatured = true,
                    modifier = Modifier.size(164.dp),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Hero PLAY Button with breathing pulse
            HomeArcadeButton(
                title = stringResource(R.string.nav_play),
                subtitle = "${stringResource(R.string.home_play_cta, currentLevel.levelNumber)} • ${currentLevel.title}",
                icon = Icons.Filled.PlayArrow,
                lightColor = Color(0xFF7BE86E),
                baseColor = MintPlusGreen,
                darkColor = MintPlusGreenDark,
                heightDp = 80.dp,
                showArrow = true,
                onClick = onPlayClick,
                testTagName = "home_play_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .scale(playPulse),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Levels Gallery Full-Width Card Button
            HomeArcadeButton(
                title = stringResource(R.string.nav_levels),
                subtitle = "${LevelCatalog.levels.size} Levels • Classic Knit & Ocean Reef",
                icon = Icons.Filled.GridView,
                lightColor = YarnBlueLight,
                baseColor = YarnBlue,
                darkColor = YarnBlueDark,
                heightDp = 68.dp,
                showArrow = true,
                onClick = onLevelsClick,
                testTagName = "home_levels_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Shop & Settings Side-by-Side Glossy Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HomeArcadeButton(
                    title = stringResource(R.string.nav_shop),
                    subtitle = "Coins & Packs",
                    icon = Icons.Filled.Storefront,
                    lightColor = YarnOrangeLight,
                    baseColor = YarnOrange,
                    darkColor = YarnOrangeDark,
                    heightDp = 68.dp,
                    showArrow = false,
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
                    heightDp = 68.dp,
                    showArrow = false,
                    onClick = onSettingsClick,
                    testTagName = "home_settings_button",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun YarnCrestEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.55f

        // Crossed wooden knitting needles behind yarn ball
        drawLine(
            color = Color(0xFF9C5E3B),
            start = Offset(w * 0.12f, h * 0.14f),
            end = Offset(w * 0.86f, h * 0.88f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color(0xFFCA8C66),
            start = Offset(w * 0.88f, h * 0.14f),
            end = Offset(w * 0.14f, h * 0.88f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )
        drawCircle(color = SunGoldTertiary, radius = 6.5f, center = Offset(w * 0.12f, h * 0.14f))
        drawCircle(color = SunGoldTertiary, radius = 6.5f, center = Offset(w * 0.88f, h * 0.14f))

        // Plump 3D coral yarn ball center
        val r = w * 0.30f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFB29E), CoralYarnPrimary, CoralYarnDark),
                center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                radius = r * 1.4f,
            ),
            radius = r,
            center = Offset(cx, cy),
        )
        // Wound yarn arcs
        drawArc(
            color = Color.White.copy(alpha = 0.48f),
            startAngle = 200f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f),
            size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 1.44f),
            style = Stroke(width = 3f, cap = StrokeCap.Round),
        )
        drawArc(
            color = CoralYarnDark.copy(alpha = 0.45f),
            startAngle = 15f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.68f, cy - r * 0.48f),
            size = androidx.compose.ui.geometry.Size(r * 1.36f, r * 1.1f),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round),
        )
        drawCircle(
            color = Color.White,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5f),
        )
    }
}

@Composable
private fun ShowcaseArtworkFrame(
    level: KnitLevelDefinition,
    badgeText: String,
    badgeColor: Color,
    tiltDeg: Float,
    onClick: () -> Unit,
    isFeatured: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardCream,
        shadowElevation = if (isFeatured) 10.dp else 5.dp,
        modifier = modifier
            .rotate(tiltDeg)
            .border(
                width = if (isFeatured) 3.dp else 2.dp,
                color = if (isFeatured) Color.White else SoftWheat,
                shape = RoundedCornerShape(24.dp),
            )
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(if (isFeatured) 9.dp else 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                if (level.themeStyle == BoardThemeStyle.OCEAN_REEF) {
                    MiniOceanPreviewCanvas(level = level, modifier = Modifier.fillMaxSize())
                } else {
                    MiniKnitPreviewCanvas(level = level, modifier = Modifier.fillMaxSize())
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp),
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = level.title,
                style = if (isFeatured) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
                color = DeepCocoa,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
    heightDp: Dp,
    showArrow: Boolean,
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
                .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = darkColor)
                .clip(RoundedCornerShape(22.dp))
                .background(darkColor),
        )

        // Glossy Top Button Face
        Box(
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
                .border(2.dp, Color.White.copy(alpha = 0.82f), RoundedCornerShape(20.dp)),
        ) {
            // Top Specular Gloss Highlight Strip
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(22.dp)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.22f)),
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (heightDp >= 76.dp) 46.dp else 40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(if (heightDp >= 76.dp) 28.dp else 23.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (heightDp >= 76.dp) 22.sp else 16.sp,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (showArrow) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}
