package com.marketbell.hours.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marketbell.hours.R
import com.marketbell.hours.domain.BoardComposer
import com.marketbell.hours.model.Board
import com.marketbell.hours.model.MainTab
import com.marketbell.hours.model.ReferenceZone
import com.marketbell.hours.ui.theme.LocalBellColors

@Composable
fun MarketBellApp(viewModel: MarketClockViewModel) {
    val now by viewModel.now.collectAsStateWithLifecycle()
    val reference by viewModel.reference.collectAsStateWithLifecycle()
    val extended by viewModel.extended.collectAsStateWithLifecycle()
    val tab by viewModel.tab.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedId.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val board = BoardComposer.compose(now, reference, extended)
    val selected = (board.equities + board.fx).firstOrNull { it.market.id == selectedId }
    val bell = LocalBellColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                MainTab.entries.forEach { item ->
                    val selectedTab = item == tab
                    NavigationBarItem(
                        selected = selectedTab,
                        onClick = { viewModel.setTab(item) },
                        icon = {
                            Icon(
                                imageVector = iconFor(item, selectedTab),
                                contentDescription = item.label,
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = bell.brass,
                            selectedTextColor = bell.brass,
                            indicatorColor = bell.brass.copy(alpha = 0.16f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MarketHeader(
                board = board,
                reference = reference,
                extended = extended,
                onReference = viewModel::setReference,
                onExtended = viewModel::setExtended,
            )
            when (tab) {
                MainTab.NOW -> NowScreen(
                    board = board,
                    onSelect = viewModel::select,
                    modifier = Modifier.weight(1f),
                )
                MainTab.TIMELINE -> TimelineScreen(
                    board = board,
                    onSelect = viewModel::select,
                    modifier = Modifier.weight(1f),
                )
                MainTab.MARKETS -> MarketsScreen(
                    board = board,
                    filter = filter,
                    onFilter = viewModel::setFilter,
                    onSelect = viewModel::select,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    selected?.let { snapshot ->
        DetailSheet(
            snapshot = snapshot,
            now = now,
            zone = board.zone,
            zoneLabel = board.zoneLabel,
            weekly = board.weekly.firstOrNull { it.market.id == snapshot.market.id },
            onDismiss = { viewModel.select(null) },
        )
    }
}

@Composable
private fun MarketHeader(
    board: Board,
    reference: ReferenceZone,
    extended: Boolean,
    onReference: (ReferenceZone) -> Unit,
    onExtended: (Boolean) -> Unit,
) {
    val bell = LocalBellColors.current
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_mark),
                contentDescription = null,
                tint = bell.brass,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "市钟",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(text = board.dateLabel, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${board.weekdayLabel} · ${board.dialCaption}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            Modifier
                .padding(top = 10.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            ReferenceZone.entries.forEach { zone ->
                FilterChip(
                    selected = zone == reference,
                    onClick = { onReference(zone) },
                    label = { Text(zone.label) },
                )
            }
            FilterChip(
                selected = extended,
                onClick = { onExtended(!extended) },
                label = { Text(if (extended) "含盘前盘后" else "盘前盘后") },
            )
        }
    }
}

private fun iconFor(tab: MainTab, selected: Boolean): ImageVector = when (tab) {
    MainTab.NOW -> if (selected) Icons.Filled.Schedule else Icons.Outlined.Schedule
    MainTab.TIMELINE -> if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
    MainTab.MARKETS -> if (selected) Icons.Filled.Public else Icons.Outlined.Public
}
