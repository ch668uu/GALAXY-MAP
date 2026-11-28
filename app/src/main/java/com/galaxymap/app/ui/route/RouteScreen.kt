package com.galaxymap.app.ui.route

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.data.model.shortName
import com.galaxymap.app.domain.route.RouteOption
import com.galaxymap.app.domain.route.WaypointKind
import com.galaxymap.app.ui.components.DestinationArtwork
import com.galaxymap.app.ui.components.DestinationPickerSheet
import com.galaxymap.app.ui.components.DangerMeter
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.InlineNotice
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.PrimaryGlowButton
import com.galaxymap.app.ui.components.RiskBadge
import com.galaxymap.app.ui.components.SectionHeader
import com.galaxymap.app.ui.components.StarfieldBackground
import com.galaxymap.app.ui.components.formatDurationMinutes
import com.galaxymap.app.ui.components.formatEnergy
import com.galaxymap.app.ui.components.formatLightYears
import com.galaxymap.app.ui.components.formatRouteDistance
import com.galaxymap.app.ui.components.modeColor
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.components.riskColor
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.CyanSoft
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Divider
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.NebulaViolet
import com.galaxymap.app.ui.theme.Panel
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary

private enum class PickerTarget {
    ORIGIN,
    DESTINATION,
}

@Composable
fun RouteScreen(
    viewModel: RouteViewModel,
    onStartNavigation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pickerTargetName by rememberSaveable { mutableStateOf<String?>(null) }
    val pickerTarget = pickerTargetName?.let { runCatching { PickerTarget.valueOf(it) }.getOrNull() }
    val allDestinations = remember { viewModel.availableDestinations() }
    val recommendedDestinations = remember(allDestinations) {
        allDestinations.filter { it.featured }.take(6)
    }

    if (pickerTarget != null) {
        DestinationPickerSheet(
            title = if (pickerTarget == PickerTarget.ORIGIN) "选择起点" else "选择目的地",
            destinations = allDestinations,
            excludeId = if (pickerTarget == PickerTarget.ORIGIN) {
                state.destination?.id
            } else {
                state.origin?.id
            },
            onDismiss = { pickerTargetName = null },
            onSelect = { destination ->
                if (pickerTarget == PickerTarget.ORIGIN) {
                    viewModel.setOrigin(destination.id)
                } else {
                    viewModel.setDestination(destination.id)
                }
                pickerTargetName = null
            },
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        StarfieldBackground(modifier = Modifier.fillMaxSize(), showNebula = true) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 126.dp),
            ) {
                item {
                    RouteHeader()
                    Spacer(Modifier.height(16.dp))
                    TripSelector(
                        origin = state.origin,
                        destination = state.destination,
                        onPickOrigin = { pickerTargetName = PickerTarget.ORIGIN.name },
                        onPickDestination = { pickerTargetName = PickerTarget.DESTINATION.name },
                        onSwap = viewModel::swap,
                        onClearDestination = viewModel::clearDestination,
                    )
                    Spacer(Modifier.height(14.dp))
                }

                if (state.errorMessage != null) {
                    item {
                        InlineNotice(
                            text = state.errorMessage.orEmpty(),
                            color = Color(0xFFFFB86B),
                            icon = Icons.Rounded.WarningAmber,
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }

                if (state.destination == null) {
                    item {
                        RouteEmptyState(
                            onChoose = { pickerTargetName = PickerTarget.DESTINATION.name },
                        )
                        Spacer(Modifier.height(20.dp))
                        SectionHeader(title = "从热门坐标出发", trailing = "点击选择目的地")
                        Spacer(Modifier.height(10.dp))
                    }
                    items(recommendedDestinations, key = { it.id }) { destination ->
                        HotDestinationRow(
                            destination = destination,
                            onClick = {
                                viewModel.setDestination(destination.id)
                            },
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                } else if (state.routes.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionHeader(
                                title = "可选航线",
                                trailing = "${state.routes.size} 条方案",
                                modifier = Modifier.weight(1f),
                            )
                            NeonBadge("时间压缩", color = NebulaViolet, icon = Icons.Rounded.AutoAwesome)
                        }
                        Spacer(Modifier.height(10.dp))
                        RoutePreviewCanvas(
                            routes = state.routes,
                            selectedRoute = state.selectedRoute,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, Divider, RoundedCornerShape(20.dp)),
                        )
                        Spacer(Modifier.height(9.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "已为 ${state.origin?.name} → ${state.destination?.name} 生成最优方案",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "对比 5 种航行方式",
                                style = MaterialTheme.typography.labelSmall,
                                color = Cyan,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }

                    items(state.routes, key = { it.id }) { route ->
                        RouteCard(
                            route = route,
                            selected = state.selectedRoute?.id == route.id,
                            onClick = { viewModel.selectRoute(route) },
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        InlineNotice(
                            text = "航行时间为模拟压缩时间。实际抵达时间会随航道事件、绕行与能源状态实时更新。",
                            color = Cyan,
                            icon = Icons.Rounded.AutoAwesome,
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        if (state.selectedRoute != null) {
            val route = state.selectedRoute!!
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, DeepSpace.copy(alpha = 0.97f)),
                        ),
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        route.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${formatRouteDistance(route.distanceLy)} · ${formatDurationMinutes(route.durationMinutes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.width(178.dp)) {
                    PrimaryGlowButton(
                        text = "开始导航",
                        icon = Icons.Rounded.Navigation,
                        onClick = {
                            if (viewModel.prepareNavigation()) {
                                onStartNavigation()
                            }
                        },
                        modifier = Modifier.height(48.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "星际路线",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "五种航行方式，找到属于你的那条航道",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        NeonBadge("AI 航线规划", color = Cyan, icon = Icons.AutoMirrored.Rounded.AltRoute)
    }
}

@Composable
private fun TripSelector(
    origin: Destination?,
    destination: Destination?,
    onPickOrigin: () -> Unit,
    onPickDestination: () -> Unit,
    onSwap: () -> Unit,
    onClearDestination: () -> Unit,
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
        borderColor = Color(0xFF1E3A55),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPickOrigin)
                        .padding(horizontal = 5.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .clip(CircleShape)
                            .background(SpaceGreen.copy(alpha = 0.12f))
                            .border(1.dp, SpaceGreen.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.NearMe,
                            contentDescription = null,
                            tint = SpaceGreen,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (origin?.id == "earth") "起点 · 当前定位" else "起点 · 自定义",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                        Text(
                            origin?.name ?: "选择起点",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text("更换", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                Row(Modifier.padding(start = 18.dp)) {
                    Box(
                        Modifier
                            .height(12.dp)
                            .width(1.dp)
                            .background(Divider),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPickDestination)
                        .padding(horizontal = 5.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .clip(CircleShape)
                            .background(StellarGold.copy(alpha = 0.12f))
                            .border(1.dp, StellarGold.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = StellarGold,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("目的地", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            destination?.name ?: "选择目的地",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (destination == null) Cyan else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (destination != null) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "清除目的地",
                            tint = TextMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable(onClick = onClearDestination),
                        )
                    } else {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "选择目的地",
                            tint = Cyan,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(7.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Panel.copy(alpha = 0.72f))
                        .border(1.dp, Divider, CircleShape)
                        .clickable(enabled = destination != null, onClick = onSwap),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.SwapVert,
                        contentDescription = "交换起终点",
                        tint = if (destination != null) Cyan else TextMuted.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text("交换", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun RouteEmptyState(onChoose: () -> Unit) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = Cyan.copy(alpha = 0.18f),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            EmptyState(
                title = "还差一个目的地",
                description = "选一个想去的坐标，系统会同时计算推荐、最快、最安全、最经济和观光五条路线。",
                icon = Icons.AutoMirrored.Rounded.AltRoute,
                actionLabel = "选择目的地",
                onAction = onChoose,
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun HotDestinationRow(
    destination: Destination,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = 0.65f))
            .border(1.dp, Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DestinationArtwork(
            destination = destination,
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                destination.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "${destination.type.displayName} · ${formatLightYears(destination.distanceFromEarthLy)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
        Icon(
            Icons.Rounded.Add,
            contentDescription = "选择",
            tint = Cyan,
            modifier = Modifier
                .size(19.dp)
                .clickable(onClick = onClick),
        )
    }
}

@Composable
private fun RouteCard(
    route: RouteOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = parseColor(route.colorHex)
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        borderColor = if (selected) accent.copy(alpha = 0.65f) else Divider,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            route.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.width(7.dp))
                        NeonBadge(route.badge, color = if (route.isRecommended) StellarGold else accent)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.FlightTakeoff,
                            contentDescription = null,
                            tint = modeColor(route.mode.name),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            route.mode.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = modeColor(route.mode.name),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            route.anomalies.size.toString() + " 项风险提示",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                }
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (selected) "已选择" else "选择该航线",
                    tint = if (selected) accent else TextMuted,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(13.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RouteMetric("航程", formatRouteDistance(route.distanceLy), Modifier.weight(1.08f))
                RouteMetric("预计", formatDurationMinutes(route.durationMinutes), Modifier.weight(1.05f))
                RouteMetric("能源", formatEnergy(route.energyUnits), Modifier.weight(1.08f))
                RouteMetric(
                    "风险",
                    com.galaxymap.app.ui.components.riskShortLabel(route.riskLevel),
                    Modifier.weight(0.72f),
                    riskColor(route.riskLevel),
                )
            }
            Spacer(Modifier.height(11.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                DangerMeter(route.riskLevel, showLabel = false)
                Spacer(Modifier.width(8.dp))
                Text(
                    "经停 ${route.waypoints.count { it.destinationId != null && it.kind != WaypointKind.DEPART && it.kind != WaypointKind.ARRIVE }} 个坐标",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Spacer(Modifier.weight(1f))
                RiskBadge(route.riskLevel)
            }
            AnimatedVisibility(visible = selected) {
                Column {
                    Spacer(Modifier.height(13.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(accent.copy(alpha = 0.4f), Divider, Color.Transparent)),
                            ),
                    )
                    Spacer(Modifier.height(11.dp))
                    Text(
                        route.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("沿途节点", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Spacer(Modifier.height(7.dp))
                    route.waypoints.forEach { waypoint ->
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .padding(top = 4.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (waypoint.kind) {
                                                WaypointKind.WARNING -> Color(0xFFFFB86B)
                                                WaypointKind.ARRIVE -> StellarGold
                                                WaypointKind.DEPART -> SpaceGreen
                                                else -> accent
                                            },
                                        ),
                                )
                                Box(
                                    Modifier
                                        .width(1.dp)
                                        .height(17.dp)
                                        .background(Divider),
                                )
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    waypoint.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    waypoint.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                            Text(
                                formatRouteDistance(waypoint.distanceFromStartLy),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (route.highlights.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            route.highlights.take(2).forEach { highlight ->
                                NeonBadge(highlight, color = accent)
                            }
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text("可能遭遇", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Spacer(Modifier.height(5.dp))
                    route.anomalies.forEach { anomaly ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(3.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.75f)),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                anomaly,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Color(0xFF081321))
            .border(1.dp, Color(0xFF17293B), RoundedCornerShape(11.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 11.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
    }
}
