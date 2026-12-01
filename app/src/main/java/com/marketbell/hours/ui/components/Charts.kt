package com.marketbell.hours.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marketbell.hours.domain.formatWeekly
import com.marketbell.hours.model.DrawKind
import com.marketbell.hours.model.DrawnBar
import com.marketbell.hours.model.Region
import com.marketbell.hours.model.WeeklyStat
import com.marketbell.hours.ui.theme.LocalBellColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SessionDial(
    density: List<Int>,
    nowFraction: Float,
    openCount: Int,
    clock: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val bell = LocalBellColors.current
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = "开市密度环，当前${openCount}个股票市场正在常规交易"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (size.minDimension <= 0f || density.isEmpty()) return@Canvas
            val stroke = 22.dp.toPx()
            val labelRadius = size.minDimension / 2f - 12.dp.toPx()
            val arcRadius = labelRadius - stroke / 2f - 14.dp.toPx()
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
            val topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val sweep = 360f / density.size
            val gap = 1.15f
            density.forEachIndexed { index, count ->
                drawArc(
                    color = bell.density(count),
                    startAngle = -90f + index * sweep + gap / 2f,
                    sweepAngle = (sweep - gap).coerceAtLeast(0.4f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt),
                )
            }
            val handInner = arcRadius * 0.58f
            drawCircle(
                color = scheme.background,
                radius = handInner,
            )
            drawCircle(
                color = bell.cardLine,
                radius = handInner,
                style = Stroke(width = 1.dp.toPx()),
            )
            val angle = (-90.0 + nowFraction.coerceIn(0f, 1f) * 360.0) * PI / 180.0
            val cosA = cos(angle).toFloat()
            val sinA = sin(angle).toFloat()
            val handOuter = arcRadius + stroke / 2f + 3.dp.toPx()
            drawLine(
                color = bell.brass,
                start = Offset(center.x + cosA * (handInner + 2.dp.toPx()), center.y + sinA * (handInner + 2.dp.toPx())),
                end = Offset(center.x + cosA * handOuter, center.y + sinA * handOuter),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = bell.brass,
                radius = 3.5.dp.toPx(),
                center = Offset(center.x + cosA * handOuter, center.y + sinA * handOuter),
            )
        }
        listOf(
            "00" to Alignment.TopCenter,
            "06" to Alignment.CenterEnd,
            "12" to Alignment.BottomCenter,
            "18" to Alignment.CenterStart,
        ).forEach { (label, alignment) ->
            Text(
                text = label,
                modifier = Modifier
                    .align(alignment)
                    .padding(4.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = scheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = openCount.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = if (openCount > 0) bell.jade else scheme.onSurfaceVariant,
            )
            Text(
                text = "正在开市",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Text(
                text = clock,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun DensityHistogram(
    density: List<Int>,
    nowFraction: Float,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val bell = LocalBellColors.current
    val maxCount = (density.maxOrNull() ?: 1).coerceAtLeast(1)
    val activeIndex = (nowFraction.coerceIn(0f, 0.9999f) * density.size).toInt()
    Column(modifier.semantics { contentDescription = caption }) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
        ) {
            if (density.isEmpty()) return@Canvas
            val gap = 2.dp.toPx()
            val barWidth = ((size.width - gap * (density.size - 1)) / density.size).coerceAtLeast(1f)
            density.forEachIndexed { index, count ->
                val barHeight = if (count == 0) {
                    2.dp.toPx()
                } else {
                    (size.height * (count / maxCount.toFloat())).coerceAtLeast(4.dp.toPx())
                }
                val color = when {
                    index == activeIndex -> bell.brass
                    else -> bell.density(count)
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(index * (barWidth + gap), size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("0", "6", "12", "18", "24").forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun WeeklyHoursChart(stats: List<WeeklyStat>, modifier: Modifier = Modifier) {
    val bell = LocalBellColors.current
    val maxMinutes = (stats.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)
    Column(
        modifier = modifier.semantics { contentDescription = "每周常规交易时长条形图" },
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        stats.forEach { stat ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stat.market.shortName,
                    modifier = Modifier.width(68.dp),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(bell.track),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((stat.minutes / maxMinutes.toFloat()).coerceIn(0.04f, 1f))
                            .fillMaxHeight()
                            .background(bell.region(stat.market.region)),
                    )
                }
                Text(
                    text = formatWeekly(stat.minutes),
                    modifier = Modifier
                        .width(96.dp)
                        .padding(start = 8.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun TimelineTrack(
    bars: List<DrawnBar>,
    region: Region,
    modifier: Modifier = Modifier,
) {
    val bell = LocalBellColors.current
    Canvas(modifier) {
        drawRoundRect(
            color = bell.track,
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        bars.sortedBy { barOrder(it.kind) }.forEach { bar ->
            val left = size.width * bar.start
            val right = size.width * bar.end
            val width = (right - left).coerceAtLeast(1.5f)
            val top: Float
            val height: Float
            when (bar.kind) {
                DrawKind.REGULAR, DrawKind.FX -> {
                    top = 3.dp.toPx()
                    height = size.height - 6.dp.toPx()
                }
                DrawKind.PRE, DrawKind.AFTER -> {
                    top = size.height * 0.22f
                    height = size.height * 0.56f
                }
                DrawKind.LUNCH -> {
                    top = size.height * 0.40f
                    height = size.height * 0.20f
                }
            }
            val color = when (bar.kind) {
                DrawKind.REGULAR -> bell.region(region)
                DrawKind.FX -> bell.fx
                DrawKind.LUNCH -> bell.amber
                DrawKind.PRE, DrawKind.AFTER -> bell.region(region).copy(alpha = 0.45f)
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(width, height.coerceAtLeast(2f)),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}

private fun barOrder(kind: DrawKind): Int = when (kind) {
    DrawKind.LUNCH -> 0
    DrawKind.PRE, DrawKind.AFTER -> 1
    DrawKind.REGULAR, DrawKind.FX -> 2
}
