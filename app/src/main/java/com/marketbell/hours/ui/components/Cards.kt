package com.marketbell.hours.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marketbell.hours.model.MarketSnapshot
import com.marketbell.hours.model.OverlapInsight
import com.marketbell.hours.model.Phase
import com.marketbell.hours.model.RegionStat
import com.marketbell.hours.ui.theme.LocalBellColors
import com.marketbell.hours.ui.theme.tint

const val DISCLAIMER =
    "统计 18 个主要股票交易所的常规现金时段，另附 4 段外汇活跃时段。时间按交易所时区换算，夏令时自动处理。不含法定假日、半日市和临时停市。期货、债券和加密资产未计入。计算在手机本地完成，无需联网。"

private val timeStyle
    @Composable get() = MaterialTheme.typography.bodyMedium.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        fontFeatureSettings = "tnum",
    )

@Composable
fun MarketCard(
    snapshot: MarketSnapshot,
    zoneLabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bell = LocalBellColors.current
    val market = snapshot.market
    val description = "${market.shortName}，${snapshot.statusLabel}，当地 ${snapshot.localRange}，${snapshot.detailLabel}"
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(16.dp),
        color = bell.card,
        border = androidx.compose.foundation.BorderStroke(1.dp, bell.cardLine),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(bell.region(market.region)),
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = market.shortName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(snapshot.phase, snapshot.statusLabel)
                }
                Text(
                    text = "${market.exchange} · 当地 ${snapshot.localClock}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Text(text = snapshot.localRange, style = timeStyle)
                if (!snapshot.sameClock) {
                    Text(
                        text = "${zoneLabel}时间 ${snapshot.referenceRange}",
                        style = timeStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (snapshot.progress != null) {
                    Spacer(Modifier.height(8.dp))
                    ProgressTrack(snapshot.progress, snapshot.phase.tint())
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = snapshot.detailLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = snapshot.phase.tint(),
                )
            }
        }
    }
}

@Composable
fun StatusPill(phase: Phase, label: String) {
    val color = phase.tint()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (phase == Phase.OPEN) {
            PulsingDot(color)
        } else {
            Box(
                Modifier
                    .size(6.dp)
                    .background(color, CircleShape),
            )
        }
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun PulsingDot(color: Color) {
    val transition = rememberInfiniteTransition(label = "open-dot")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "open-alpha",
    )
    Box(
        Modifier
            .size(8.dp)
            .background(color.copy(alpha = alpha), CircleShape),
    )
}

@Composable
fun ProgressTrack(progress: Float, color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(color.copy(alpha = 0.18f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                .fillMaxHeight()
                .background(color),
        )
    }
}

@Composable
fun OverlapCard(insight: OverlapInsight, zoneLabel: String) {
    val bell = LocalBellColors.current
    val accent = if (insight.active) bell.brass else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bell.card)
            .border(1.dp, bell.cardLine, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = insight.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = insight.stateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = insight.countdownText,
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
        )
        Text(
            text = "${zoneLabel}时间 ${insight.windowText}",
            style = timeStyle,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = insight.blurb,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun RegionStrip(stats: List<RegionStat>) {
    Row(Modifier.fillMaxWidth()) {
        stats.forEach { stat ->
            val active = stat.open > 0
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "${stat.open}/${stat.total}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (active) Phase.OPEN.tint() else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stat.region.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun FxStrip(markets: List<MarketSnapshot>, onClick: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        markets.forEach { snapshot ->
            val active = snapshot.phase == Phase.OPEN
            val bell = LocalBellColors.current
            Surface(
                onClick = { onClick(snapshot.market.id) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 72.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (active) bell.jade.copy(alpha = 0.14f) else bell.track,
            ) {
                Column(
                    Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = snapshot.market.city,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(6.dp))
                    if (active) {
                        PulsingDot(bell.jade)
                    } else {
                        Box(
                            Modifier
                                .size(6.dp)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = snapshot.statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) bell.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
fun Disclaimer(text: String = DISCLAIMER) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
fun TimelineGuide(
    label: String,
    labelColor: Color,
    nowFraction: Float,
    onClick: (() -> Unit)? = null,
    track: @Composable () -> Unit,
) {
    val brass = LocalBellColors.current.brass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.width(80.dp),
            color = labelColor,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
        Box(
            Modifier
                .weight(1f)
                .height(22.dp),
        ) {
            track()
            Canvas(Modifier.fillMaxSize()) {
                val x = size.width * nowFraction.coerceIn(0f, 1f)
                drawLine(
                    color = brass,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
        }
    }
}
