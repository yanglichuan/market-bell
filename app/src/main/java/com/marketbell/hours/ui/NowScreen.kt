package com.marketbell.hours.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marketbell.hours.model.Board
import com.marketbell.hours.ui.components.DensityHistogram
import com.marketbell.hours.ui.components.Disclaimer
import com.marketbell.hours.ui.components.FxStrip
import com.marketbell.hours.ui.components.MarketCard
import com.marketbell.hours.ui.components.OverlapCard
import com.marketbell.hours.ui.components.RegionStrip
import com.marketbell.hours.ui.components.SectionTitle
import com.marketbell.hours.ui.components.SessionDial

@Composable
fun NowScreen(
    board: Board,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth >= 760.dp) {
            Row(Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier.weight(1.05f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    overview(board)
                    context(board, onSelect)
                }
                LazyColumn(
                    Modifier.weight(0.95f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    listings(board, onSelect)
                    item { Disclaimer() }
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                overview(board)
                listings(board, onSelect)
                context(board, onSelect)
                item { Disclaimer() }
            }
        }
    }
}

private fun LazyListScope.overview(board: Board) {
    item {
        Box(
            Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            SessionDial(
                density = board.density,
                nowFraction = board.nowFraction,
                openCount = board.openCount,
                clock = board.clock,
                caption = board.dialCaption,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 250.dp),
            )
        }
    }
    item {
        Text(
            text = "每一格 30 分钟。颜色越亮，同时开市的市场越多。金线是现在。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    item {
        Column {
            Text(text = board.headline, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = board.peakText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
    item { RegionStrip(board.regionStats) }
}

private fun LazyListScope.context(board: Board, onSelect: (String) -> Unit) {
    items(board.overlaps, key = { it.title }) { insight ->
        OverlapCard(insight, board.zoneLabel)
    }
    item {
        Column {
            SectionTitle("今日开市密度")
            DensityHistogram(
                density = board.density,
                nowFraction = board.nowFraction,
                caption = board.peakText,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
    item {
        Column {
            SectionTitle("外汇活跃")
            Spacer(Modifier.height(8.dp))
            FxStrip(
                markets = board.fx,
                onClick = onSelect,
            )
        }
    }
}

private fun LazyListScope.listings(board: Board, onSelect: (String) -> Unit) {
    if (board.live.isEmpty()) {
        item {
            Text(
                text = "现在没有常规撮合。下面是最近要开的市场。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        item { SectionTitle("正在交易 ${board.live.size}") }
        items(board.live, key = { it.market.id }) { snapshot ->
            MarketCard(snapshot, board.zoneLabel) { onSelect(snapshot.market.id) }
        }
    }
    if (board.upcoming.isNotEmpty()) {
        item { SectionTitle("接下来") }
        items(board.upcoming, key = { "next-${it.market.id}" }) { snapshot ->
            MarketCard(snapshot, board.zoneLabel) { onSelect(snapshot.market.id) }
        }
    }
}
