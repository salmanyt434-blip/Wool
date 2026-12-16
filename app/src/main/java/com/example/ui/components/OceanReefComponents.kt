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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ActiveSlot
import com.example.game.FlyingStrand
import com.example.game.KnitCell
import com.example.game.KnitLevelDefinition
import com.example.game.SpoolItem
import com.example.game.TrayShape
import com.example.game.YarnColor
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MintPlusGreenDark
import com.example.ui.theme.OceanCenterGlow
import com.example.ui.theme.OceanCoralSilhouette
import com.example.ui.theme.OceanDeepBottom
import com.example.ui.theme.OceanDeepTop
import com.example.ui.theme.OceanFishSilhouette
import com.example.ui.theme.OceanMidAzure
import com.example.ui.theme.SunGoldTertiary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun OceanReefBackdrop(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "oceanSwim")
    val drift by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "fishDrift",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep cobalt -> azure -> mid ocean glow -> deep cobalt bottom gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    OceanDeepTop,
                    OceanMidAzure,
                    OceanCenterGlow.copy(alpha = 0.88f),
                    OceanMidAzure,
                    OceanDeepBottom,
                ),
            ),
        )

        // Soft underwater sunbeam glow behind centerpiece & spindle rail
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF82D0FF).copy(alpha = 0.34f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.5f, h * 0.38f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.5f, h * 0.38f),
        )

        // Swimming fish silhouettes across mid-ocean
        drawFishSilhouette(Offset(w * 0.14f + drift * 12f, h * 0.50f), 26f, -0.35f)
        drawFishSilhouette(Offset(w * 0.22f + drift * 8f, h * 0.56f), 18f, -0.25f)
        drawFishSilhouette(Offset(w * 0.12f - drift * 10f, h * 0.63f), 22f, -0.40f)
        drawFishSilhouette(Offset(w * 0.85f - drift * 14f, h * 0.44f), 32f, 0.30f)
        drawFishSilhouette(Offset(w * 0.90f + drift * 9f, h * 0.57f), 26f, 0.45f)
        drawFishSilhouette(Offset(w * 0.78f - drift * 7f, h * 0.67f), 20f, 0.20f)

        // Coral reef silhouettes framing corners
        drawCoralBranchSilhouette(Offset(w * 0.02f, h * 0.04f), scale = w * 0.24f, flipY = true)
        drawCoralBranchSilhouette(Offset(w * 0.98f, h * 0.06f), scale = -w * 0.26f, flipY = true)
        drawCoralBranchSilhouette(Offset(w * 0.04f, h * 0.96f), scale = w * 0.28f, flipY = false)
        drawCoralBranchSilhouette(Offset(w * 0.96f, h * 0.95f), scale = -w * 0.26f, flipY = false)
    }
}

private fun DrawScope.drawFishSilhouette(center: Offset, length: Float, tiltAngle: Float) {
    val cosA = cos(tiltAngle)
    val sinA = sin(tiltAngle)
    fun pt(lx: Float, ly: Float): Offset = Offset(
        center.x + lx * cosA - ly * sinA,
        center.y + lx * sinA + ly * cosA,
    )
    val path = Path().apply {
        moveTo(pt(length * 0.6f, 0f).x, pt(length * 0.6f, 0f).y)
        quadraticTo(pt(0f, -length * 0.35f).x, pt(0f, -length * 0.35f).y, pt(-length * 0.5f, -length * 0.1f).x, pt(-length * 0.5f, -length * 0.1f).y)
        lineTo(pt(-length * 0.85f, -length * 0.32f).x, pt(-length * 0.85f, -length * 0.32f).y)
        lineTo(pt(-length * 0.72f, 0f).x, pt(-length * 0.72f, 0f).y)
        lineTo(pt(-length * 0.85f, length * 0.32f).x, pt(-length * 0.85f, length * 0.32f).y)
        lineTo(pt(-length * 0.5f, length * 0.1f).x, pt(-length * 0.5f, length * 0.1f).y)
        quadraticTo(pt(0f, length * 0.35f).x, pt(0f, length * 0.35f).y, pt(length * 0.6f, 0f).x, pt(length * 0.6f, 0f).y)
        close()
    }
    drawPath(path, color = OceanFishSilhouette.copy(alpha = 0.42f))
}

private fun DrawScope.drawCoralBranchSilhouette(origin: Offset, scale: Float, flipY: Boolean) {
    val sy = if (flipY) 1f else -1f
    val color = OceanCoralSilhouette.copy(alpha = 0.48f)
    val branches = listOf(
        listOf(Offset(0f, 0f), Offset(0.28f, 0.34f), Offset(0.42f, 0.68f)),
        listOf(Offset(0.22f, 0.28f), Offset(0.62f, 0.46f), Offset(0.86f, 0.60f)),
        listOf(Offset(0.32f, 0.48f), Offset(0.18f, 0.84f)),
        listOf(Offset(0.55f, 0.42f), Offset(0.66f, 0.16f)),
    )
    branches.forEach { pts ->
        val path = Path().apply {
            moveTo(origin.x + pts[0].x * scale, origin.y + pts[0].y * kotlin.math.abs(scale) * sy)
            for (i in 1 until pts.size) {
                lineTo(origin.x + pts[i].x * scale, origin.y + pts[i].y * kotlin.math.abs(scale) * sy)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = kotlin.math.abs(scale) * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun OceanCrochetArtworkCanvas(
    rows: Int,
    cols: Int,
    cells: List<KnitCell>,
    flyingStrands: List<FlyingStrand>,
    totalSlots: Int,
    baseTint: Color,
    onTapColor: ((YarnColor) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val now = remember(flyingStrands) { System.currentTimeMillis() }

    val tapMod = if (onTapColor != null) {
        Modifier.pointerInput(rows, cols, cells) {
            detectTapGestures { offset ->
                if (rows <= 0 || cols <= 0 || size.width <= 0 || size.height <= 0) return@detectTapGestures
                val padX = size.width * 0.05f
                val drawW = size.width * 0.90f
                val drawH = size.height * 0.94f
                val col = (((offset.x - padX) / drawW) * cols).toInt().coerceIn(0, cols - 1)
                val row = (((offset.y - size.height * 0.02f) / drawH) * rows).toInt().coerceIn(0, rows - 1)
                val tapped = cells.firstOrNull { !it.isUnraveled && it.row == row && it.col == col }
                    ?: cells.firstOrNull {
                        !it.isUnraveled &&
                            kotlin.math.abs(it.row - row) <= 2 &&
                            kotlin.math.abs(it.col - col) <= 2
                    }
                if (tapped != null) onTapColor(tapped.color)
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .then(tapMod),
    ) {
        if (rows <= 0 || cols <= 0) return@Canvas
        val padX = size.width * 0.05f
        val padY = size.height * 0.02f
        val drawW = size.width * 0.90f
        val drawH = size.height * 0.94f
        val cellW = drawW / cols.toFloat()
        val cellH = drawH / rows.toFloat()

        // Oval crochet reef base pedestal under bottom rows
        drawOval(
            color = Color.Black.copy(alpha = 0.22f),
            topLeft = Offset(size.width * 0.14f, size.height * 0.81f),
            size = Size(size.width * 0.72f, size.height * 0.18f),
        )
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(baseTint.copy(alpha = 0.55f), baseTint.copy(alpha = 0.28f)),
            ),
            topLeft = Offset(size.width * 0.16f, size.height * 0.79f),
            size = Size(size.width * 0.68f, size.height * 0.17f),
        )

        // Outer white fuzzy amigurumi halo behind active stitches
        val haloRadius = maxOf(cellW, cellH) * 0.86f
        for (cell in cells) {
            if (cell.isUnraveled) continue
            val cx = padX + (cell.col + 0.5f) * cellW
            val cy = padY + (cell.row + 0.5f) * cellH
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = haloRadius,
                center = Offset(cx, cy),
            )
        }

        // Plush 3D crochet pearl beads
        for (cell in cells) {
            if (cell.isUnraveled) continue
            drawCrochetBeadStitch(
                x = padX + cell.col * cellW,
                y = padY + cell.row * cellH,
                w = cellW,
                h = cellH,
                color = cell.color,
            )
        }

        // Flowing yarn strands peeling down into horizontal spindles
        for (strand in flyingStrands) {
            val age = ((now - strand.createdAtMs).coerceIn(0L, 360L)) / 360f
            val startX = padX + (strand.fromCol + 0.5f) * cellW
            val startY = padY + (strand.fromRow + 0.5f) * cellH
            val slotRatio = (strand.toSlotIndex + 0.5f) / totalSlots.coerceAtLeast(1)
            val endX = size.width * (0.10f + 0.80f * slotRatio)
            val endY = size.height + 24f

            val ctrlX = (startX + endX) * 0.5f + if (strand.toSlotIndex % 2 == 0) 24f else -24f
            val ctrlY = (startY + endY) * 0.55f

            val path = Path().apply {
                moveTo(startX, startY)
                quadraticTo(ctrlX, ctrlY, endX, endY)
            }
            val alpha = (1f - age * 0.28f).coerceIn(0.35f, 1f)
            drawPath(path, color = strand.color.dark.copy(alpha = alpha * 0.6f), style = Stroke(width = 10f, cap = StrokeCap.Round))
            drawPath(path, color = strand.color.base.copy(alpha = alpha), style = Stroke(width = 6.5f, cap = StrokeCap.Round))
            drawPath(path, color = strand.color.light.copy(alpha = alpha * 0.9f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))

            if (age < 0.65f) {
                drawCircle(
                    color = Color.White.copy(alpha = (1f - age) * 0.92f),
                    radius = (cellW * 0.42f) * (1f + age * 0.8f),
                    center = Offset(startX, startY),
                )
            }
        }
    }
}

@Composable
fun MiniOceanPreviewCanvas(
    level: KnitLevelDefinition,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(OceanDeepTop, OceanMidAzure, OceanDeepBottom),
            ),
        )
        val rows = level.rows
        val cols = level.cols
        if (rows <= 0 || cols <= 0) return@Canvas
        val pad = size.width * 0.06f
        val cellW = (size.width - pad * 2f) / cols.toFloat()
        val cellH = (size.height - pad * 2f) / rows.toFloat()

        for (r in 0 until rows) {
            val rowStr = level.patternRows[r]
            for (c in 0 until cols) {
                val ch = rowStr[c]
                if (ch == '.') continue
                val color = level.palette[ch] ?: YarnColor.CREAM
                drawCrochetBeadStitch(
                    x = pad + c * cellW,
                    y = pad + r * cellH,
                    w = cellW,
                    h = cellH,
                    color = color,
                    simplified = true,
                )
            }
        }
    }
}

private fun DrawScope.drawCrochetBeadStitch(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    color: YarnColor,
    simplified: Boolean = false,
) {
    val cx = x + w * 0.5f
    val cy = y + h * 0.5f
    val rx = w * 0.54f
    val ry = h * 0.54f

    if (!simplified) {
        // Dark crochet loop crease underneath
        drawOval(
            color = color.dark,
            topLeft = Offset(cx - rx * 0.98f, cy - ry * 0.72f),
            size = Size(rx * 1.96f, ry * 1.72f),
        )
    }
    // Plush crochet yarn bead body
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(color.light, color.base, color.dark),
            center = Offset(cx - rx * 0.25f, cy - ry * 0.28f),
            radius = maxOf(rx, ry) * 1.35f,
        ),
        topLeft = Offset(cx - rx * 0.94f, cy - ry * 0.88f),
        size = Size(rx * 1.88f, ry * 1.66f),
    )

    if (!simplified) {
        // Diagonal twisted single-crochet ridge highlight
        drawLine(
            color = Color.White.copy(alpha = 0.34f),
            start = Offset(cx - rx * 0.38f, cy - ry * 0.35f),
            end = Offset(cx + rx * 0.24f, cy - ry * 0.08f),
            strokeWidth = (w * 0.16f).coerceAtLeast(1.2f),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun OceanHorizontalSpindleDock(
    slots: List<ActiveSlot>,
    onUnlockExtraSlot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primarySlots = slots.take(4)
    val extraSlot = slots.getOrNull(4)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Translucent frosted rail holding 4 horizontal cylindrical yarn spindles
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color(0xFF91C8FF).copy(alpha = 0.22f),
                        ),
                    ),
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                primarySlots.forEach { slot ->
                    HorizontalWindingSpindle(
                        slot = slot,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 5th horizontal white spare roller bar underneath (unlocks +1 winding slot!)
        if (extraSlot != null) {
            if (!extraSlot.isUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.64f)
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("unlock_plus_one_slot")
                        .clickable(role = Role.Button, onClick = onUnlockExtraSlot),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                    ) {
                        val w = size.width
                        val h = size.height
                        // End flanges of white spare roller
                        drawRoundRect(
                            color = Color(0xFFD5E3F5),
                            topLeft = Offset(0f, 0f),
                            size = Size(12f, h),
                            cornerRadius = CornerRadius(5f, 5f),
                        )
                        drawRoundRect(
                            color = Color(0xFFD5E3F5),
                            topLeft = Offset(w - 12f, 0f),
                            size = Size(12f, h),
                            cornerRadius = CornerRadius(5f, 5f),
                        )
                        // Segmented glossy white cylindrical bar
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White, Color(0xFFE3EEFC), Color(0xFFB4C9E5)),
                            ),
                            topLeft = Offset(10f, h * 0.16f),
                            size = Size(w - 20f, h * 0.68f),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                        val segments = 8
                        val segW = (w - 20f) / segments
                        for (i in 1 until segments) {
                            val sx = 10f + i * segW
                            drawLine(
                                color = Color(0xFFB5C7E0),
                                start = Offset(sx, h * 0.16f),
                                end = Offset(sx, h * 0.84f),
                                strokeWidth = 2f,
                            )
                        }
                    }

                    // Glossy "+1" emerald pill badge centered on the white roller
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintPlusGreen,
                        shadowElevation = 4.dp,
                        modifier = Modifier.border(1.5.dp, Color.White, RoundedCornerShape(50)),
                    ) {
                        Text(
                            text = "+1  AD / 150",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        )
                    }
                }
            } else {
                HorizontalWindingSpindle(
                    slot = extraSlot,
                    modifier = Modifier
                        .fillMaxWidth(0.54f)
                        .height(50.dp),
                )
            }
        }
    }
}

@Composable
private fun HorizontalWindingSpindle(
    slot: ActiveSlot,
    modifier: Modifier = Modifier,
) {
    val spool = slot.spool
    val infiniteTransition = rememberInfiniteTransition(label = "horizRoll")
    val rollPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "horizPhase",
    )

    val tagMod = if (spool != null) Modifier.testTag("dock_spool_${slot.index}") else Modifier

    Box(
        modifier = modifier.then(tagMod),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val base = spool?.color?.base ?: Color(0xFFDCEBFF)
            val dark = spool?.color?.dark ?: Color(0xFF7CA4D6)
            val light = spool?.color?.light ?: Color.White

            val axleY = h * 0.34f
            val axleH = h * 0.32f
            val flangeW = w * 0.10f
            val leftFlangeX = w * 0.06f
            val rightFlangeX = w * 0.84f

            // Support pins underneath spindle seated onto the glass bar
            drawRoundRect(
                color = dark.copy(alpha = 0.85f),
                topLeft = Offset(leftFlangeX + flangeW * 0.25f, axleY + axleH * 0.6f),
                size = Size(flangeW * 0.55f, h * 0.34f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                color = dark.copy(alpha = 0.85f),
                topLeft = Offset(rightFlangeX + flangeW * 0.20f, axleY + axleH * 0.6f),
                size = Size(flangeW * 0.55f, h * 0.34f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawOval(
                color = light.copy(alpha = 0.7f),
                topLeft = Offset(leftFlangeX, h * 0.80f),
                size = Size(flangeW, h * 0.14f),
            )
            drawOval(
                color = light.copy(alpha = 0.7f),
                topLeft = Offset(rightFlangeX, h * 0.80f),
                size = Size(flangeW, h * 0.14f),
            )

            // Horizontal axle cylinder
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(light, base, dark),
                    startY = axleY,
                    endY = axleY + axleH,
                ),
                topLeft = Offset(leftFlangeX + flangeW * 0.7f, axleY),
                size = Size(rightFlangeX - leftFlangeX - flangeW * 0.4f, axleH),
                cornerRadius = CornerRadius(8f, 8f),
            )

            // Left & right cylindrical end flanges
            drawRoundRect(
                brush = Brush.verticalGradient(colors = listOf(light, base, dark)),
                topLeft = Offset(leftFlangeX, h * 0.16f),
                size = Size(flangeW, h * 0.66f),
                cornerRadius = CornerRadius(7f, 7f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(colors = listOf(light, base, dark)),
                topLeft = Offset(rightFlangeX, h * 0.16f),
                size = Size(flangeW, h * 0.66f),
                cornerRadius = CornerRadius(7f, 7f),
            )

            // Coiled yarn rings winding across the horizontal axle
            if (spool != null) {
                val woundFraction = (1f - spool.fillFraction).coerceIn(0.22f, 1f)
                val maxCoils = 8
                val visibleCoils = (woundFraction * maxCoils).roundToInt().coerceAtLeast(2)
                val usableW = (rightFlangeX - (leftFlangeX + flangeW)).coerceAtLeast(10f)
                val coilStep = usableW / maxCoils
                val coilW = (coilStep * 0.84f).coerceAtLeast(4f)
                for (i in 0 until visibleCoils) {
                    val shift = if (slot.isRolling) rollPhase * 3.5f else 0f
                    val cx = leftFlangeX + flangeW + i * coilStep + shift
                    if (cx + coilW > rightFlangeX) break
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(light, base, dark),
                            startY = h * 0.17f,
                            endY = h * 0.80f,
                        ),
                        topLeft = Offset(cx, h * 0.18f),
                        size = Size(coilW, h * 0.60f),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.42f),
                        start = Offset(cx + coilW * 0.35f, h * 0.22f),
                        end = Offset(cx + coilW * 0.35f, h * 0.44f),
                        strokeWidth = 1.6f,
                        cap = StrokeCap.Round,
                    )
                }

                if (slot.isRolling) {
                    drawRoundRect(
                        color = SunGoldTertiary,
                        topLeft = Offset(leftFlangeX - 2f, h * 0.12f),
                        size = Size(rightFlangeX + flangeW - leftFlangeX + 4f, h * 0.74f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 3f),
                    )
                }
            }
        }

        if (spool != null) {
            OutlinedArcadeText(
                text = spool.displayNumber.toString(),
                fontSize = 12.sp,
                fillColor = Color.White,
                outlineColor = DeepCocoa,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
fun OceanShapedTrayBoard(
    trayShape: TrayShape,
    columns: List<List<SpoolItem>>,
    showTutorialHand: Boolean,
    highlightedColumnIndex: Int?,
    onTapFrontSpool: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstNonEmptyCol = columns.indexOfFirst { it.isNotEmpty() }
    val anchors = remember(trayShape) { trayAnchorsForShape(trayShape) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val boardW = constraints.maxWidth.toFloat()
        val boardH = constraints.maxHeight.toFloat()

        // Translucent layered geometric tray backdrop matching each Ocean Reef screenshot
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawShapedTrayPlate(trayShape)
        }

        // Stacked top-down spools positioned at the 5 geometric tray nodes
        for (colIdx in 0 until 5) {
            val colSpools = columns.getOrNull(colIdx).orEmpty()
            val anchor = anchors.getOrElse(colIdx) { Offset(0.5f, 0.5f) }
            val centerPxX = boardW * anchor.x
            val centerPxY = boardH * anchor.y

            // Render back-to-front so depth 2 & 1 peek cleanly beneath front depth 0 spool
            val maxDepthShow = minOf(colSpools.size - 1, 2)
            for (depth in maxDepthShow downTo 0) {
                val spool = colSpools[depth]
                val isFront = depth == 0
                val spoolSizeDp = if (isFront) 60.dp else 50.dp
                val yPeekDp = depth * 13

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            val halfPx = with(this) { (spoolSizeDp / 2).toPx() }
                            val yShift = with(this) { yPeekDp.dp.toPx() }
                            IntOffset(
                                x = (centerPxX - halfPx).roundToInt(),
                                y = (centerPxY - halfPx + yShift).roundToInt(),
                            )
                        },
                ) {
                    StackedTopDownSpool(
                        spool = spool,
                        isFront = isFront,
                        isHighlighted = isFront && highlightedColumnIndex == colIdx,
                        sizeDp = spoolSizeDp,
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

private fun trayAnchorsForShape(trayShape: TrayShape): List<Offset> = when (trayShape) {
    TrayShape.PENTAGON_REEF -> listOf(
        Offset(0.50f, 0.22f),
        Offset(0.22f, 0.44f),
        Offset(0.78f, 0.44f),
        Offset(0.32f, 0.75f),
        Offset(0.68f, 0.75f),
    )
    TrayShape.STAR_REEF -> listOf(
        Offset(0.50f, 0.18f),
        Offset(0.20f, 0.42f),
        Offset(0.80f, 0.42f),
        Offset(0.50f, 0.54f),
        Offset(0.32f, 0.80f).let { Offset(0.50f, 0.82f) }, // clean center-bottom tip
    ).let {
        listOf(
            Offset(0.50f, 0.18f),
            Offset(0.22f, 0.42f),
            Offset(0.78f, 0.42f),
            Offset(0.28f, 0.76f),
            Offset(0.72f, 0.76f),
        )
    }
    TrayShape.SHIP_ANCHOR -> listOf(
        Offset(0.50f, 0.20f),
        Offset(0.22f, 0.38f),
        Offset(0.78f, 0.38f),
        Offset(0.35f, 0.68f),
        Offset(0.65f, 0.68f),
    )
    TrayShape.FISH_REEF -> listOf(
        Offset(0.42f, 0.22f),
        Offset(0.20f, 0.50f),
        Offset(0.52f, 0.50f),
        Offset(0.80f, 0.46f),
        Offset(0.45f, 0.78f),
    )
    TrayShape.PETAL_CIRCLES -> listOf(
        Offset(0.50f, 0.22f),
        Offset(0.23f, 0.49f),
        Offset(0.50f, 0.50f),
        Offset(0.77f, 0.49f),
        Offset(0.50f, 0.78f),
    )
    TrayShape.GRID_COLUMNS -> listOf(
        Offset(0.14f, 0.28f),
        Offset(0.32f, 0.28f),
        Offset(0.50f, 0.28f),
        Offset(0.68f, 0.28f),
        Offset(0.86f, 0.28f),
    )
}

private fun DrawScope.drawShapedTrayPlate(trayShape: TrayShape) {
    val w = size.width
    val h = size.height
    val mintPlate = Color(0xFF9DF08A).copy(alpha = 0.74f)
    val pinkPlate = Color(0xFFF79CD0).copy(alpha = 0.72f)
    val bluePlate = Color(0xFF8BE2FF).copy(alpha = 0.68f)
    val violetPlate = Color(0xFFB388FF).copy(alpha = 0.62f)
    val whiteStroke = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    when (trayShape) {
        TrayShape.PENTAGON_REEF -> {
            // Rounded pentagon/house plate with inner translucent mint wings & bottom bar
            val house = Path().apply {
                moveTo(w * 0.50f, h * 0.05f)
                lineTo(w * 0.86f, h * 0.30f)
                lineTo(w * 0.84f, h * 0.92f)
                lineTo(w * 0.16f, h * 0.92f)
                lineTo(w * 0.14f, h * 0.30f)
                close()
            }
            drawPath(house, color = pinkPlate)
            drawPath(house, color = Color.White.copy(alpha = 0.9f), style = whiteStroke)

            val leftWing = Path().apply {
                moveTo(w * 0.18f, h * 0.35f)
                lineTo(w * 0.45f, h * 0.62f)
                lineTo(w * 0.16f, h * 0.68f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(w * 0.82f, h * 0.35f)
                lineTo(w * 0.84f, h * 0.68f)
                lineTo(w * 0.55f, h * 0.62f)
                close()
            }
            drawPath(leftWing, color = mintPlate)
            drawPath(leftWing, color = Color.White, style = Stroke(3f))
            drawPath(rightWing, color = mintPlate)
            drawPath(rightWing, color = Color.White, style = Stroke(3f))

            drawRoundRect(
                color = mintPlate,
                topLeft = Offset(w * 0.10f, h * 0.74f),
                size = Size(w * 0.80f, h * 0.16f),
                cornerRadius = CornerRadius(24f, 24f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.10f, h * 0.74f),
                size = Size(w * 0.80f, h * 0.16f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(3.5f),
            )
        }

        TrayShape.STAR_REEF -> {
            // 6-Pointed Star formed by two overlapping rounded triangles
            val cx = w * 0.50f
            val cy = h * 0.50f
            val r = minOf(w, h) * 0.45f

            val upTri = Path().apply {
                for (i in 0 until 3) {
                    val angle = (-90.0 + i * 120.0) * PI / 180.0
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            val downTri = Path().apply {
                for (i in 0 until 3) {
                    val angle = (90.0 + i * 120.0) * PI / 180.0
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(downTri, color = bluePlate)
            drawPath(downTri, color = Color.White, style = whiteStroke)
            drawPath(upTri, color = mintPlate)
            drawPath(upTri, color = Color.White, style = whiteStroke)

            drawCircle(
                color = violetPlate.copy(alpha = 0.42f),
                radius = r * 0.42f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = r * 0.42f,
                center = Offset(cx, cy),
                style = Stroke(3f),
            )
        }

        TrayShape.SHIP_ANCHOR -> {
            // Ship / Anchor hull with stabilizer feet & pink crossbar
            drawRoundRect(
                color = bluePlate,
                topLeft = Offset(w * 0.16f, h * 0.72f),
                size = Size(w * 0.28f, h * 0.22f),
                cornerRadius = CornerRadius(20f, 20f),
            )
            drawRoundRect(
                color = bluePlate,
                topLeft = Offset(w * 0.56f, h * 0.72f),
                size = Size(w * 0.28f, h * 0.22f),
                cornerRadius = CornerRadius(20f, 20f),
            )
            drawRoundRect(
                color = mintPlate,
                topLeft = Offset(w * 0.18f, h * 0.10f),
                size = Size(w * 0.64f, h * 0.42f),
                cornerRadius = CornerRadius(28f, 28f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.18f, h * 0.10f),
                size = Size(w * 0.64f, h * 0.42f),
                cornerRadius = CornerRadius(28f, 28f),
                style = whiteStroke,
            )

            val hull = Path().apply {
                moveTo(w * 0.16f, h * 0.42f)
                lineTo(w * 0.84f, h * 0.42f)
                quadraticTo(w * 0.84f, h * 0.88f, w * 0.50f, h * 0.90f)
                quadraticTo(w * 0.16f, h * 0.88f, w * 0.16f, h * 0.42f)
                close()
            }
            drawPath(hull, color = violetPlate)
            drawPath(hull, color = Color.White, style = whiteStroke)

            drawRoundRect(
                color = pinkPlate,
                topLeft = Offset(w * 0.18f, h * 0.42f),
                size = Size(w * 0.64f, h * 0.18f),
                cornerRadius = CornerRadius(28f, 28f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.18f, h * 0.42f),
                size = Size(w * 0.64f, h * 0.18f),
                cornerRadius = CornerRadius(28f, 28f),
                style = Stroke(3f),
            )
        }

        TrayShape.FISH_REEF -> {
            // Playful fish tray with wide oval body, left lips, and right tail fin
            val tail = Path().apply {
                moveTo(w * 0.72f, h * 0.50f)
                lineTo(w * 0.92f, h * 0.24f)
                quadraticTo(w * 0.96f, h * 0.50f, w * 0.92f, h * 0.76f)
                close()
            }
            drawPath(tail, color = bluePlate)
            drawPath(tail, color = Color.White, style = whiteStroke)

            drawOval(
                color = bluePlate,
                topLeft = Offset(w * 0.12f, h * 0.12f),
                size = Size(w * 0.70f, h * 0.76f),
            )
            drawOval(
                color = Color.White,
                topLeft = Offset(w * 0.12f, h * 0.12f),
                size = Size(w * 0.70f, h * 0.76f),
                style = whiteStroke,
            )

            // Green inner stripe chevron on fish body
            drawOval(
                color = mintPlate,
                topLeft = Offset(w * 0.22f, h * 0.20f),
                size = Size(w * 0.50f, h * 0.60f),
            )
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(w * 0.22f, h * 0.20f),
                size = Size(w * 0.50f, h * 0.60f),
                style = Stroke(3f),
            )
        }

        TrayShape.PETAL_CIRCLES -> {
            // Pink square plate with 4 overlapping sky-blue circular petals
            drawRoundRect(
                color = pinkPlate,
                topLeft = Offset(w * 0.14f, h * 0.08f),
                size = Size(w * 0.72f, h * 0.84f),
                cornerRadius = CornerRadius(28f, 28f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.14f, h * 0.08f),
                size = Size(w * 0.72f, h * 0.84f),
                cornerRadius = CornerRadius(28f, 28f),
                style = whiteStroke,
            )

            val petalR = minOf(w, h) * 0.22f
            val petalCenters = listOf(
                Offset(w * 0.50f, h * 0.28f),
                Offset(w * 0.28f, h * 0.50f),
                Offset(w * 0.72f, h * 0.50f),
                Offset(w * 0.50f, h * 0.72f),
            )
            petalCenters.forEach { center ->
                drawCircle(color = bluePlate, radius = petalR, center = center)
                drawCircle(color = Color.White, radius = petalR, center = center, style = Stroke(3.5f))
            }
        }

        TrayShape.GRID_COLUMNS -> Unit
    }
}

@Composable
private fun StackedTopDownSpool(
    spool: SpoolItem,
    isFront: Boolean,
    isHighlighted: Boolean,
    sizeDp: Dp,
    onClick: (() -> Unit)?,
    testTagName: String?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && isFront) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "traySpoolScale",
    )

    val clickMod = if (isFront && onClick != null) {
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
        modifier = Modifier
            .then(tagMod)
            .size(sizeDp)
            .scale(pressScale)
            .then(clickMod)
            .semantics {
                contentDescription = "${spool.color.label} stacked spool with ${spool.displayNumber} stitches"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val alpha = if (isFront) 1f else 0.72f
            val base = spool.color.base.copy(alpha = alpha)
            val dark = spool.color.dark.copy(alpha = alpha)
            val light = spool.color.light.copy(alpha = alpha)

            // Contact shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.28f * alpha),
                topLeft = Offset(w * 0.10f, h * 0.18f),
                size = Size(w * 0.82f, h * 0.80f),
            )

            // Lower cylindrical stack edge
            drawOval(
                color = dark,
                topLeft = Offset(w * 0.12f, h * 0.16f),
                size = Size(w * 0.76f, h * 0.76f),
            )
            // Wound colored yarn disc
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(light, base, dark),
                    center = Offset(w * 0.42f, h * 0.36f),
                    radius = w * 0.45f,
                ),
                topLeft = Offset(w * 0.12f, h * 0.08f),
                size = Size(w * 0.76f, h * 0.72f),
            )

            // Concentric wound yarn rings
            drawOval(
                color = dark.copy(alpha = 0.35f * alpha),
                topLeft = Offset(w * 0.21f, h * 0.17f),
                size = Size(w * 0.58f, h * 0.54f),
                style = Stroke(width = 2.2f),
            )

            // White top cardboard spool rim + dark core hole
            drawOval(
                color = Color.White.copy(alpha = 0.94f * alpha),
                topLeft = Offset(w * 0.28f, h * 0.23f),
                size = Size(w * 0.44f, h * 0.41f),
            )
            drawOval(
                color = Color(0xFF6B7280).copy(alpha = alpha),
                topLeft = Offset(w * 0.36f, h * 0.31f),
                size = Size(w * 0.28f, h * 0.25f),
            )

            if (isHighlighted) {
                drawOval(
                    color = SunGoldTertiary,
                    topLeft = Offset(w * 0.05f, h * 0.02f),
                    size = Size(w * 0.90f, h * 0.86f),
                    style = Stroke(width = 5f),
                )
            }
        }

        if (isFront) {
            OutlinedArcadeText(
                text = spool.displayNumber.toString(),
                fontSize = 12.sp,
                fillColor = Color.White,
                outlineColor = DeepCocoa,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp),
            )
        }
    }
}
