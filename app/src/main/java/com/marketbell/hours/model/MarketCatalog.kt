package com.marketbell.hours.model

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId

/**
 * 常规现金交易时段，当地交易所时间。
 * 盘前、盘后只收录连续交易或有明确集合竞价的时段；法定假日不在这里。
 */
object MarketCatalog {
    private val weekdays = setOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
    )

    private val gulf = setOf(
        DayOfWeek.SUNDAY,
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
    )

    val equities: List<Market> = listOf(
        equity(
            id = "asx",
            shortName = "悉尼",
            city = "悉尼",
            exchange = "ASX · 澳洲证券",
            region = Region.ASIA,
            zone = "Australia/Sydney",
            note = "07:00 起可委托，10:00 连续交易至 16:00。澳大利亚有夏令时。",
            spans = listOf(
                pre("07:00", "10:00", "盘前委托"),
                regular("10:00", "16:00", "常规"),
            ),
        ),
        equity(
            id = "tse",
            shortName = "东京",
            city = "东京",
            exchange = "东证 · TSE",
            region = Region.ASIA,
            zone = "Asia/Tokyo",
            note = "前场 09:00–11:30，后场 12:30–15:00，中间休市。日本无夏令时。",
            spans = listOf(
                pre("08:00", "09:00", "开盘准备"),
                regular("09:00", "11:30", "前场"),
                regular("12:30", "15:00", "后场"),
            ),
        ),
        equity(
            id = "krx",
            shortName = "首尔",
            city = "首尔",
            exchange = "KRX · 韩国交易所",
            region = Region.ASIA,
            zone = "Asia/Seoul",
            note = "2016 年起取消午休，09:00–15:30 连续交易。",
            spans = listOf(regular("09:00", "15:30", "常规")),
        ),
        equity(
            id = "sse",
            shortName = "沪深",
            city = "上海",
            exchange = "上交所 · 深交所",
            region = Region.ASIA,
            zone = "Asia/Shanghai",
            note = "沪深主时段相同。09:15 开盘集合竞价，11:30–13:00 午休。",
            spans = listOf(
                pre("09:15", "09:25", "开盘集合"),
                regular("09:30", "11:30", "早盘"),
                regular("13:00", "15:00", "午盘"),
            ),
        ),
        equity(
            id = "hkex",
            shortName = "香港",
            city = "香港",
            exchange = "港交所 · HKEX",
            region = Region.ASIA,
            zone = "Asia/Hong_Kong",
            note = "09:00 为开市前时段，09:30–12:00 与 13:00–16:00 为持续交易。",
            spans = listOf(
                pre("09:00", "09:30", "开市前"),
                regular("09:30", "12:00", "早市"),
                regular("13:00", "16:00", "午市"),
            ),
        ),
        equity(
            id = "twse",
            shortName = "台北",
            city = "台北",
            exchange = "证交所 · TWSE",
            region = Region.ASIA,
            zone = "Asia/Taipei",
            note = "08:30 起开盘集合，09:00–13:30 连续交易。",
            spans = listOf(
                pre("08:30", "09:00", "开盘集合"),
                regular("09:00", "13:30", "常规"),
            ),
        ),
        equity(
            id = "sgx",
            shortName = "新加坡",
            city = "新加坡",
            exchange = "新交所 · SGX",
            region = Region.ASIA,
            zone = "Asia/Singapore",
            note = "证券 09:00–12:00、13:00–17:00。08:30 为开盘集合。",
            spans = listOf(
                pre("08:30", "09:00", "开盘集合"),
                regular("09:00", "12:00", "早盘"),
                regular("13:00", "17:00", "午盘"),
            ),
        ),
        equity(
            id = "nse",
            shortName = "孟买",
            city = "孟买",
            exchange = "NSE · 印度国家证券",
            region = Region.ASIA,
            zone = "Asia/Kolkata",
            note = "09:00 开盘前集合，09:15–15:30 连续交易。印度无夏令时。",
            spans = listOf(
                pre("09:00", "09:15", "开盘集合"),
                regular("09:15", "15:30", "常规"),
            ),
        ),
        equity(
            id = "tadawul",
            shortName = "利雅得",
            city = "利雅得",
            exchange = "塔达乌尔 · Tadawul",
            region = Region.MIDDLE_EAST,
            zone = "Asia/Riyadh",
            openDays = gulf,
            note = "周日至周四开市，周五、周六休市。10:00–15:00 连续交易。",
            spans = listOf(
                pre("09:30", "10:00", "开盘前"),
                regular("10:00", "15:00", "常规"),
            ),
        ),
        equity(
            id = "jse",
            shortName = "约堡",
            city = "约翰内斯堡",
            exchange = "JSE · 南非证交所",
            region = Region.AFRICA,
            zone = "Africa/Johannesburg",
            note = "09:00–17:00，南非时间，周一至周五。",
            spans = listOf(regular("09:00", "17:00", "常规")),
        ),
        equity(
            id = "lse",
            shortName = "伦敦",
            city = "伦敦",
            exchange = "LSE · 伦敦证券",
            region = Region.EUROPE,
            zone = "Europe/London",
            note = "08:00–16:30 连续交易，07:50 起为开盘集合竞价。英国有夏令时。",
            spans = listOf(
                pre("07:50", "08:00", "开盘集合"),
                regular("08:00", "16:30", "常规"),
            ),
        ),
        equity(
            id = "xetra",
            shortName = "法兰克福",
            city = "法兰克福",
            exchange = "Xetra · 德意志交易所",
            region = Region.EUROPE,
            zone = "Europe/Berlin",
            note = "09:00–17:30，欧洲中部时间，有夏令时。",
            spans = listOf(regular("09:00", "17:30", "常规")),
        ),
        equity(
            id = "euronext",
            shortName = "巴黎",
            city = "巴黎",
            exchange = "Euronext · 泛欧交易所",
            region = Region.EUROPE,
            zone = "Europe/Paris",
            note = "以巴黎为代表。阿姆斯特丹、布鲁塞尔、里斯本的主时段相同。",
            spans = listOf(regular("09:00", "17:30", "常规")),
        ),
        equity(
            id = "six",
            shortName = "苏黎世",
            city = "苏黎世",
            exchange = "SIX · 瑞士交易所",
            region = Region.EUROPE,
            zone = "Europe/Zurich",
            note = "09:00–17:20，瑞士时间，有夏令时。",
            spans = listOf(regular("09:00", "17:20", "常规")),
        ),
        equity(
            id = "b3",
            shortName = "圣保罗",
            city = "圣保罗",
            exchange = "B3 · 巴西交易所",
            region = Region.AMERICAS,
            zone = "America/Sao_Paulo",
            note = "按 10:00–17:00 计，其中 16:55 后为收盘集合竞价。巴西已取消夏令时。",
            spans = listOf(regular("10:00", "17:00", "常规")),
        ),
        equity(
            id = "bmv",
            shortName = "墨西哥",
            city = "墨西哥城",
            exchange = "BMV · 墨西哥证交所",
            region = Region.AMERICAS,
            zone = "America/Mexico_City",
            note = "08:30–15:00，墨西哥城时间。大部分地区已取消夏令时。",
            spans = listOf(regular("08:30", "15:00", "常规")),
        ),
        equity(
            id = "nyse",
            shortName = "纽约",
            city = "纽约",
            exchange = "NYSE · Nasdaq",
            region = Region.AMERICAS,
            zone = "America/New_York",
            note = "纽约证券交易所与纳斯达克常规时段相同：09:30–16:00。盘前 04:00 起，盘后至 20:00。",
            spans = listOf(
                pre("04:00", "09:30", "盘前"),
                regular("09:30", "16:00", "常规"),
                after("16:00", "20:00", "盘后"),
            ),
        ),
        equity(
            id = "tsx",
            shortName = "多伦多",
            city = "多伦多",
            exchange = "TSX · 多伦多证券",
            region = Region.AMERICAS,
            zone = "America/Toronto",
            note = "09:30–16:00。盘前 07:00 起，盘后至 17:00。与纽约同属美东时间。",
            spans = listOf(
                pre("07:00", "09:30", "盘前"),
                regular("09:30", "16:00", "常规"),
                after("16:00", "17:00", "盘后"),
            ),
        ),
    )

    val fx: List<Market> = listOf(
        fx(
            id = "fx-sydney",
            shortName = "悉尼外汇",
            city = "悉尼",
            zone = "Australia/Sydney",
            start = "08:00",
            end = "17:00",
            note = "悉尼时间 08:00–17:00 的外汇活跃段，不是交易所开关。",
        ),
        fx(
            id = "fx-tokyo",
            shortName = "东京外汇",
            city = "东京",
            zone = "Asia/Tokyo",
            start = "09:00",
            end = "18:00",
            note = "东京时间 09:00–18:00。与伦敦股票现金时段通常接不上，外汇则会重叠。",
        ),
        fx(
            id = "fx-london",
            shortName = "伦敦外汇",
            city = "伦敦",
            zone = "Europe/London",
            start = "08:00",
            end = "17:00",
            note = "伦敦时间 08:00–17:00，是全球外汇最深的一段。",
        ),
        fx(
            id = "fx-newyork",
            shortName = "纽约外汇",
            city = "纽约",
            zone = "America/New_York",
            start = "08:00",
            end = "17:00",
            note = "纽约时间 08:00–17:00。零售外汇通常从周日约 17:00 延续到周五同一时刻，这里只画工作日最活跃的一段。",
        ),
    )

    val all: List<Market> = equities + fx

    val byId: Map<String, Market> = all.associateBy { it.id }

    private fun equity(
        id: String,
        shortName: String,
        city: String,
        exchange: String,
        region: Region,
        zone: String,
        note: String,
        openDays: Set<DayOfWeek> = weekdays,
        spans: List<Span>,
    ): Market = Market(
        id = id,
        shortName = shortName,
        city = city,
        exchange = exchange,
        region = region,
        zone = ZoneId.of(zone),
        spans = spans,
        openDays = openDays,
        note = note,
        assetClass = AssetClass.EQUITY,
    )

    private fun fx(
        id: String,
        shortName: String,
        city: String,
        zone: String,
        start: String,
        end: String,
        note: String,
    ): Market = Market(
        id = id,
        shortName = shortName,
        city = city,
        exchange = "外汇活跃时段",
        region = Region.FX,
        zone = ZoneId.of(zone),
        spans = listOf(regular(start, end, "活跃")),
        openDays = weekdays,
        note = note,
        assetClass = AssetClass.FX,
    )

    private fun regular(start: String, end: String, name: String): Span =
        span(start, end, SessionKind.REGULAR, name)

    private fun pre(start: String, end: String, name: String): Span =
        span(start, end, SessionKind.PRE, name)

    private fun after(start: String, end: String, name: String): Span =
        span(start, end, SessionKind.AFTER, name)

    private fun span(start: String, end: String, kind: SessionKind, name: String): Span = Span(
        start = LocalTime.parse(start),
        end = LocalTime.parse(end),
        kind = kind,
        name = name,
    )
}
