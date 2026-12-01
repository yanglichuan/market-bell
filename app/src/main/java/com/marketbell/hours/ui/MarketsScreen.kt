package com.marketbell.hours.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marketbell.hours.model.Board
import com.marketbell.hours.model.MarketFilter
import com.marketbell.hours.model.MarketSnapshot
import com.marketbell.hours.model.Phase
import com.marketbell.hours.model.Region
import com.marketbell.hours.ui.components.Disclaimer
import com.marketbell.hours.ui.components.MarketCard
import com.marketbell.hours.ui.components.SectionTitle
import com.marketbell.hours.ui.components.WeeklyHoursChart
import java.time.Instant

@Composable
fun MarketsScreen(
    board: Board,
    filter: MarketFilter,
    onFilter: (MarketFilter) -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown = visibleMarkets(board, filter)
    val chipScroll = rememberScrollState()
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionTitle("每周常规交易时长")
            Text(
                text = board.weeklySummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )
            WeeklyHoursChart(board.weekly)
        }
        item {
            Row(
                Modifier.horizontalScroll(chipScroll),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MarketFilter.entries.forEach { item ->
                    FilterChip(
                        selected = item == filter,
                        onClick = { onFilter(item) },
                        label = { Text(item.label) },
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                Text(
                    text = "这个筛选下现在没有市场。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(shown, key = { "${filter.name}-${it.market.id}" }) { snapshot ->
                MarketCard(snapshot, board.zoneLabel) { onSelect(snapshot.market.id) }
            }
        }
        item { Disclaimer() }
    }
}

private fun visibleMarkets(board: Board, filter: MarketFilter): List<MarketSnapshot> {
    val pool = when (filter) {
        MarketFilter.ALL -> board.equities + board.fx
        MarketFilter.LIVE -> (board.equities + board.fx).filter { it.phase.isLive() }
        MarketFilter.ASIA -> board.equities.filter { it.market.region == Region.ASIA }
        MarketFilter.EUROPE -> board.equities.filter { it.market.region == Region.EUROPE }
        MarketFilter.AMERICAS -> board.equities.filter { it.market.region == Region.AMERICAS }
        MarketFilter.MIDDLE_EAST -> board.equities.filter { it.market.region == Region.MIDDLE_EAST }
        MarketFilter.AFRICA -> board.equities.filter { it.market.region == Region.AFRICA }
        MarketFilter.FX -> board.fx
    }
    return pool.sortedWith(
        compareBy<MarketSnapshot> { it.phase.rank() }
            .thenBy { it.phaseEndsAt ?: it.nextRegularOpen ?: Instant.MAX },
    )
}

private fun Phase.isLive(): Boolean = this == Phase.OPEN || this == Phase.LUNCH || this == Phase.PRE || this == Phase.AFTER

private fun Phase.rank(): Int = when (this) {
    Phase.OPEN -> 0
    Phase.LUNCH -> 1
    Phase.PRE -> 2
    Phase.AFTER -> 3
    Phase.CLOSED -> 4
    Phase.WEEKEND -> 5
}
