package com.galaxymap.app.ui.profile

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.data.model.HistoryEntry
import com.galaxymap.app.data.model.RadioSegment
import com.galaxymap.app.data.model.WeatherReport
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.SectionHeader
import com.galaxymap.app.ui.components.formatLightYears
import com.galaxymap.app.ui.components.formatRouteDistance
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.components.riskColor
import com.galaxymap.app.ui.components.riskLabel
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Divider
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.Panel
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary
import com.galaxymap.app.ui.theme.WarningOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun RadioScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentlyPlaying = state.radio.firstOrNull { it.id == state.speakingRadioId }

    ProfileScaffold(
        title = "星际交通广播",
        subtitle = "银河交通台 · 全天候航道播报",
        onBack = onBack,
        actions = {
            NeonBadge("LIVE", color = WarningOrange, icon = Icons.Rounded.Radio)
        },
    ) {
        item {
            NowPlayingCard(
                segment = currentlyPlaying,
                onStop = viewModel::stopRadio,
            )
            Spacer(Modifier.height(18.dp))
            SectionHeader(title = "今日节目", trailing = "${state.radio.size} 段广播")
            Spacer(Modifier.height(10.dp))
        }
        items(state.radio.size) { index ->
            val segment = state.radio[index]
            RadioCard(
                segment = segment,
                playing = state.speakingRadioId == segment.id,
                onPlay = { viewModel.playRadio(segment) },
            )
            Spacer(Modifier.height(9.dp))
        }
    }
}

@Composable
private fun NowPlayingCard(
    segment: RadioSegment?,
    onStop: () -> Unit,
) {
    val accent = segment?.let { parseColor(it.accent) } ?: WarningOrange
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.14f), Panel.copy(alpha = 0.82f)),
                ),
            )
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
            .padding(15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Podcasts, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (segment != null) "正在播报" else "等待收听",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
                Text(
                    segment?.title ?: "选择下方节目开始收听",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    segment?.host ?: "银河交通台 · 主播 AI 待命",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
            if (segment != null) {
                AudioBars(accent)
                Spacer(Modifier.width(5.dp))
                IconButton(onClick = onStop) {
                    Icon(Icons.Rounded.Pause, contentDescription = "停止播报", tint = accent)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = segment?.summary ?: "星际交通广播由银河交通管理局提供，覆盖主要航道的实时路况、天气与法规提醒。",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun AudioBars(color: Color) {
    val transition = rememberInfiniteTransition(label = "audio-bars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "audio-phase",
    )
    Canvas(Modifier.size(width = 26.dp, height = 22.dp)) {
        val barWidth = 3f
        val gap = 4f
        repeat(4) { index ->
            val factor = 0.35f + 0.65f * kotlin.math.abs(sin(phase * PI + index * 0.8f)).toFloat()
            val barHeight = size.height * factor
            drawRoundRect(
                color = color.copy(alpha = 0.7f),
                topLeft = Offset(index * (barWidth + gap), size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f),
            )
        }
    }
}

@Composable
private fun RadioCard(
    segment: RadioSegment,
    playing: Boolean,
    onPlay: () -> Unit,
) {
    val accent = parseColor(segment.accent)
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (playing) accent.copy(alpha = 0.6f) else Divider,
        contentPadding = PaddingValues(12.dp),
        onClick = onPlay,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        segment.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${segment.host} · ${segment.durationMinutes} 分钟",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                NeonBadge(
                    if (playing) "播出中" else segment.tag,
                    color = accent,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                segment.content,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = if (playing) 12 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (playing) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioBars(accent)
                    Spacer(Modifier.width(7.dp))
                    Text("正在通过舰载语音播报", style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var refreshing by remember { mutableStateOf(false) }
    var syncCount by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()

    ProfileScaffold(
        title = "星际天气",
        subtitle = "银河气象台 · 实时环境监测",
        onBack = onBack,
        actions = {
            IconButton(
                onClick = {
                    if (!refreshing) {
                        refreshing = true
                        scope.launch {
                            delay(900)
                            refreshing = false
                            syncCount += 1
                        }
                    }
                },
            ) {
                if (refreshing) {
                    CircularProgressIndicator(
                        color = Cyan,
                        strokeWidth = 1.5.dp,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "刷新天气", tint = TextSecondary)
                }
            }
        },
    ) {
        item {
            Text(
                text = if (syncCount > 0) {
                    "已同步 ${syncCount} 次 · 深空中继站刚刚更新"
                } else {
                    "数据来源：银河气象台深空中继站"
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Spacer(Modifier.height(12.dp))
        }
        items(state.weather.size) { index ->
            WeatherCard(state.weather[index])
            Spacer(Modifier.height(9.dp))
        }
        item {
            Spacer(Modifier.height(10.dp))
            Text(
                "星际天气为模拟数据，仅供 GALAXY MAP 航行规划参考。遇到等离子风暴请及时绕行。",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun WeatherCard(weather: WeatherReport) {
    val accent = parseColor(weather.accent)
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.22f),
        contentPadding = PaddingValues(13.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Thunderstorm, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        weather.region,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Text(
                        "更新于 ${weather.updated}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                NeonBadge(weather.condition, color = accent)
            }
            Spacer(Modifier.height(9.dp))
            Text(
                weather.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                WeatherMetric(Icons.Rounded.Thermostat, "${weather.temperatureK} K", Modifier.weight(1f))
                WeatherMetric(Icons.Rounded.WindPower, weather.solarWind, Modifier.weight(1f))
                WeatherMetric(Icons.Rounded.Visibility, weather.visibility, Modifier.weight(1f))
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("风险等级", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Spacer(Modifier.width(8.dp))
                repeat(5) { index ->
                    Box(
                        Modifier
                            .padding(end = 3.dp)
                            .width(18.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (index < weather.risk) riskColor(weather.risk) else Color(0xFF213247)),
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(riskLabel(weather.risk), style = MaterialTheme.typography.labelSmall, color = riskColor(weather.risk))
            }
        }
    }
}

@Composable
private fun WeatherMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFF081321))
            .padding(horizontal = 7.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(3.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
    }
}

@Composable
fun StatsScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val totalEvents = state.history.sumOf { it.eventCount }
    val favoriteTypes = state.favorites.groupingBy { it.type.displayName }.eachCount().entries
        .sortedByDescending { it.value }
        .take(3)
    ProfileScaffold(
        title = "航行统计",
        subtitle = "你的银河探索档案",
        onBack = onBack,
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigStat("累计航程", formatRouteDistance(state.userData.totalDistanceLy), StellarGold, Modifier.weight(1.35f))
                BigStat("导航次数", "${state.userData.navigationCount}", Cyan, Modifier.weight(0.85f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigStat("动态事件", "$totalEvents", WarningOrange, Modifier.weight(1f))
                BigStat("收藏坐标", "${state.favorites.size}", NebulaPink, Modifier.weight(1f))
                BigStat("星图覆盖", "${state.destinationCount}", SpaceGreen, Modifier.weight(1f))
            }
            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "最近航程", trailing = "最近 ${state.history.size.coerceAtMost(7)} 次")
            Spacer(Modifier.height(10.dp))
        }
        if (state.history.isEmpty()) {
            item {
                EmptyState(
                    title = "暂无航行数据",
                    description = "完成一次导航后，这里会生成你的星际里程图表。",
                    icon = Icons.Rounded.Equalizer,
                )
            }
        } else {
            item {
                DistanceChart(state.history.take(7))
                Spacer(Modifier.height(18.dp))
            }
            item {
                SectionHeader(title = "星际成就", trailing = "${state.history.size} 次航行解锁")
                Spacer(Modifier.height(10.dp))
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AchievementRow(
                        title = "初次跃迁",
                        description = "完成第一次星际导航",
                        unlocked = state.userData.navigationCount > 0,
                    )
                    AchievementRow(
                        title = "百光年旅人",
                        description = "累计航行超过 100 光年",
                        unlocked = state.userData.totalDistanceLy > 100,
                    )
                    AchievementRow(
                        title = "银河常客",
                        description = "完成 5 次导航",
                        unlocked = state.userData.navigationCount >= 5,
                    )
                    AchievementRow(
                        title = "事件幸存者",
                        description = "在航行中处理至少 3 个动态事件",
                        unlocked = totalEvents >= 3,
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
            if (favoriteTypes.isNotEmpty()) {
                item {
                    SectionHeader(title = "偏好目的地")
                    Spacer(Modifier.height(9.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        favoriteTypes.forEach { (type, count) ->
                            NeonBadge("$type ×$count", color = Cyan)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun BigStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = 0.68f))
            .border(1.dp, Divider, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun DistanceChart(history: List<HistoryEntry>) {
    val maxDistance = history.maxOfOrNull { it.distanceLy }?.coerceAtLeast(1.0) ?: 1.0
    val bars = history.reversed()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(Panel.copy(alpha = 0.6f))
            .border(1.dp, Divider, RoundedCornerShape(17.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("每次航行距离", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(Modifier.weight(1f))
            Text("最大 ${formatRouteDistance(maxDistance)}", style = MaterialTheme.typography.labelSmall, color = StellarGold)
        }
        Spacer(Modifier.height(12.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(120.dp),
        ) {
            val barSpace = size.width / bars.size.coerceAtLeast(1)
            val barWidth = barSpace * 0.42f
            bars.forEachIndexed { index, entry ->
                val fraction = (entry.distanceLy / maxDistance).toFloat().coerceIn(0.08f, 1f)
                val barHeight = size.height * fraction
                val x = index * barSpace + (barSpace - barWidth) / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Cyan, Cyan.copy(alpha = 0.18f)),
                        startY = size.height - barHeight,
                        endY = size.height,
                    ),
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f),
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(x + barWidth / 2f, 0f),
                    end = Offset(x + barWidth / 2f, size.height),
                    strokeWidth = 0.6f,
                )
            }
            drawLine(
                color = Color(0xFF2B4156),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1f,
            )
        }
        Spacer(Modifier.height(7.dp))
        Row {
            bars.forEach { entry ->
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        entry.destinationName.take(4),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementRow(
    title: String,
    description: String,
    unlocked: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Panel.copy(alpha = if (unlocked) 0.7f else 0.35f))
            .border(1.dp, if (unlocked) StellarGold.copy(alpha = 0.22f) else Divider, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(if (unlocked) StellarGold.copy(alpha = 0.12f) else Color(0xFF192433)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (unlocked) StellarGold else TextMuted,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) TextPrimary else TextMuted)
            Text(description, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        if (unlocked) {
            NeonBadge("已解锁", color = StellarGold, icon = Icons.Rounded.Star)
        }
    }
}
