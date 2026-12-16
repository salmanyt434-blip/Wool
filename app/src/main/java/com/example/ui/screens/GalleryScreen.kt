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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LevelProgressEntity
import com.example.game.BoardThemeStyle
import com.example.game.KnitLevelDefinition
import com.example.game.LevelCatalog
import com.example.game.LevelCategory
import com.example.ui.components.MiniKnitPreviewCanvas
import com.example.ui.components.MiniOceanPreviewCanvas
import com.example.ui.theme.CardCream
import com.example.ui.theme.CoralYarnPrimary
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.OceanDeepTop
import com.example.ui.theme.OceanMidAzure
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.SunGoldTertiary
import com.example.ui.theme.WarmLinen

@Composable
fun GalleryScreen(
    progressList: List<LevelProgressEntity>,
    currentLevelNumber: Int,
    onSelectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by rememberSaveable { mutableStateOf(LevelCategory.ALL) }

    val progressMap = progressList.associateBy { it.levelNumber }
    val totalStars = progressList.sumOf { it.starsEarned }
    val maxStars = LevelCatalog.levels.size * 3

    val filteredLevels = if (selectedCategory == LevelCategory.ALL) {
        LevelCatalog.levels
    } else {
        LevelCatalog.levels.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MaterialTheme.colorScheme.background, WarmLinen),
                ),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.gallery_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepCocoa,
                )
                Text(
                    text = stringResource(R.string.gallery_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedCocoa,
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardCream,
                tonalElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Total Stars",
                        tint = SunGoldTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$totalStars / $maxStars",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepCocoa,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Style Category Filter Bar (Home & Rides, Fruits & Treats, Animals, Art & Space)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(LevelCategory.entries) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoralYarnPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = CardCream,
                        labelColor = DeepCocoa,
                    ),
                    modifier = Modifier.testTag("category_chip_${category.name}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedCategory == LevelCategory.ALL) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = OceanDeepTop,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(bottom = 10.dp)
                    .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .testTag("ocean_reef_showcase_banner")
                    .clickable(role = Role.Button) { selectedCategory = LevelCategory.OCEAN_REEF },
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(OceanDeepTop, OceanMidAzure),
                            ),
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ocean_showcase_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = SunGoldTertiary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Octopus, Starfish, Jellyfish, Seahorse & Whale Cove",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintPlusGreen,
                    ) {
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .weight(1f),
        ) {
            items(filteredLevels, key = { it.levelNumber }) { level ->
                val progress = progressMap[level.levelNumber]
                val isUnlocked = progress?.isUnlocked ?: (level.levelNumber <= 5 || level.levelNumber >= 17)
                val isCompleted = progress?.isCompleted ?: false
                val stars = progress?.starsEarned ?: 0
                val isCurrent = level.levelNumber == currentLevelNumber

                FramedKnitLevelCard(
                    level = level,
                    isUnlocked = isUnlocked,
                    isCompleted = isCompleted,
                    isCurrent = isCurrent,
                    stars = stars,
                    onClick = { if (isUnlocked) onSelectLevel(level.levelNumber) },
                )
            }
        }
    }
}

@Composable
private fun FramedKnitLevelCard(
    level: KnitLevelDefinition,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isCurrent: Boolean,
    stars: Int,
    onClick: () -> Unit,
) {
    val tilt = if (level.levelNumber % 2 == 0) 1.5f else -1.5f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardCream,
        shadowElevation = if (isUnlocked) 5.dp else 1.dp,
        modifier = Modifier
            .rotate(tilt)
            .border(
                width = if (isCurrent) 3.dp else 2.dp,
                color = if (isCurrent) CoralYarnPrimary else SoftWheat,
                shape = RoundedCornerShape(22.dp),
            )
            .testTag("level_card_${level.levelNumber}")
            .clickable(enabled = isUnlocked, role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmLinen),
            ) {
                if (level.themeStyle == BoardThemeStyle.OCEAN_REEF) {
                    MiniOceanPreviewCanvas(
                        level = level,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    MiniKnitPreviewCanvas(
                        level = level,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                if (!isUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CardCream),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(R.string.locked_level),
                                tint = MutedCocoa,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                } else if (isCompleted) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Completed",
                        tint = MintPlusGreen,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = level.badgeColor.base,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                ) {
                    Text(
                        text = "#${level.levelNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = level.title,
                style = MaterialTheme.typography.titleMedium,
                color = DeepCocoa,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = level.category.title,
                style = MaterialTheme.typography.labelMedium,
                color = MutedCocoa,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (s in 1..3) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (s <= stars) SunGoldTertiary else SoftWheat,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
