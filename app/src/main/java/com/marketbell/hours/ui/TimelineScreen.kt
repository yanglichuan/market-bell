package com.marketbell.hours.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.marketbell.hours.model.Board
import com.marketbell.hours.model.Region
import com.marketbell.hours.ui.components.Disclaimer
import com.marketbell.hours.ui.components.TimelineGuide
import com.marketbell.hours.ui.components.TimelineTrack
import com.marketbell.hours.ui.theme.LocalBellColors

private val regionOrder = listOf(
    Region.ASIA,
    Region.MIDDLE_EAST,
    Region.AFRICA,
    Region.EUROPE,
    Region.AMERICAS,
)

@Composable
fun TimelineScreen(
    board: Board,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bell = LocalBellColors.current
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
    ) {
        item {
            Column {
                Text(
                    text = "横轴是${board.zoneLabel}的这一天，从 0 点到 24 点。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "实心是主时段，浅色是盘前盘后，琥珀细线是午休。金线是现在。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.width(80.dp))
                    HourAxis(
                        nowFraction = board.nowFraction,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        regionOrder.forEach { region ->
            val rows = board.equities.filter { it.market.region == region }
            if (rows.isEmpty()) return@forEach
            item(key = "region-$region") {
                TimelineGuide(
                    label = region.label,
                    labelColor = bell.region(region),
                    nowFraction = board.nowFraction,
                ) {}
            }
            items(rows, key = { it.market.id }) { snapshot ->
                TimelineGuide(
                    label = snapshot.market.shortName,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    nowFraction = board.nowFraction,
                    onClick = { onSelect(snapshot.market.id) },
                ) {
                    TimelineTrack(snapshot.bars, snapshot.market.region, Modifier.fillMaxSize())
                }
            }
        }
        item(key = "region-fx") {
            TimelineGuide(
                label = "外汇",
                labelColor = bell.fx,
                nowFraction = board.nowFraction,
            ) {}
        }
        items(board.fx, key = { it.market.id }) { snapshot ->
            TimelineGuide(
                label = snapshot.market.city,
                labelColor = MaterialTheme.colorScheme.onSurface,
                nowFraction = board.nowFraction,
                onClick = { onSelect(snapshot.market.id) },
            ) {
                TimelineTrack(snapshot.bars, snapshot.market.region, Modifier.fillMaxSize())
            }
        }
        item {
            Column {
                Spacer(Modifier.height(12.dp))
                Disclaimer()
            }
        }
    }
}

@Composable
private fun HourAxis(nowFraction: Float, modifier: Modifier = Modifier) {
    val brass = LocalBellColors.current.brass
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(18.dp),
    ) {
        listOf(0, 6, 12, 18).forEach { hour ->
            val shift = if (hour == 0) 0.dp else 8.dp
            Text(
                text = hour.toString().padStart(2, '0'),
                modifier = Modifier.offset(x = (maxWidth * hour / 24f - shift).coerceAtLeast(0.dp)),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
