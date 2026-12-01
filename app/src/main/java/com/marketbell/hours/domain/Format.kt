package com.marketbell.hours.domain

import com.marketbell.hours.model.ReferenceZone
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private val hoursMinutes: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val hoursMinutesSeconds: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
private val monthDay: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日")

private val weekLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

fun DayOfWeek.zh(): String = weekLabels[value - 1]

fun formatHm(time: ZonedDateTime): String = hoursMinutes.format(time)

fun formatHms(time: ZonedDateTime): String = hoursMinutesSeconds.format(time)

fun formatMonthDay(time: ZonedDateTime): String = monthDay.format(time)

fun formatRange(start: Instant, end: Instant, zone: ZoneId): String {
    val startTime = start.atZone(zone)
    val endTime = end.atZone(zone)
    val endText = when {
        endTime.toLocalDate().isAfter(startTime.toLocalDate()) &&
            endTime.toLocalTime() == LocalTime.MIDNIGHT -> "24:00"
        endTime.toLocalDate().isAfter(startTime.toLocalDate()) -> "次日 ${hoursMinutes.format(endTime)}"
        else -> hoursMinutes.format(endTime)
    }
    return "${hoursMinutes.format(startTime)}–$endText"
}

fun formatAppointment(instant: Instant, zone: ZoneId): String {
    val time = instant.atZone(zone)
    return "${time.dayOfWeek.zh()} ${hoursMinutes.format(time)}"
}

fun countdown(from: Instant, to: Instant): String {
    val seconds = Duration.between(from, to).seconds
    if (seconds <= 30) return "不到1分"
    val minutes = seconds / 60
    val days = minutes / (24 * 60)
    val hours = (minutes / 60) % 24
    val mins = minutes % 60
    return when {
        days > 0 && hours > 0 -> "${days}天${hours}小时"
        days > 0 -> "${days}天"
        hours > 0 && mins > 0 -> "${hours}小时${mins}分"
        hours > 0 -> "${hours}小时"
        mins > 0 -> "${mins}分"
        else -> "不到1分"
    }
}

fun formatWeekly(minutes: Int): String {
    val hours = minutes / 60
    val remain = minutes % 60
    return if (remain == 0) "$hours 小时" else "$hours 小时 $remain 分"
}

fun openDaysLabel(days: Set<DayOfWeek>): String {
    val weekdays = setOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
    )
    val gulf = setOf(
        DayOfWeek.SUNDAY,
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
    )
    return when (days) {
        weekdays -> "周一至周五"
        gulf -> "周日至周四"
        else -> DayOfWeek.entries.filter { it in days }.joinToString("、") { it.zh() }
    }
}

fun offsetLabel(zone: ZoneId, now: Instant): String {
    val total = zone.rules.getOffset(now).totalSeconds
    val sign = if (total >= 0) "+" else "-"
    val absolute = abs(total)
    val hours = absolute / 3600
    val minutes = (absolute % 3600) / 60
    return if (minutes == 0) {
        "GMT$sign$hours"
    } else {
        "GMT$sign$hours:${minutes.toString().padStart(2, '0')}"
    }
}

fun dayBounds(now: Instant, zone: ZoneId): Pair<Instant, Instant> {
    val date = now.atZone(zone).toLocalDate()
    val start = date.atStartOfDay(zone).toInstant()
    val end = date.plusDays(1).atStartOfDay(zone).toInstant()
    return start to end
}

fun dayFraction(now: Instant, zone: ZoneId): Float {
    val (start, end) = dayBounds(now, zone)
    val total = Duration.between(start, end).toMillis().coerceAtLeast(1)
    val elapsed = Duration.between(start, now).toMillis().coerceIn(0, total)
    return elapsed.toFloat() / total.toFloat()
}

private val cityNames = mapOf(
    "Asia/Shanghai" to "北京",
    "Asia/Chongqing" to "北京",
    "Asia/Urumqi" to "乌鲁木齐",
    "Asia/Hong_Kong" to "香港",
    "Asia/Tokyo" to "东京",
    "Asia/Singapore" to "新加坡",
    "Asia/Seoul" to "首尔",
    "Asia/Taipei" to "台北",
    "Asia/Kolkata" to "印度",
    "Asia/Dubai" to "迪拜",
    "Asia/Riyadh" to "利雅得",
    "Europe/London" to "伦敦",
    "Europe/Berlin" to "柏林",
    "Europe/Paris" to "巴黎",
    "Europe/Zurich" to "苏黎世",
    "America/New_York" to "纽约",
    "America/Toronto" to "多伦多",
    "America/Chicago" to "芝加哥",
    "America/Los_Angeles" to "洛杉矶",
    "America/Sao_Paulo" to "圣保罗",
    "America/Mexico_City" to "墨西哥城",
    "Australia/Sydney" to "悉尼",
    "Africa/Johannesburg" to "约翰内斯堡",
)

fun placeName(reference: ReferenceZone, zone: ZoneId): String {
    if (reference != ReferenceZone.DEVICE) return reference.label
    return cityNames[zone.id] ?: zone.id.substringAfterLast('/').replace('_', ' ')
}
