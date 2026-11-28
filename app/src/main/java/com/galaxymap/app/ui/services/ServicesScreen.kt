package com.galaxymap.app.ui.services

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.data.model.ServiceKind
import com.galaxymap.app.data.model.ServiceStation
import com.galaxymap.app.data.model.WeatherReport
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.SectionHeader
import com.galaxymap.app.ui.components.StarfieldBackground
import com.galaxymap.app.ui.components.formatLightYears
import com.galaxymap.app.ui.components.formatRating
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.components.riskColor
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.CyanSoft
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

@Composable
fun ServicesScreen(
    viewModel: ServicesViewModel,
    onOpenDestination: (String) -> Unit,
    onOpenRadio: () -> Unit,
    onOpenWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentWeather = state.weather.firstOrNull()

    StarfieldBackground(modifier = modifier.fillMaxSize(), showNebula = true) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
        ) {
            item {
                ServicesHeader()
                Spacer(Modifier.height(16.dp))
                if (currentWeather != null) {
                    WeatherBrief(
                        weather = currentWeather,
                        onOpenWeather = onOpenWeather,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                if (state.radio.isNotEmpty()) {
                    BroadcastCard(
                        headline = state.radio.first().title,
                        host = state.radio.first().host,
                        tag = state.radio.first().tag,
                        accent = parseColor(state.radio.first().accent),
                        onOpen = onOpenRadio,
                    )
                    Spacer(Modifier.height(18.dp))
                }
                SectionHeader(
                    title = "星际服务区",
                    trailing = "${state.services.size} / ${state.totalCount} 个",
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "平均等待 ${state.averageWaitMinutes} 分钟 · 费用指数为银河标准水平的倍数",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Spacer(Modifier.height(11.dp))
                ServiceKindSelector(
                    selected = state.selectedKind,
                    onSelected = viewModel::selectKind,
                )
                Spacer(Modifier.height(14.dp))
            }

            if (state.services.isEmpty()) {
                item {
                    EmptyState(
                        title = "该分类暂无营业中的服务区",
                        description = "试试切换其他服务类型，或前往附近空间站查看实时等待情况。",
                        icon = Icons.Rounded.RocketLaunch,
                    )
                }
            } else {
                items(state.services, key = { it.id }) { service ->
                    ServiceCard(
                        service = service,
                        onOpenDestination = { onOpenDestination(service.destinationId) },
                    )
                    Spacer(Modifier.height(9.dp))
                }
            }
        }
    }
}

@Composable
private fun ServicesHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "星际服务",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "补给、维修、餐饮与贸易，一站搞定",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        NeonBadge("服务网络在线", color = SpaceGreen, icon = Icons.Rounded.Thunderstorm)
    }
}

@Composable
private fun WeatherBrief(
    weather: WeatherReport,
    onOpenWeather: () -> Unit,
) {
    val weatherColor = parseColor(weather.accent)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        weatherColor.copy(alpha = 0.14f),
                        Panel.copy(alpha = 0.82f),
                    ),
                ),
            )
            .border(1.dp, weatherColor.copy(alpha = 0.26f), RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenWeather)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(weatherColor.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Thunderstorm, contentDescription = null, tint = weatherColor, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    weather.region,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                Spacer(Modifier.width(7.dp))
                NeonBadge(weather.condition, color = weatherColor)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherMini(Icons.Rounded.Thermostat, "${weather.temperatureK} K")
                Spacer(Modifier.width(10.dp))
                WeatherMini(Icons.Rounded.WindPower, weather.solarWind)
                Spacer(Modifier.width(10.dp))
                WeatherMini(Icons.Rounded.Visibility, weather.visibility)
            }
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "查看星际天气", tint = weatherColor, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun WeatherMini(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(3.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun BroadcastCard(
    headline: String,
    host: String,
    tag: String,
    accent: Color,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xDD071321))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Podcasts, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Radio, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(5.dp))
                Text("星际交通广播 · $tag", style = MaterialTheme.typography.labelSmall, color = accent)
                Spacer(Modifier.width(8.dp))
                TinyLiveDot(accent)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                headline,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(host, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Text("收听", style = MaterialTheme.typography.labelMedium, color = accent)
    }
}

@Composable
private fun TinyLiveDot(color: Color) {
    Box(
        Modifier
            .size(5.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun ServiceKindSelector(
    selected: ServiceKind?,
    onSelected: (ServiceKind?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        item {
            KindPill(
                label = "全部",
                active = selected == null,
                color = Cyan,
                onClick = { onSelected(null) },
            )
        }
        items(ServiceKind.entries.toList()) { kind ->
            KindPill(
                label = kind.displayName,
                icon = kindIcon(kind),
                active = selected == kind,
                color = kindColor(kind),
                onClick = { onSelected(kind) },
            )
        }
    }
}

@Composable
private fun KindPill(
    label: String,
    icon: ImageVector? = null,
    active: Boolean,
    color: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) color.copy(alpha = 0.16f) else Panel.copy(alpha = 0.58f))
            .border(1.dp, if (active) color.copy(alpha = 0.55f) else Divider, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (active) color else TextMuted, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) color else TextSecondary)
    }
}

@Composable
private fun ServiceCard(
    service: ServiceStation,
    onOpenDestination: () -> Unit,
) {
    val accent = parseColor(service.accent)
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.22f),
        contentPadding = PaddingValues(13.dp),
        onClick = onOpenDestination,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.1f))
                        .border(1.dp, accent.copy(alpha = 0.24f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(kindIcon(service.kind), contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        service.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${service.kind.displayName} · ${service.region}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                NeonBadge(service.status, color = statusColor(service.status))
            }
            Spacer(Modifier.height(9.dp))
            Text(
                service.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                ServiceMetric(Icons.Rounded.LocalGasStation, "费用 ×${"%.2f".format(service.priceIndex)}", Modifier.weight(1f))
                ServiceMetric(Icons.Rounded.AccessTime, "等待 ${service.waitMinutes} 分", Modifier.weight(1f))
                ServiceMetric(Icons.Rounded.RocketLaunch, formatLightYears(service.distanceLy), Modifier.weight(1f))
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "★ ${formatRating(service.rating)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StellarGold,
                )
                Spacer(Modifier.width(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 7.dp),
                ) {
                    items(service.services.take(3)) { item ->
                        Text(
                            "· $item",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ServiceMetric(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF081321))
            .padding(horizontal = 7.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 9.sp,
        )
    }
}

internal fun kindIcon(kind: ServiceKind): ImageVector = when (kind) {
    ServiceKind.STATION -> Icons.Rounded.RocketLaunch
    ServiceKind.FUEL -> Icons.Rounded.LocalGasStation
    ServiceKind.REPAIR -> Icons.Rounded.Build
    ServiceKind.DINING -> Icons.Rounded.Restaurant
    ServiceKind.TRADE -> Icons.Rounded.Storefront
}

internal fun kindColor(kind: ServiceKind): Color = when (kind) {
    ServiceKind.STATION -> Cyan
    ServiceKind.FUEL -> SpaceGreen
    ServiceKind.REPAIR -> WarningOrange
    ServiceKind.DINING -> NebulaPink
    ServiceKind.TRADE -> StellarGold
}

private fun statusColor(status: String): Color = when (status) {
    "运营中" -> SpaceGreen
    "排队中" -> WarningOrange
    "需预约", "限流" -> NebulaPink
    "科研专用" -> Cyan
    else -> TextMuted
}
