package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.WeightLogEntity
import com.example.data.model.ExerciseDemoPose
import com.example.ui.theme.LocalFitProColors
import com.example.ui.viewmodel.DailyBarPoint

@Composable
fun FitProCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalFitProColors.current.border,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp
        ) {
            content()
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp
        ) {
            content()
        }
    }
}

@Composable
fun ActivityRing(
    progress: Float,
    color: Color,
    size: Dp = 84.dp,
    strokeWidth: Dp = 8.dp,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
        label = "ring_progress"
    )
    val trackColor = color.copy(alpha = 0.16f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyBarChart(
    bars: List<DailyBarPoint>,
    modifier: Modifier = Modifier
) {
    val accent = LocalFitProColors.current.electricAccent
    val mutedBar = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val maxVal = (bars.maxOfOrNull { it.minutes } ?: 30).coerceAtLeast(30)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { point ->
                val ratio = (point.minutes.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                val barColor = if (point.isToday) accent else if (point.minutes > 0) accent.copy(alpha = 0.6f) else mutedBar
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (point.minutes > 0) {
                        Text(
                            text = "${point.minutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height((60 * ratio).dp)
                    ) {
                        drawRoundRect(
                            color = barColor,
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bars.forEach { point ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = point.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (point.isToday) accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun WeightTrendChart(
    logs: List<WeightLogEntity>,
    modifier: Modifier = Modifier
) {
    val accent = LocalFitProColors.current.electricAccent
    val gridColor = LocalFitProColors.current.border

    if (logs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Log your weight to see your trend curve.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val recent = logs.takeLast(10)
    val minW = (recent.minOf { it.weightKg } - 1.5f)
    val maxW = (recent.maxOf { it.weightKg } + 1.5f)
    val range = (maxW - minW).coerceAtLeast(2f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        val w = size.width
        val h = size.height

        // Subtle horizontal grid lines
        for (i in 0..2) {
            val y = h * (i / 2f)
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
        }

        val points = recent.mapIndexed { idx, entry ->
            val x = if (recent.size == 1) w / 2f else (idx.toFloat() / (recent.size - 1)) * w
            val norm = (entry.weightKg - minW) / range
            val y = h - (norm * (h - 24f)) - 12f
            Offset(x, y)
        }

        if (points.size >= 2) {
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            val fillPath = Path().apply {
                addPath(strokePath)
                lineTo(points.last().x, h)
                lineTo(points.first().x, h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent)
                )
            )
            drawPath(
                path = strokePath,
                color = accent,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }

        points.forEach { pt ->
            drawCircle(color = accent, radius = 8f, center = pt)
            drawCircle(color = Color.Black, radius = 3.5f, center = pt)
        }
    }
}

@Composable
fun ExerciseDemoCanvas(
    pose: ExerciseDemoPose,
    modifier: Modifier = Modifier
) {
    val accent = LocalFitProColors.current.electricAccent
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val floorColor = LocalFitProColors.current.border

    val transition = rememberInfiniteTransition(label = "exercise_demo")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "demo_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val floorY = h * 0.84f

        // Floor baseline
        drawLine(
            color = floorColor,
            start = Offset(w * 0.14f, floorY),
            end = Offset(w * 0.86f, floorY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )

        fun joint(pt: Offset, highlight: Boolean = false) {
            drawCircle(
                color = if (highlight) accent else bodyColor,
                radius = if (highlight) 9f else 7f,
                center = pt
            )
        }

        fun limb(a: Offset, b: Offset, highlight: Boolean = false, width: Float = 10f) {
            drawLine(
                color = if (highlight) accent else bodyColor,
                start = a,
                end = b,
                strokeWidth = width,
                cap = StrokeCap.Round
            )
        }

        when (pose) {
            ExerciseDemoPose.PUSH_UP, ExerciseDemoPose.PLANK -> {
                val dip = if (pose == ExerciseDemoPose.PUSH_UP) phase * h * 0.14f else 0f
                val foot = Offset(w * 0.22f, floorY - 6f)
                val hip = Offset(w * 0.46f, floorY - h * 0.24f + dip * 0.5f)
                val shoulder = Offset(w * 0.72f, floorY - h * 0.34f + dip)
                val head = Offset(w * 0.80f, floorY - h * 0.41f + dip)
                val hand = Offset(w * 0.74f, floorY - 6f)

                limb(foot, hip)
                limb(hip, shoulder, highlight = true)
                limb(shoulder, hand, highlight = true)
                drawCircle(color = bodyColor, radius = 14f, center = head)
                joint(shoulder, highlight = true)
                joint(hip)
            }

            ExerciseDemoPose.BENCH_PRESS -> {
                val lift = phase * h * 0.22f
                val benchY = floorY - h * 0.16f
                drawLine(floorColor, Offset(w * 0.25f, benchY), Offset(w * 0.78f, benchY), 10f, StrokeCap.Round)
                val hip = Offset(w * 0.42f, benchY - 8f)
                val shoulder = Offset(w * 0.66f, benchY - 10f)
                val head = Offset(w * 0.76f, benchY - 12f)
                val hand = Offset(w * 0.66f, benchY - h * 0.20f - lift)
                limb(hip, shoulder)
                limb(shoulder, hand, highlight = true)
                drawLine(accent, Offset(hand.x - 40f, hand.y), Offset(hand.x + 40f, hand.y), 10f, StrokeCap.Round)
                drawCircle(bodyColor, 13f, head)
                joint(hand, highlight = true)
            }

            ExerciseDemoPose.SQUAT, ExerciseDemoPose.DEADLIFT, ExerciseDemoPose.LUNGE -> {
                val depth = phase * h * 0.16f
                val foot = Offset(cx - 24f, floorY - 6f)
                val foot2 = Offset(cx + 24f, floorY - 6f)
                val knee = Offset(cx + (if (pose == ExerciseDemoPose.LUNGE) 38f else 18f), floorY - h * 0.22f + depth * 0.4f)
                val hip = Offset(cx - 16f, floorY - h * 0.42f + depth)
                val shoulder = Offset(cx + (if (pose == ExerciseDemoPose.DEADLIFT) 22f else 0f), floorY - h * 0.64f + depth)
                val head = Offset(shoulder.x + 2f, shoulder.y - 24f)

                limb(foot, knee, highlight = true)
                limb(foot2, hip)
                limb(knee, hip, highlight = true)
                limb(hip, shoulder)
                drawCircle(bodyColor, 14f, head)
                if (pose == ExerciseDemoPose.DEADLIFT || pose == ExerciseDemoPose.SQUAT) {
                    val barY = if (pose == ExerciseDemoPose.DEADLIFT) hip.y + 34f else shoulder.y
                    drawLine(accent, Offset(cx - 48f, barY), Offset(cx + 48f, barY), 10f, StrokeCap.Round)
                }
                joint(hip, highlight = true)
                joint(knee, highlight = true)
            }

            ExerciseDemoPose.PULL_UP -> {
                val barY = h * 0.16f
                drawLine(floorColor, Offset(w * 0.22f, barY), Offset(w * 0.78f, barY), 8f, StrokeCap.Round)
                val pullOffset = phase * h * 0.16f
                val shoulder = Offset(cx, barY + h * 0.28f - pullOffset)
                val hip = Offset(cx, shoulder.y + h * 0.22f)
                val foot = Offset(cx - 10f, hip.y + h * 0.20f)
                val handL = Offset(cx - 34f, barY)
                val handR = Offset(cx + 34f, barY)
                limb(handL, shoulder, highlight = true)
                limb(handR, shoulder, highlight = true)
                limb(shoulder, hip)
                limb(hip, foot)
                drawCircle(bodyColor, 14f, Offset(cx, shoulder.y - 24f))
            }

            ExerciseDemoPose.SHOULDER_PRESS, ExerciseDemoPose.LATERAL_RAISE,
            ExerciseDemoPose.BICEP_CURL, ExerciseDemoPose.TRICEP_EXTENSION -> {
                val hip = Offset(cx, floorY - h * 0.36f)
                val shoulder = Offset(cx, floorY - h * 0.60f)
                val head = Offset(cx, shoulder.y - 24f)
                limb(Offset(cx - 16f, floorY - 6f), hip)
                limb(Offset(cx + 16f, floorY - 6f), hip)
                limb(hip, shoulder)
                drawCircle(bodyColor, 14f, head)

                when (pose) {
                    ExerciseDemoPose.SHOULDER_PRESS -> {
                        val lift = phase * h * 0.18f
                        val handL = Offset(cx - 28f, shoulder.y - 12f - lift)
                        val handR = Offset(cx + 28f, shoulder.y - 12f - lift)
                        limb(shoulder, handL, highlight = true)
                        limb(shoulder, handR, highlight = true)
                        joint(handL, highlight = true)
                        joint(handR, highlight = true)
                    }
                    ExerciseDemoPose.LATERAL_RAISE -> {
                        val spread = phase * w * 0.24f
                        val rise = phase * h * 0.16f
                        val handL = Offset(cx - 18f - spread, shoulder.y + 34f - rise)
                        val handR = Offset(cx + 18f + spread, shoulder.y + 34f - rise)
                        limb(shoulder, handL, highlight = true)
                        limb(shoulder, handR, highlight = true)
                        joint(handL, highlight = true)
                        joint(handR, highlight = true)
                    }
                    else -> {
                        val curl = phase * h * 0.18f
                        val elbow = Offset(cx + 10f, shoulder.y + 34f)
                        val hand = Offset(cx + 22f, elbow.y + 24f - curl)
                        limb(shoulder, elbow)
                        limb(elbow, hand, highlight = true)
                        joint(hand, highlight = true)
                    }
                }
            }

            ExerciseDemoPose.ROW -> {
                val hip = Offset(w * 0.38f, floorY - h * 0.34f)
                val shoulder = Offset(w * 0.64f, floorY - h * 0.46f)
                val pull = phase * h * 0.16f
                val hand = Offset(w * 0.62f, floorY - h * 0.22f - pull)
                limb(Offset(w * 0.34f, floorY - 6f), hip)
                limb(hip, shoulder)
                limb(shoulder, hand, highlight = true)
                drawCircle(bodyColor, 14f, Offset(shoulder.x + 18f, shoulder.y - 14f))
                joint(hand, highlight = true)
            }

            ExerciseDemoPose.CRUNCH, ExerciseDemoPose.BURPEE, ExerciseDemoPose.KETTLEBELL_SWING -> {
                val swing = phase * h * 0.20f
                val hip = Offset(cx - 12f, floorY - h * 0.32f)
                val shoulder = Offset(cx + 10f, floorY - h * 0.56f)
                val hand = Offset(cx + 38f, floorY - h * 0.36f - swing)
                limb(Offset(cx - 16f, floorY - 6f), hip)
                limb(Offset(cx + 16f, floorY - 6f), hip)
                limb(hip, shoulder, highlight = true)
                limb(shoulder, hand, highlight = true)
                drawCircle(bodyColor, 14f, Offset(shoulder.x, shoulder.y - 24f))
                joint(hand, highlight = true)
            }
        }
    }
}
