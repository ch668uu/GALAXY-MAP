package com.galaxymap.app.ui.components

import androidx.compose.ui.graphics.Color
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.NebulaViolet
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.WarningOrange
import com.galaxymap.app.ui.theme.WarningRed
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val symbols = DecimalFormatSymbols(Locale.CHINA)

fun formatLightYears(value: Double, compact: Boolean = true): String {
    if (value <= 0.0) return "本地"
    return when {
        value < 0.000001 -> "${DecimalFormat("0.####", symbols).format(value * 63_241.1)} AU"
        value < 0.01 -> "${DecimalFormat("0.##", symbols).format(value * 63_241.1)} AU"
        value < 1.0 -> "${DecimalFormat("0.00", symbols).format(value)} 光年"
        value < 1_000.0 -> "${DecimalFormat(if (compact) "0.0" else "0.00", symbols).format(value)} 光年"
        value < 100_000.0 -> "${DecimalFormat("#,##0", symbols).format(value)} 光年"
        value < 10_000_000.0 -> "${DecimalFormat("#,##0.#", symbols).format(value / 10_000.0)} 万光年"
        else -> "${DecimalFormat("#,##0.##", symbols).format(value / 100_000_000.0)} 亿光年"
    }
}

fun formatRouteDistance(value: Double): String {
    if (value <= 0.0) return "0 光年"
    if (value < 0.01) {
        val lightMinutes = value * 525_600.0
        return if (lightMinutes < 1.0) {
            "${DecimalFormat("0", symbols).format(lightMinutes * 60.0)} 光秒"
        } else {
            "${DecimalFormat("0.0", symbols).format(lightMinutes)} 光分"
        }
    }
    if (value < 1.0) return "${DecimalFormat("0.000", symbols).format(value)} 光年"
    if (value < 10_000.0) return "${DecimalFormat("#,##0.0", symbols).format(value)} 光年"
    return "${DecimalFormat("#,##0", symbols).format(value)} 光年"
}

fun formatInstructionDistance(lightYears: Double): String {
    if (lightYears <= 0.0) return "即将抵达"
    val lightMinutes = lightYears * 525_600.0
    return when {
        lightMinutes < 1.0 -> "${DecimalFormat("0", symbols).format(lightMinutes * 60.0)} 光秒"
        lightMinutes < 120.0 -> "${DecimalFormat("0.0", symbols).format(lightMinutes)} 光分"
        lightYears < 10.0 -> "${DecimalFormat("0.000", symbols).format(lightYears)} 光年"
        else -> formatRouteDistance(lightYears)
    }
}

fun formatDurationMinutes(minutes: Int): String {
    if (minutes < 60) return "$minutes 分钟"
    val hours = minutes / 60
    val rest = minutes % 60
    if (hours < 24) return if (rest == 0) "$hours 小时" else "$hours 小时 $rest 分"
    val days = hours / 24
    val hourRest = hours % 24
    return if (hourRest == 0) "$days 天" else "$days 天 $hourRest 小时"
}

fun formatCountdown(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val secs = safe % 60
    return if (hours > 0) {
        String.format(Locale.CHINA, "%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.CHINA, "%02d:%02d", minutes, secs)
    }
}

fun formatClock(epochMillis: Long): String {
    return java.text.SimpleDateFormat("HH:mm", Locale.CHINA).format(java.util.Date(epochMillis))
}

fun formatDateTime(epochMillis: Long): String {
    return java.text.SimpleDateFormat("yyyy.MM.dd  HH:mm", Locale.CHINA)
        .format(java.util.Date(epochMillis))
}

fun formatTemperature(celsius: Int): String {
    return when {
        celsius >= 10000 -> "${DecimalFormat("#,##0", symbols).format(celsius)} °C"
        abs(celsius) >= 1000 -> "${DecimalFormat("#,##0", symbols).format(celsius)} °C"
        else -> "$celsius °C"
    }
}

fun formatGravity(gravity: Double): String {
    if (gravity <= 0.0) return "微重力"
    return "${DecimalFormat("0.00", symbols).format(gravity)} G"
}

fun formatRating(rating: Float): String = DecimalFormat("0.0", symbols).format(rating)

fun formatCount(count: Int): String = DecimalFormat("#,##0", symbols).format(count)

fun formatEnergy(units: Int): String {
    return when {
        units >= 10_000 -> "${DecimalFormat("0.0", symbols).format(units / 10_000.0)} 万 UE"
        units >= 1_000 -> "${DecimalFormat("#,##0", symbols).format(units)} UE"
        else -> "$units UE"
    }
}

fun riskLabel(level: Int): String = when (level.coerceIn(0, 5)) {
    0 -> "无风险"
    1 -> "低风险"
    2 -> "轻度风险"
    3 -> "中度风险"
    4 -> "高风险"
    else -> "极高风险"
}

fun riskShortLabel(level: Int): String = when (level.coerceIn(0, 5)) {
    0 -> "安全"
    1 -> "低"
    2 -> "中"
    3 -> "较高"
    4 -> "高"
    else -> "极高"
}

fun riskColor(level: Int): Color = when (level.coerceIn(0, 5)) {
    0, 1 -> SpaceGreen
    2 -> Cyan
    3 -> StellarGold
    4 -> WarningOrange
    else -> WarningRed
}

fun dangerAccent(colorHex: String): Color = parseColor(colorHex, Cyan)

fun parseColor(hex: String, fallback: Color = Cyan): Color {
    return runCatching {
        val clean = hex.removePrefix("#")
        when (clean.length) {
            6 -> Color(0xFF000000 or clean.toLong(16))
            8 -> Color(clean.toLong(16))
            else -> fallback
        }
    }.getOrDefault(fallback)
}

fun starGrade(rating: Float): String {
    val full = rating.roundToInt().coerceIn(0, 5)
    return "★".repeat(full) + "☆".repeat(5 - full)
}

fun travelModeHint(modeName: String): String = when (modeName) {
    "WARP" -> "曲速稳定 · 信号良好"
    "HYPERSPACE" -> "快速跃迁 · 能耗较高"
    "WORMHOLE" -> "通道穿越 · 风险未知"
    "SUBSPACE" -> "低速安全 · 救援覆盖"
    "LINER" -> "公共班线 · 经济舒适"
    else -> "标准航行"
}

fun modeColor(mode: String): Color = when (mode) {
    "WARP" -> Cyan
    "HYPERSPACE" -> WarningOrange
    "WORMHOLE" -> NebulaViolet
    "SUBSPACE" -> SpaceGreen
    "LINER" -> StellarGold
    else -> Cyan
}
