package com.galaxymap.app.ui.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Star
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
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.MapRegion
import com.galaxymap.app.data.model.StarLane
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.ui.components.DestinationArtwork
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.PrimaryGlowButton
import com.galaxymap.app.ui.components.RiskBadge
import com.galaxymap.app.ui.components.TinyStatusDot
import com.galaxymap.app.ui.components.formatLightYears
import com.galaxymap.app.ui.components.formatRating
import com.galaxymap.app.ui.components.riskColor
import com.galaxymap.app.ui.components.starGrade
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.CyanSoft
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary

@Composable
fun MapScreen(
    viewModel: MapViewModel,
    destinations: List<Destination>,
    regions: List<MapRegion>,
    lanes: List<StarLane>,
    onOpenSearch: () -> Unit,
    onOpenDestination: (String) -> Unit,
    onPlanRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val camera by viewModel.camera.collectAsStateWithLifecycle()
    val selected by viewModel.selectedDestination.collectAsStateWithLifecycle()
    val userData by viewModel.userData.collectAsStateWithLifecycle()
    val settings = userData.settings
    val earth = destinations.firstOrNull { it.id == "earth" }
    val hotDestinations = viewModel.hotDestinations().filter { it.id != selected?.id }.take(6)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpace),
    ) {
        GalaxyMapCanvas(
            destinations = destinations,
            regions = regions,
            lanes = lanes,
            currentLocation = earth,
            camera = camera,
            selectedDestinationId = selected?.id,
            showDangerLayer = settings.showDangerLayer,
            showLabels = settings.showLabels,
            onCameraChange = viewModel::updateCamera,
            onDestinationTap = viewModel::selectDestination,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Cyan.copy(alpha = 0.22f), Color(0xFF7B61FF).copy(alpha = 0.14f)),
                            ),
                        )
                        .border(1.dp, Cyan.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Sensors,
                        contentDescription = null,
                        tint = Cyan,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GALAXY MAP",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.4.sp,
                    )
                    Text(
                        text = "银河导航 · 星际交通系统",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(DeepSpace.copy(alpha = 0.66f))
                        .border(1.dp, SpaceGreen.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    TinyStatusDot(SpaceGreen, "星图在线")
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xEE071321))
                    .border(1.dp, Cyan.copy(alpha = 0.32f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = "搜索", tint = Cyan, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "搜索星系、行星或空间站",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Cyan.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("全宇宙", style = MaterialTheme.typography.labelSmall, color = Cyan)
                }
            }

            Spacer(Modifier.height(9.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(DeepSpace.copy(alpha = 0.7f))
                        .border(1.dp, Color(0xFF1B334A), RoundedCornerShape(50))
                        .clickable { viewModel.resetToHome() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = Cyan, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "当前位置 · 地球轨道",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanSoft,
                    )
                }
                NeonBadge(
                    text = mapLevelName(camera.zoom),
                    color = NebulaPink,
                )
                NeonBadge(
                    text = "已发现 ${viewModel.discoveredCount()}/${viewModel.totalDestinationCount()}",
                    color = StellarGold,
                )
            }
        }

        MapControlColumn(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            dangerLayer = settings.showDangerLayer,
            labels = settings.showLabels,
            onZoomIn = { viewModel.zoomBy(1.35f) },
            onZoomOut = { viewModel.zoomBy(0.74f) },
            onLocate = viewModel::resetToHome,
            onToggleDanger = viewModel::toggleDangerLayer,
            onToggleLabels = viewModel::toggleLabels,
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            AnimatedVisibility(
                visible = selected != null,
                enter = slideInVertically(animationSpec = tween(280)) { it / 2 } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(220)) { it / 3 } + fadeOut(tween(150)),
            ) {
                val destination = selected
                if (destination != null) {
                    SelectedDestinationCard(
                        destination = destination,
                        isFavorite = destination.id in userData.favorites,
                        onClose = { viewModel.selectDestination(null) },
                        onFavorite = { viewModel.toggleFavorite(destination.id) },
                        onDetail = { onOpenDestination(destination.id) },
                        onRoute = { onPlanRoute(destination.id) },
                    )
                }
            }
            AnimatedVisibility(
                visible = selected == null,
                enter = fadeIn(tween(240)) + slideInVertically(animationSpec = tween(280)) { it / 3 },
                exit = fadeOut(tween(140)),
            ) {
                NearbyPanel(
                    destinations = hotDestinations,
                    onOpen = onOpenDestination,
                    onSelect = { destination ->
                        viewModel.focusOn(destination)
                    },
                )
            }
        }
    }
}

@Composable
private fun MapControlColumn(
    modifier: Modifier = Modifier,
    dangerLayer: Boolean,
    labels: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onLocate: () -> Unit,
    onToggleDanger: () -> Unit,
    onToggleLabels: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xE6071321))
            .border(1.dp, Color(0xFF1E3851), RoundedCornerShape(16.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MapControlButton(Icons.Rounded.Add, "放大", onZoomIn)
        ControlDivider()
        MapControlButton(Icons.Rounded.Remove, "缩小", onZoomOut)
        ControlDivider()
        MapControlButton(Icons.Rounded.MyLocation, "定位到当前位置", onLocate)
        ControlDivider()
        MapControlButton(
            icon = Icons.Rounded.Layers,
            label = "危险区域图层",
            active = dangerLayer,
            onClick = onToggleDanger,
            activeColor = Color(0xFFFF7A8E),
        )
        ControlDivider()
        MapControlButton(
            icon = Icons.AutoMirrored.Rounded.Label,
            label = "地名标注",
            active = labels,
            onClick = onToggleLabels,
            activeColor = StellarGold,
        )
    }
}

@Composable
private fun ControlDivider() {
    Box(
        Modifier
            .width(25.dp)
            .height(1.dp)
            .background(Color(0xFF1A2F44)),
    )
}

@Composable
private fun MapControlButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
    activeColor: Color = Cyan,
) {
    Box(
        modifier = Modifier
            .size(43.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) activeColor else TextSecondary,
            modifier = Modifier.size(19.dp),
        )
        if (active) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(activeColor),
            )
        }
    }
}

@Composable
private fun SelectedDestinationCard(
    destination: Destination,
    isFavorite: Boolean,
    onClose: () -> Unit,
    onFavorite: () -> Unit,
    onDetail: () -> Unit,
    onRoute: () -> Unit,
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = Cyan.copy(alpha = 0.34f),
        contentPadding = PaddingValues(12.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                DestinationArtwork(
                    destination = destination,
                    modifier = Modifier
                        .size(width = 82.dp, height = 92.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = destination.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "收藏",
                            tint = if (isFavorite) NebulaPink else TextMuted,
                            modifier = Modifier
                                .size(21.dp)
                                .clickable(onClick = onFavorite),
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "关闭",
                            tint = TextMuted,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable(onClick = onClose),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = destination.region,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(7.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NeonBadge(destination.type.displayName, color = parseAccent(destination))
                        RiskBadge(destination.dangerLevel)
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatLightYears(destination.distanceFromEarthLy),
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanSoft,
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StellarGold, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${formatRating(destination.rating)} · ${starGrade(destination.rating)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StellarGold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(
                    modifier = Modifier
                        .weight(0.82f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .border(1.dp, Color(0xFF29445D), RoundedCornerShape(13.dp))
                        .clickable(onClick = onDetail),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("查看详情", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
                Box(modifier = Modifier.weight(1.18f)) {
                    PrimaryGlowButton(
                        text = "到这里去",
                        onClick = onRoute,
                        icon = Icons.Rounded.RocketLaunch,
                        modifier = Modifier.height(44.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NearbyPanel(
    destinations: List<Destination>,
    onOpen: (String) -> Unit,
    onSelect: (Destination) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Cyan),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                "附近热门坐标",
                style = MaterialTheme.typography.labelMedium,
                color = CyanSoft,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "点击卡片查看详情",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 2.dp),
        ) {
            items(destinations, key = { it.id }) { destination ->
                Row(
                    modifier = Modifier
                        .width(235.dp)
                        .height(92.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xE6071321))
                        .border(1.dp, Color(0xFF1D354D), RoundedCornerShape(16.dp))
                        .clickable { onOpen(destination.id) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DestinationArtwork(
                        destination = destination,
                        modifier = Modifier
                            .size(width = 82.dp, height = 92.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .weight(1f),
                    ) {
                        Text(
                            destination.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            destination.type.displayName + " · " + destination.region,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                formatLightYears(destination.distanceFromEarthLy),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanSoft,
                            )
                            Spacer(Modifier.weight(1f))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { onSelect(destination) },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

private fun parseAccent(destination: Destination): Color {
    return com.galaxymap.app.ui.components.parseColor(destination.accentStart)
}

private fun mapLevelName(zoom: Float): String = when {
    zoom < 0.24f -> "宇宙总览"
    zoom < 0.44f -> "星系尺度"
    zoom < 0.78f -> "星云区域"
    zoom < 1.22f -> "恒星系统"
    zoom < 1.75f -> "行星轨道"
    else -> "空间站周边"
}
