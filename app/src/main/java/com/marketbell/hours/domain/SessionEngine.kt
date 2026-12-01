package com.marketbell.hours.domain

import com.marketbell.hours.model.AssetClass
import com.marketbell.hours.model.Board
import com.marketbell.hours.model.DrawKind
import com.marketbell.hours.model.DrawnBar
import com.marketbell.hours.model.Market
import com.marketbell.hours.model.MarketCatalog
import com.marketbell.hours.model.MarketSnapshot
import com.marketbell.hours.model.OverlapInsight
import com.marketbell.hours.model.Phase
import com.marketbell.hours.model.ReferenceZone
import com.marketbell.hours.model.Region
import com.marketbell.hours.model.RegionStat
import com.marketbell.hours.model.ScheduleRow
import com.marketbell.hours.model.SessionKind
import com.marketbell.hours.model.Span
import com.marketbell.hours.model.WeeklyStat
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

object BoardComposer {
    fun compose(now: Instant, reference: ReferenceZone, extended: Boolean): Board {
        val zone = reference.resolve()
        val (dayStart, dayEnd) = dayBounds(now, zone)
        val place = placeName(reference, zone)
        val density = density(dayStart, dayEnd)
        val busiest = peak(dayStart, dayEnd, density)
        val equities = MarketCatalog.equities.map { snapshot(it, now, zone, extended, dayStart, dayEnd) }
        val fx = MarketCatalog.fx.map { snapshot(it, now, zone, extended, dayStart, dayEnd) }
        val live = equities
            .filter { it.phase == Phase.OPEN || it.phase == Phase.LUNCH || it.phase == Phase.PRE || it.phase == Phase.AFTER }
            .sortedBy { it.phaseEndsAt ?: Instant.MAX }
        val upcoming = equities
            .filter { it.phase == Phase.CLOSED || it.phase == Phase.WEEKEND }
            .sortedBy { it.nextRegularOpen ?: Instant.MAX }
            .take(4)
        val weekly = weeklyStats()
        val zonedNow = now.atZone(zone)
        return Board(
            zone = zone,
            zoneLabel = place,
            dialCaption = "$place · ${offsetLabel(zone, now)}",
            dateLabel = formatMonthDay(zonedNow),
            weekdayLabel = zonedNow.dayOfWeek.zh(),
            clock = formatHms(zonedNow),
            nowFraction = dayFraction(now, zone),
            openCount = equities.count { it.phase == Phase.OPEN },
            headline = headline(equities),
            peakText = peakText(busiest, now, zone),
            density = density,
            equities = equities,
            fx = fx,
            live = live,
            upcoming = upcoming,
            overlaps = overlaps(now, zone),
            regionStats = regionStats(equities),
            weekly = weekly,
            weeklySummary = weeklySummary(weekly),
        )
    }
}

fun weeklyMinutes(market: Market): Int {
    val perDay = market.spans
        .filter { it.kind == SessionKind.REGULAR }
        .sumOf { span -> Duration.between(span.start, span.end).toMinutes() }
    return (perDay * market.openDays.size).toInt()
}

private data class TimeWindow(
    val name: String,
    val kind: DrawKind,
    val start: Instant,
    val end: Instant,
)

private data class StatusText(val label: String, val detail: String)

private data class Peak(val start: Instant, val end: Instant, val count: Int)

private data class PairDef(
    val left: String,
    val right: String,
    val title: String,
    val blurb: String,
    val priority: Int,
)

private val equityPairs = listOf(
    PairDef("lse", "nyse", "伦敦 × 纽约", "跨大西洋现金重叠，全球股票流动性通常在这里最集中。", 1),
    PairDef("sse", "hkex", "沪深 × 香港", "同一时区的核心联动，午后几乎一起交易。", 2),
    PairDef("lse", "xetra", "伦敦 × 法兰克福", "欧洲连续交易的主干，重叠很长。", 3),
    PairDef("nyse", "tsx", "纽约 × 多伦多", "北美现金时段基本重合。", 4),
    PairDef("hkex", "lse", "香港 × 伦敦", "亚欧交接。冬夏令时会改变这段重叠的长短。", 5),
    PairDef("asx", "tse", "悉尼 × 东京", "亚太早晨的第一段重叠。", 6),
)

private val fxPairs = listOf(
    PairDef("fx-london", "fx-newyork", "外汇 伦敦 × 纽约", "外汇市场最活跃的重叠。", 1),
    PairDef("fx-tokyo", "fx-london", "外汇 东京 × 伦敦", "亚欧外汇交接。两边的股票现金时段往往接不上。", 2),
)

private fun snapshot(
    market: Market,
    now: Instant,
    zone: ZoneId,
    extended: Boolean,
    dayStart: Instant,
    dayEnd: Instant,
): MarketSnapshot {
    val localToday = now.atZone(market.zone).toLocalDate()
    val today = windows(market, localToday, extended = true)
    val hit = today.firstOrNull { it.kind != DrawKind.LUNCH && !now.isBefore(it.start) && now.isBefore(it.end) }
    val lunch = today.firstOrNull { it.kind == DrawKind.LUNCH && !now.isBefore(it.start) && now.isBefore(it.end) }
    val phase = when (hit?.kind) {
        DrawKind.REGULAR, DrawKind.FX -> Phase.OPEN
        DrawKind.PRE -> if (extended) Phase.PRE else Phase.CLOSED
        DrawKind.AFTER -> if (extended) Phase.AFTER else Phase.CLOSED
        else -> when {
            lunch != null -> Phase.LUNCH
            localToday.dayOfWeek !in market.openDays -> Phase.WEEKEND
            else -> Phase.CLOSED
        }
    }
    val nextOpen = nextRegularStart(market, now)
    val copy = describe(market, phase, hit, lunch, nextOpen, now, localToday)
    val progressWindow = when (phase) {
        Phase.OPEN, Phase.PRE, Phase.AFTER -> hit
        Phase.LUNCH -> lunch
        else -> null
    }
    val progress = progressWindow?.let { window ->
        val total = Duration.between(window.start, window.end).toMillis().coerceAtLeast(1)
        val elapsed = Duration.between(window.start, now).toMillis().coerceIn(0, total)
        elapsed.toFloat() / total.toFloat()
    }
    val phaseEndsAt = when (phase) {
        Phase.OPEN, Phase.AFTER -> hit?.end
        Phase.LUNCH -> lunch?.end
        Phase.PRE -> nextOpen
        else -> null
    }
    val scheduleDate = displayDate(market, now)
    val scheduleWindows = windows(market, scheduleDate, extended = true).sortedBy { it.start }
    val sessionWindows = windows(market, scheduleDate, extended = false).filter {
        it.kind == DrawKind.REGULAR || it.kind == DrawKind.FX
    }
    val localRange = sessionWindows
        .joinToString(" · ") { formatRange(it.start, it.end, market.zone) }
        .ifBlank { "休市" }
    val referenceRange = sessionWindows
        .joinToString(" · ") { formatRange(it.start, it.end, zone) }
        .ifBlank { "休市" }
    val sameClock = localRange == referenceRange &&
        market.zone.rules.getOffset(now) == zone.rules.getOffset(now)
    val scheduleTitle = if (scheduleDate == localToday) {
        "今日时段"
    } else {
        "下次交易日 · ${scheduleDate.dayOfWeek.zh()}"
    }
    return MarketSnapshot(
        market = market,
        phase = phase,
        statusLabel = copy.label,
        detailLabel = copy.detail,
        progress = progress,
        localClock = formatHm(now.atZone(market.zone)),
        localRange = localRange,
        referenceRange = referenceRange,
        sameClock = sameClock,
        scheduleTitle = scheduleTitle,
        schedule = scheduleWindows.map { window ->
            ScheduleRow(
                name = window.name,
                kind = window.kind,
                localText = formatRange(window.start, window.end, market.zone),
                referenceText = formatRange(window.start, window.end, zone),
            )
        },
        bars = barsFor(market, dayStart, dayEnd, extended),
        nextOpenLocal = nextOpen?.let { formatAppointment(it, market.zone) },
        nextOpenReference = nextOpen?.let { formatAppointment(it, zone) },
        nextRegularOpen = nextOpen,
        phaseEndsAt = phaseEndsAt,
    )
}

private fun describe(
    market: Market,
    phase: Phase,
    hit: TimeWindow?,
    lunch: TimeWindow?,
    nextOpen: Instant?,
    now: Instant,
    localToday: LocalDate,
): StatusText {
    val fx = market.assetClass == AssetClass.FX
    val multi = market.spans.count { it.kind == SessionKind.REGULAR } > 1
    val nextDay = nextOpen?.atZone(market.zone)?.toLocalDate()
    return when (phase) {
        Phase.OPEN -> {
            val moreToday = nextDay == localToday
            val verb = when {
                fx -> "距本段结束"
                moreToday -> "距本段结束"
                else -> "距收盘"
            }
            val prefix = if (!fx && multi && hit != null) "${hit.name} · " else ""
            val detail = hit?.let { "$prefix$verb ${countdown(now, it.end)}" } ?: verb
            StatusText(if (fx) "活跃" else "开市", detail)
        }
        Phase.LUNCH -> StatusText(
            label = "午休",
            detail = lunch?.let { "距续盘 ${countdown(now, it.end)}" } ?: "午休",
        )
        Phase.PRE -> StatusText(
            label = "盘前",
            detail = nextOpen?.let { "距正式开市 ${countdown(now, it)}" } ?: "盘前",
        )
        Phase.AFTER -> StatusText(
            label = "盘后",
            detail = hit?.let { "距盘后结束 ${countdown(now, it.end)}" } ?: "盘后",
        )
        Phase.WEEKEND, Phase.CLOSED -> {
            val label = when {
                fx && phase == Phase.WEEKEND -> "休市"
                fx && nextDay == localToday -> "待开始"
                fx -> "已结束"
                phase == Phase.WEEKEND -> "周末"
                nextDay == localToday -> "待开市"
                else -> "已收盘"
            }
            val detail = if (nextOpen != null) {
                val word = if (fx) "距开始" else "距开盘"
                "$word ${countdown(now, nextOpen)}"
            } else {
                "休市"
            }
            StatusText(label, detail)
        }
    }
}

private fun windows(market: Market, date: LocalDate, extended: Boolean): List<TimeWindow> {
    if (date.dayOfWeek !in market.openDays) return emptyList()
    val regular = market.spans
        .filter { it.kind == SessionKind.REGULAR }
        .map { span ->
            val kind = if (market.assetClass == AssetClass.FX) DrawKind.FX else DrawKind.REGULAR
            spanWindow(span, market, date, kind)
        }
        .filter { it.end.isAfter(it.start) }
        .sortedBy { it.start }
    val lunch = if (market.assetClass == AssetClass.EQUITY) lunches(regular) else emptyList()
    val extra = if (extended && market.assetClass == AssetClass.EQUITY) {
        market.spans
            .filter { it.kind != SessionKind.REGULAR }
            .map { span ->
                val kind = if (span.kind == SessionKind.PRE) DrawKind.PRE else DrawKind.AFTER
                spanWindow(span, market, date, kind)
            }
            .filter { it.end.isAfter(it.start) }
    } else {
        emptyList()
    }
    return (regular + lunch + extra).sortedBy { it.start }
}

private fun spanWindow(span: Span, market: Market, date: LocalDate, kind: DrawKind): TimeWindow {
    val start = ZonedDateTime.of(date, span.start, market.zone).toInstant()
    val end = ZonedDateTime.of(date, span.end, market.zone).toInstant()
    return TimeWindow(span.name, kind, start, end)
}

private fun lunches(regular: List<TimeWindow>): List<TimeWindow> {
    if (regular.size < 2) return emptyList()
    val sorted = regular.sortedBy { it.start }
    return buildList {
        for (index in 0 until sorted.lastIndex) {
            val gapStart = sorted[index].end
            val gapEnd = sorted[index + 1].start
            if (gapEnd.isAfter(gapStart)) {
                add(TimeWindow("午休", DrawKind.LUNCH, gapStart, gapEnd))
            }
        }
    }
}

private fun nextRegularStart(market: Market, now: Instant): Instant? {
    var date = now.atZone(market.zone).toLocalDate()
    repeat(10) {
        if (date.dayOfWeek in market.openDays) {
            val sessions = windows(market, date, extended = false).filter {
                it.kind == DrawKind.REGULAR || it.kind == DrawKind.FX
            }
            for (window in sessions) {
                if (window.start.isAfter(now)) return window.start
            }
        }
        date = date.plusDays(1)
    }
    return null
}

private fun displayDate(market: Market, now: Instant): LocalDate {
    val today = now.atZone(market.zone).toLocalDate()
    if (today.dayOfWeek in market.openDays) return today
    var date = today.plusDays(1)
    repeat(8) {
        if (date.dayOfWeek in market.openDays) return date
        date = date.plusDays(1)
    }
    return today
}

private fun barsFor(
    market: Market,
    dayStart: Instant,
    dayEnd: Instant,
    extended: Boolean,
): List<DrawnBar> {
    val total = Duration.between(dayStart, dayEnd).toMillis().coerceAtLeast(1)
    var date = dayStart.atZone(market.zone).toLocalDate().minusDays(1)
    val last = dayEnd.atZone(market.zone).toLocalDate()
    val bars = mutableListOf<DrawnBar>()
    while (!date.isAfter(last)) {
        for (window in windows(market, date, extended)) {
            val start = maxOf(window.start, dayStart)
            val end = minOf(window.end, dayEnd)
            if (!end.isAfter(start)) continue
            val startFraction = Duration.between(dayStart, start).toMillis().toFloat() / total
            val endFraction = Duration.between(dayStart, end).toMillis().toFloat() / total
            bars += DrawnBar(
                start = startFraction.coerceIn(0f, 1f),
                end = endFraction.coerceIn(0f, 1f),
                kind = window.kind,
            )
        }
        date = date.plusDays(1)
    }
    return bars
}

private fun inRegular(market: Market, instant: Instant): Boolean {
    val date = instant.atZone(market.zone).toLocalDate()
    return windows(market, date, extended = false).any { window ->
        (window.kind == DrawKind.REGULAR || window.kind == DrawKind.FX) &&
            !instant.isBefore(window.start) &&
            instant.isBefore(window.end)
    }
}

private fun density(dayStart: Instant, dayEnd: Instant): List<Int> {
    val total = Duration.between(dayStart, dayEnd).toMillis().coerceAtLeast(1)
    val buckets = 48
    return List(buckets) { index ->
        val sample = dayStart.plusMillis(total * (index * 2L + 1L) / (buckets * 2L))
        MarketCatalog.equities.count { inRegular(it, sample) }
    }
}

private fun peak(dayStart: Instant, dayEnd: Instant, density: List<Int>): Peak {
    val maxCount = density.maxOrNull() ?: 0
    if (maxCount <= 0 || density.isEmpty()) return Peak(dayStart, dayEnd, 0)
    var bestStart = 0
    var bestEnd = 0
    var index = 0
    while (index < density.size) {
        if (density[index] == maxCount) {
            var end = index
            while (end < density.size && density[end] == maxCount) end++
            if (end - index > bestEnd - bestStart) {
                bestStart = index
                bestEnd = end
            }
            index = end
        } else {
            index++
        }
    }
    val total = Duration.between(dayStart, dayEnd).toMillis()
    val count = density.size.toLong()
    return Peak(
        start = dayStart.plusMillis(total * bestStart / count),
        end = dayStart.plusMillis(total * bestEnd / count),
        count = maxCount,
    )
}

private fun peakText(peak: Peak, now: Instant, zone: ZoneId): String {
    if (peak.count <= 0) return "这个参考日没有常规交易"
    val window = formatRange(peak.start, peak.end, zone)
    val during = !now.isBefore(peak.start) && now.isBefore(peak.end)
    return if (during) {
        "现在就是今日峰值 · $window · ${peak.count} 市同时开市"
    } else {
        "今日峰值 $window · ${peak.count} 市同时开市"
    }
}

private fun headline(equities: List<MarketSnapshot>): String {
    val open = equities.filter { it.phase == Phase.OPEN }.map { it.market.shortName }
    val lunch = equities.filter { it.phase == Phase.LUNCH }.map { it.market.shortName }
    val pre = equities.filter { it.phase == Phase.PRE }.map { it.market.shortName }
    val after = equities.filter { it.phase == Phase.AFTER }.map { it.market.shortName }
    return when {
        open.size in 1..4 -> open.joinToString("、") + " 开市"
        open.size > 4 -> "${open.size} 个市场同时开市"
        lunch.size in 1..4 -> lunch.joinToString("、") + " 午休"
        lunch.size > 4 -> "${lunch.size} 个市场正在午休"
        pre.size in 1..3 -> pre.joinToString("、") + " 处于盘前"
        pre.size > 3 -> "${pre.size} 个市场处于盘前"
        after.size in 1..3 -> after.joinToString("、") + " 处于盘后"
        after.size > 3 -> "${after.size} 个市场处于盘后"
        else -> "主要股票市场目前都在休市"
    }
}

private fun regionStats(equities: List<MarketSnapshot>): List<RegionStat> {
    val order = listOf(Region.ASIA, Region.EUROPE, Region.AMERICAS, Region.MIDDLE_EAST, Region.AFRICA)
    return order.map { region ->
        val group = equities.filter { it.market.region == region }
        RegionStat(
            region = region,
            open = group.count { it.phase == Phase.OPEN },
            total = group.size,
        )
    }
}

private fun weeklyStats(): List<WeeklyStat> {
    val ranked = MarketCatalog.equities.sortedByDescending { weeklyMinutes(it) }
    return ranked.mapIndexed { index, market ->
        WeeklyStat(market = market, minutes = weeklyMinutes(market), rank = index + 1)
    }
}

private fun weeklySummary(weekly: List<WeeklyStat>): String {
    val longest = weekly.firstOrNull() ?: return ""
    val shortest = weekly.lastOrNull() ?: return ""
    val longNames = weekly
        .filter { it.minutes == longest.minutes }
        .joinToString("、") { it.market.shortName }
    val shortNames = weekly
        .filter { it.minutes == shortest.minutes }
        .joinToString("、") { it.market.shortName }
    return "${longNames}最长，每周 ${formatWeekly(longest.minutes)}。${shortNames}最短，每周 ${formatWeekly(shortest.minutes)}。"
}

private fun overlaps(now: Instant, zone: ZoneId): List<OverlapInsight> {
    val equity = choose(equityPairs.mapNotNull { insight(it, now, zone) })
    val fx = choose(fxPairs.mapNotNull { insight(it, now, zone) })
    return listOfNotNull(equity, fx)
}

private fun choose(items: List<OverlapInsight>): OverlapInsight? {
    val active = items.filter { it.active }.minByOrNull { it.priority }
    return active ?: items.minByOrNull { it.startsAt }
}

private fun insight(pair: PairDef, now: Instant, zone: ZoneId): OverlapInsight? {
    val left = MarketCatalog.byId[pair.left] ?: return null
    val right = MarketCatalog.byId[pair.right] ?: return null
    val from = now.minus(Duration.ofHours(18))
    val to = now.plus(Duration.ofHours(96))
    val found = intersect(intervals(left, from, to), intervals(right, from, to))
    val chosen = found.firstOrNull { !now.isBefore(it.first) && now.isBefore(it.second) }
        ?: found.filter { it.first.isAfter(now) }.minByOrNull { it.first }
        ?: return null
    val active = !now.isBefore(chosen.first) && now.isBefore(chosen.second)
    return OverlapInsight(
        title = pair.title,
        blurb = pair.blurb,
        active = active,
        stateLabel = if (active) "进行中" else "下一次",
        countdownText = if (active) {
            "剩余 ${countdown(now, chosen.second)}"
        } else {
            "还有 ${countdown(now, chosen.first)}"
        },
        windowText = formatRange(chosen.first, chosen.second, zone),
        priority = pair.priority,
        startsAt = chosen.first,
    )
}

private fun intervals(market: Market, from: Instant, to: Instant): List<Pair<Instant, Instant>> {
    var date = from.atZone(market.zone).toLocalDate().minusDays(1)
    val last = to.atZone(market.zone).toLocalDate()
    val result = mutableListOf<Pair<Instant, Instant>>()
    while (!date.isAfter(last)) {
        for (window in windows(market, date, extended = false)) {
            if (window.kind != DrawKind.REGULAR && window.kind != DrawKind.FX) continue
            if (window.end.isAfter(from) && window.start.isBefore(to)) {
                result += window.start to window.end
            }
        }
        date = date.plusDays(1)
    }
    return result
}

private fun intersect(
    left: List<Pair<Instant, Instant>>,
    right: List<Pair<Instant, Instant>>,
): List<Pair<Instant, Instant>> {
    val result = mutableListOf<Pair<Instant, Instant>>()
    for (first in left) {
        for (second in right) {
            val start = maxOf(first.first, second.first)
            val end = minOf(first.second, second.second)
            if (Duration.between(start, end).toMinutes() >= 1) {
                result += start to end
            }
        }
    }
    return result.sortedBy { it.first }
}
