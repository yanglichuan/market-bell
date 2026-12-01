package com.marketbell.hours.model

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

enum class AssetClass { EQUITY, FX }

enum class SessionKind { PRE, REGULAR, AFTER }

enum class Phase { OPEN, LUNCH, PRE, AFTER, CLOSED, WEEKEND }

enum class Region(val label: String) {
    ASIA("亚太"),
    EUROPE("欧洲"),
    AMERICAS("美洲"),
    MIDDLE_EAST("中东"),
    AFRICA("非洲"),
    FX("外汇"),
}

enum class ReferenceZone(val label: String, private val zoneId: String?) {
    DEVICE("设备", null),
    SHANGHAI("北京", "Asia/Shanghai"),
    TOKYO("东京", "Asia/Tokyo"),
    SINGAPORE("新加坡", "Asia/Singapore"),
    LONDON("伦敦", "Europe/London"),
    NEW_YORK("纽约", "America/New_York"),
    SYDNEY("悉尼", "Australia/Sydney"),
    ;

    fun resolve(): ZoneId = zoneId?.let(ZoneId::of) ?: ZoneId.systemDefault()
}

enum class MarketFilter(val label: String) {
    ALL("全部"),
    LIVE("进行中"),
    ASIA("亚太"),
    EUROPE("欧洲"),
    AMERICAS("美洲"),
    MIDDLE_EAST("中东"),
    AFRICA("非洲"),
    FX("外汇"),
}

enum class MainTab(val label: String) {
    NOW("此刻"),
    TIMELINE("时间轴"),
    MARKETS("市场"),
}

data class Span(
    val start: LocalTime,
    val end: LocalTime,
    val kind: SessionKind,
    val name: String,
)

data class Market(
    val id: String,
    val shortName: String,
    val city: String,
    val exchange: String,
    val region: Region,
    val zone: ZoneId,
    val spans: List<Span>,
    val openDays: Set<DayOfWeek>,
    val note: String,
    val assetClass: AssetClass,
)

enum class DrawKind { PRE, REGULAR, LUNCH, AFTER, FX }

data class DrawnBar(
    val start: Float,
    val end: Float,
    val kind: DrawKind,
)

data class ScheduleRow(
    val name: String,
    val kind: DrawKind,
    val localText: String,
    val referenceText: String,
)

data class MarketSnapshot(
    val market: Market,
    val phase: Phase,
    val statusLabel: String,
    val detailLabel: String,
    val progress: Float?,
    val localClock: String,
    val localRange: String,
    val referenceRange: String,
    val sameClock: Boolean,
    val scheduleTitle: String,
    val schedule: List<ScheduleRow>,
    val bars: List<DrawnBar>,
    val nextOpenLocal: String?,
    val nextOpenReference: String?,
    val nextRegularOpen: Instant?,
    val phaseEndsAt: Instant?,
)

data class OverlapInsight(
    val title: String,
    val blurb: String,
    val active: Boolean,
    val stateLabel: String,
    val countdownText: String,
    val windowText: String,
    val priority: Int,
    val startsAt: Instant,
)

data class RegionStat(
    val region: Region,
    val open: Int,
    val total: Int,
)

data class WeeklyStat(
    val market: Market,
    val minutes: Int,
    val rank: Int,
)

data class Board(
    val zone: ZoneId,
    val zoneLabel: String,
    val dialCaption: String,
    val dateLabel: String,
    val weekdayLabel: String,
    val clock: String,
    val nowFraction: Float,
    val openCount: Int,
    val headline: String,
    val peakText: String,
    val density: List<Int>,
    val equities: List<MarketSnapshot>,
    val fx: List<MarketSnapshot>,
    val live: List<MarketSnapshot>,
    val upcoming: List<MarketSnapshot>,
    val overlaps: List<OverlapInsight>,
    val regionStats: List<RegionStat>,
    val weekly: List<WeeklyStat>,
    val weeklySummary: String,
)
