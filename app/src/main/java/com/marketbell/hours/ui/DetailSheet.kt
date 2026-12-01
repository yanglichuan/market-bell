package com.marketbell.hours.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marketbell.hours.domain.formatHms
import com.marketbell.hours.domain.formatMonthDay
import com.marketbell.hours.domain.formatWeekly
import com.marketbell.hours.domain.openDaysLabel
import com.marketbell.hours.domain.weeklyMinutes
import com.marketbell.hours.domain.zh
import com.marketbell.hours.model.AssetClass
import com.marketbell.hours.model.MarketCatalog
import com.marketbell.hours.model.MarketSnapshot
import com.marketbell.hours.model.Phase
import com.marketbell.hours.model.WeeklyStat
import com.marketbell.hours.ui.components.Disclaimer
import com.marketbell.hours.ui.components.ProgressTrack
import com.marketbell.hours.ui.theme.tint
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(
    snapshot: MarketSnapshot,
    now: Instant,
    zone: ZoneId,
    zoneLabel: String,
    weekly: WeeklyStat?,
    onDismiss: () -> Unit,
) {
    val market = snapshot.market
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(text = market.shortName, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "${market.city} · ${market.exchange}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = snapshot.statusLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = snapshot.phase.tint(),
            )
            Text(
                text = snapshot.detailLabel,
                style = MaterialTheme.typography.titleMedium,
                color = snapshot.phase.tint(),
            )
            if (snapshot.progress != null) {
                Spacer(Modifier.height(10.dp))
                ProgressTrack(snapshot.progress, snapshot.phase.tint())
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                ClockFace(
                    title = "交易所当地",
                    zone = market.zone,
                    now = now,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                ClockFace(
                    title = zoneLabel,
                    zone = zone,
                    now = now,
                    modifier = Modifier.weight(1f),
                )
            }
            if (snapshot.phase != Phase.OPEN && snapshot.nextOpenLocal != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "下次 ${snapshot.nextOpenLocal}",
                    style = MaterialTheme.typography.titleSmall,
                )
                if (!snapshot.sameClock && snapshot.nextOpenReference != null) {
                    Text(
                        text = "$zoneLabel ${snapshot.nextOpenReference}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(text = snapshot.scheduleTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                text = openDaysLabel(market.openDays),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            snapshot.schedule.forEach { row ->
                Text(
                    text = row.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = row.kind.tint(market.region),
                )
                Text(
                    text = "当地 ${row.localText}",
                    style = monoLine,
                )
                if (!snapshot.sameClock) {
                    Text(
                        text = "$zoneLabel ${row.referenceText}",
                        style = monoLine,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))
            if (market.assetClass == AssetClass.EQUITY && weekly != null) {
                Text(
                    text = "每周常规交易 ${formatWeekly(weekly.minutes)}，在 ${MarketCatalog.equities.size} 个股票市场中排第 ${weekly.rank}。",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(
                    text = "每个交易日一段活跃时段，每周合计 ${formatWeekly(weeklyMinutes(market))}。",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = market.note,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Disclaimer()
        }
    }
}

private val monoLine
    @Composable get() = MaterialTheme.typography.bodyMedium.copy(
        fontFamily = FontFamily.Monospace,
        fontFeatureSettings = "tnum",
    )

@Composable
private fun ClockFace(
    title: String,
    zone: ZoneId,
    now: Instant,
    modifier: Modifier = Modifier,
) {
    val time = now.atZone(zone)
    Column(modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = formatHms(time),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                fontFeatureSettings = "tnum",
            ),
        )
        Text(
            text = "${time.dayOfWeek.zh()} ${formatMonthDay(time)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
