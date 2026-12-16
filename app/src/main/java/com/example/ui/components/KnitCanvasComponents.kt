package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FlyingStrand
import com.example.game.KnitCell
import com.example.game.KnitLevelDefinition
import com.example.game.SpoolItem
import com.example.game.YarnColor
import com.example.ui.theme.CardCream
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.SunGoldTertiary
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.YarnBrown
import com.example.ui.theme.YarnBrownDark

@Composable
fun KnitTapestryCanvas(
    rows: Int,
    cols: Int,
    cells: List<KnitCell>,
    flyingStrands: List<FlyingStrand>,
    totalSlots: Int,
    onTapColor: ((YarnColor) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val now = remember(flyingStrands) { System.currentTimeMillis() }

    val tapMod = if (onTapColor != null) {
        Modifier.pointerInput(rows, cols, cells) {
            detectTapGestures { offset ->
                if (rows <= 0 || cols <= 0 || size.width <= 0 || size.height <= 0) return@detectTapGestures
                val col = ((offset.x / size.width) * cols).toInt().coerceIn(0, cols - 1)
                val row = ((offset.y / size.height) * rows).toInt().coerceIn(0, rows - 1)
                val tappedCell = cells.firstOrNull { !it.isUnraveled && it.row == row && it.col == col }
                    ?: cells.firstOrNull {
                        !it.isUnraveled &&
                            kotlin.math.abs(it.row - row) <= 1 &&
                            kotlin.math.abs(it.col - col) <= 1
                    }
                if (tappedCell != null) {
                    onTapColor(tappedCell.color)
                }
            }
        }
    } else {
        Modifier
    }

    // Warm stitched craft frame around the tapestry
    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(26.dp), ambientColor = DeepCocoa.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFCF5), WarmLinen),
                ),
            )
            .border(
                width = 4.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, SoftWheat, YarnBrown.copy(alpha = 0.45f)),
                ),
                shape = RoundedCornerShape(26.dp),
            )
            .padding(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .then(tapMod),
        ) {
            if (rows <= 0 || cols <= 0) return@Canvas
            val cellW = size.width / cols.toFloat()
            val cellH = size.height / rows.toFloat()

            // Soft linen canvas weave behind unraveled areas
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFAF0DC), Color(0xFFF1E0C1)),
                ),
            )
            val gridColor = SoftWheat.copy(alpha = 0.45f)
            for (r in 0..rows) {
                val y = r * cellH
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }
            for (c in 0..cols) {
                val x = c * cellW
                drawLine(gridColor.copy(alpha = 0.25f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.8f)
            }

            // Draw lush, plump, interlocking V-shaped knit wool stitches
            for (cell in cells) {
                if (cell.isUnraveled) continue
                drawKnitStitch(
                    x = cell.col * cellW,
                    y = cell.row * cellH,
                    w = cellW,
                    h = cellH,
                    color = cell.color,
                )
            }

            // Draw flowing 3-ply yarn ribbons & golden sparkles as stitches peel off
            for (strand in flyingStrands) {
                val age = ((now - strand.createdAtMs).coerceIn(0L, 360L)) / 360f
                val startX = (strand.fromCol + 0.5f) * cellW
                val startY = (strand.fromRow + 0.5f) * cellH
                val slotRatio = (strand.toSlotIndex + 0.5f) / totalSlots.coerceAtLeast(1)
                val endX = size.width * slotRatio
                val endY = size.height + 28f

                val ctrlX = (startX + endX) * 0.5f + if (strand.toSlotIndex % 2 == 0) 28f else -28f
                val ctrlY = (startY + endY) * 0.52f

                val path = Path().apply {
                    moveTo(startX, startY)
                    quadraticTo(ctrlX, ctrlY, endX, endY)
                }

                val alpha = (1f - age * 0.30f).coerceIn(0.30f, 1f)
                drawPath(
                    path = path,
                    color = strand.color.dark.copy(alpha = alpha * 0.55f),
                    style = Stroke(width = 11f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = path,
                    color = strand.color.base.copy(alpha = alpha),
                    style = Stroke(width = 7f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = path,
                    color = strand.color.light.copy(alpha = alpha * 0.90f),
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round),
                )

                if (age < 0.65f) {
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - age) * 0.9f),
                        radius = (cellW * 0.36f) * (1f + age * 0.8f),
                        center = Offset(startX, startY),
                    )
                }
            }
        }
    }
}

@Composable
fun MiniKnitPreviewCanvas(
    level: KnitLevelDefinition,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val rows = level.rows
        val cols = level.cols
        if (rows <= 0 || cols <= 0) return@Canvas
        val cellW = size.width / cols.toFloat()
        val cellH = size.height / rows.toFloat()

        for (r in 0 until rows) {
            val rowStr = level.patternRows[r]
            for (c in 0 until cols) {
                val color = level.palette[rowStr[c]] ?: YarnColor.CREAM
                drawKnitStitch(
                    x = c * cellW,
                    y = r * cellH,
                    w = cellW,
                    h = cellH,
                    color = color,
                    simplified = true,
                )
            }
        }
    }
}

private fun DrawScope.drawKnitStitch(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    color: YarnColor,
    simplified: Boolean = false,
) {
    // Plump interlocking V-stitch so adjacent stitches weave together like real wool knitting
    val cx = x + w * 0.5f
    val padX = w * 0.12f
    val topY = y - h * 0.02f
    val botY = y + h * 0.94f
    val loopStroke = (w * 0.42f).coerceAtLeast(2.4f)

    if (!simplified) {
        // Deep crease shadow underneath the wool loops for 3D knit depth
        drawLine(
            color = color.dark.copy(alpha = 0.78f),
            start = Offset(x + padX, topY + h * 0.14f),
            end = Offset(cx, botY + h * 0.12f),
            strokeWidth = loopStroke * 1.06f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color.dark.copy(alpha = 0.78f),
            start = Offset(x + w - padX, topY + h * 0.14f),
            end = Offset(cx, botY + h * 0.12f),
            strokeWidth = loopStroke * 1.06f,
            cap = StrokeCap.Round,
        )
    }

    // Left plump yarn leg
    drawLine(
        color = color.base,
        start = Offset(x + padX, topY + h * 0.08f),
        end = Offset(cx - w * 0.03f, botY),
        strokeWidth = loopStroke * 0.90f,
        cap = StrokeCap.Round,
    )
    // Right plump yarn leg
    drawLine(
        color = color.base,
        start = Offset(x + w - padX, topY + h * 0.08f),
        end = Offset(cx + w * 0.03f, botY),
        strokeWidth = loopStroke * 0.90f,
        cap = StrokeCap.Round,
    )

    if (!simplified) {
        // Soft woolen highlight sheen on the upper curve of both legs
        drawLine(
            color = color.light.copy(alpha = 0.62f),
            start = Offset(x + padX + w * 0.05f, topY + h * 0.10f),
            end = Offset(cx - w * 0.09f, botY - h * 0.24f),
            strokeWidth = (loopStroke * 0.30f).coerceAtLeast(1.1f),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color.light.copy(alpha = 0.45f),
            start = Offset(x + w - padX - w * 0.05f, topY + h * 0.10f),
            end = Offset(cx + w * 0.09f, botY - h * 0.24f),
            strokeWidth = (loopStroke * 0.25f).coerceAtLeast(1f),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun YarnSpool3D(
    spool: SpoolItem,
    isInteractive: Boolean,
    isRolling: Boolean = false,
    isHighlighted: Boolean = false,
    sizeDp: Dp = 62.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    testTagName: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "spoolRoll")
    val rollPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rollPhase",
    )
    val rollPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "rollPulse",
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && isInteractive) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "spoolScale",
    )

    val effectiveScale = when {
        isRolling || isHighlighted -> pressScale * rollPulse
        else -> pressScale
    }

    val clickableMod = if (isInteractive && onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    val tagMod = if (testTagName != null) Modifier.testTag(testTagName) else Modifier

    Box(
        modifier = modifier
            .then(tagMod)
            .size(width = sizeDp, height = sizeDp * 1.14f)
            .scale(effectiveScale)
            .then(clickableMod)
            .semantics {
                contentDescription = "${spool.color.label} spool with ${spool.displayNumber} stitches"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val alpha = if (isInteractive || isRolling) 1f else 0.76f
            val baseColor = spool.color.base.copy(alpha = alpha)
            val darkColor = spool.color.dark.copy(alpha = alpha)
            val lightColor = spool.color.light.copy(alpha = alpha)

            if (isRolling || isHighlighted) {
                drawOval(
                    color = SunGoldTertiary.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.02f, h * 0.01f),
                    size = Size(w * 0.96f, h * 0.96f),
                    style = Stroke(width = 5.5f),
                )
            }

            // Soft contact shadow
            drawOval(
                color = YarnBrownDark.copy(alpha = 0.24f * alpha),
                topLeft = Offset(w * 0.11f, h * 0.81f),
                size = Size(w * 0.78f, h * 0.17f),
            )

            // Bottom bobbin flange (bevel + face)
            drawOval(
                color = darkColor,
                topLeft = Offset(w * 0.09f, h * 0.68f),
                size = Size(w * 0.82f, h * 0.25f),
            )
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(lightColor, baseColor),
                    startY = h * 0.61f,
                    endY = h * 0.86f,
                ),
                topLeft = Offset(w * 0.09f, h * 0.62f),
                size = Size(w * 0.82f, h * 0.24f),
            )

            // Plump coiled wool barrel (waist shrinks slightly as stitches unwind!)
            val barrelInset = (1f - spool.fillFraction).coerceIn(0f, 1f) * 0.06f
            val barrelLeft = w * (0.20f + barrelInset)
            val barrelWidth = w * (0.60f - barrelInset * 2f)
            val barrelTop = h * 0.25f
            val barrelHeight = h * 0.49f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(darkColor, baseColor, lightColor, baseColor, darkColor),
                    startX = barrelLeft,
                    endX = barrelLeft + barrelWidth,
                ),
                topLeft = Offset(barrelLeft, barrelTop),
                size = Size(barrelWidth, barrelHeight),
                cornerRadius = CornerRadius(18f, 18f),
            )

            // Coiled wool strand arcs wrapping around barrel
            val phaseOffset = if (isRolling) rollPhase else 0f
            val coilCount = 6
            for (i in 0 until coilCount) {
                val frac = ((i.toFloat() / coilCount) + phaseOffset) % 1f
                val ly = barrelTop + 4f + (barrelHeight - 8f) * frac
                drawLine(
                    color = darkColor.copy(alpha = 0.36f),
                    start = Offset(barrelLeft + 3f, ly),
                    end = Offset(barrelLeft + barrelWidth - 3f, ly + 3f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = lightColor.copy(alpha = if (isRolling) 0.62f else 0.38f),
                    start = Offset(barrelLeft + barrelWidth * 0.22f, ly - 1.2f),
                    end = Offset(barrelLeft + barrelWidth * 0.68f, ly + 0.8f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
            }

            // Ambient under-flange shadow on top of wound yarn
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.22f * alpha), Color.Transparent),
                    startY = barrelTop,
                    endY = barrelTop + barrelHeight * 0.28f,
                ),
                topLeft = Offset(barrelLeft, barrelTop),
                size = Size(barrelWidth, barrelHeight * 0.28f),
            )

            // Top flange bevel + face
            drawOval(
                color = darkColor,
                topLeft = Offset(w * 0.07f, h * 0.11f),
                size = Size(w * 0.86f, h * 0.33f),
            )
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(lightColor, baseColor),
                    startY = h * 0.03f,
                    endY = h * 0.36f,
                ),
                topLeft = Offset(w * 0.07f, h * 0.03f),
                size = Size(w * 0.86f, h * 0.32f),
            )

            // Inner rim & glossy highlight
            drawOval(
                color = Color.White.copy(alpha = 0.36f * alpha),
                topLeft = Offset(w * 0.18f, h * 0.06f),
                size = Size(w * 0.64f, h * 0.14f),
            )

            if (isRolling) {
                drawArc(
                    color = SunGoldTertiary,
                    startAngle = rollPhase * 360f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.07f, h * 0.03f),
                    size = Size(w * 0.86f, h * 0.32f),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                )
            }
        }

        OutlinedArcadeText(
            text = spool.displayNumber.toString(),
            fontSize = if (sizeDp >= 58.dp) 15.sp else 13.sp,
            fillColor = Color.White,
            outlineColor = DeepCocoa,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = sizeDp * 0.04f),
        )
    }
}

@Composable
fun OutlinedArcadeText(
    text: String,
    fontSize: TextUnit,
    fillColor: Color = Color.White,
    outlineColor: Color = DeepCocoa,
    modifier: Modifier = Modifier,
) {
    val style = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize,
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = style.copy(
                color = outlineColor,
                drawStyle = Stroke(width = 7f, join = StrokeJoin.Round),
            ),
        )
        Text(
            text = text,
            style = style.copy(color = fillColor),
        )
    }
}

@Composable
fun TutorialHandOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "tutorialHand")
    val bounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "handBounce",
    )

    Box(
        modifier = modifier
            .offset(y = bounce.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
                .border(2.dp, Color.White, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.TouchApp,
                contentDescription = "Tap front spool",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
