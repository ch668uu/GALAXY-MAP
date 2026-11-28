package com.galaxymap.app.ui.profile

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Thunderstorm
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.BuildConfig
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.StarfieldBackground
import com.galaxymap.app.ui.components.formatRouteDistance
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
import com.galaxymap.app.ui.theme.WarningOrange

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenRecentSearches: () -> Unit,
    onOpenShip: () -> Unit,
    onOpenRadio: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.userData.settings
    val context = LocalContext.current

    StarfieldBackground(modifier = modifier.fillMaxSize(), showNebula = true) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 30.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar("GM")
                    Spacer(Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "星际公民",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "ID · GM-8827-NX / 银河系 · 太阳系",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                    NeonBadge("在线", color = SpaceGreen, icon = Icons.Rounded.Person)
                }
                Spacer(Modifier.height(18.dp))
                ShipHeroCard(
                    ship = state.ship,
                    onClick = onOpenShip,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat("导航", "${state.userData.navigationCount}", "次", Cyan, Modifier.weight(1f))
                    MiniStat(
                        "总航程",
                        formatRouteDistance(state.userData.totalDistanceLy).removeSuffix(" 光年"),
                        "光年",
                        StellarGold,
                        Modifier.weight(1.2f),
                    )
                    MiniStat("收藏", "${state.favorites.size}", "个", NebulaPink, Modifier.weight(1f))
                }

                ProfileGroupTitle("星际足迹")
                ProfileMenuRow(
                    icon = Icons.Rounded.Favorite,
                    title = "收藏地点",
                    subtitle = if (state.favorites.isEmpty()) "还没有收藏的坐标" else "${state.favorites.size} 个已收藏坐标",
                    accent = NebulaPink,
                    onClick = onOpenFavorites,
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.History,
                    title = "导航历史",
                    subtitle = if (state.history.isEmpty()) "完成一次导航后会显示在这里" else "${state.history.size} 条已完成航线",
                    accent = Cyan,
                    onClick = onOpenHistory,
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Search,
                    title = "最近搜索",
                    subtitle = "${state.recentSearches.size} 条搜索记录",
                    accent = StellarGold,
                    onClick = onOpenRecentSearches,
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Share,
                    title = "路线分享",
                    subtitle = "把上次航行或飞船状态分享给朋友",
                    accent = NebulaViolet,
                    onClick = { shareJourney(context, state) },
                )

                ProfileGroupTitle("星际生活")
                ProfileMenuRow(
                    icon = Icons.Rounded.Podcasts,
                    title = "星际交通广播",
                    subtitle = state.radio.firstOrNull()?.title ?: "正在等待银河交通台信号",
                    accent = WarningOrange,
                    onClick = onOpenRadio,
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.BarChart,
                    title = "航行统计",
                    subtitle = "里程、事件与星际成就",
                    accent = StellarGold,
                    onClick = onOpenStats,
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Thunderstorm,
                    title = "星际天气",
                    subtitle = "等离子风暴、恒星风与能见度",
                    accent = Cyan,
                    onClick = onOpenWeather,
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Storefront,
                    title = "星际服务区",
                    subtitle = "补给、维修、餐饮和贸易",
                    accent = SpaceGreen,
                    onClick = onOpenServices,
                )

                ProfileGroupTitle("偏好与安全")
                ProfileMenuRow(
                    icon = Icons.Rounded.Layers,
                    title = "危险区域图层",
                    subtitle = "在地图上显示禁区与未知区域",
                    accent = Color(0xFFFF7A8E),
                    switchValue = settings.showDangerLayer,
                    onClick = { viewModel.setDangerLayer(!settings.showDangerLayer) },
                )
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "语音播报",
                    subtitle = "导航指令、事件预警与抵达提醒",
                    accent = Cyan,
                    switchValue = settings.voiceEnabled,
                    onClick = { viewModel.setVoiceEnabled(!settings.voiceEnabled) },
                )
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.AltRoute,
                    title = "智能绕行",
                    subtitle = "遇到高危事件时自动重新规划航线",
                    accent = SpaceGreen,
                    switchValue = settings.autoReroute,
                    onClick = { viewModel.setAutoReroute(!settings.autoReroute) },
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Settings,
                    title = "导航设置",
                    subtitle = "语音语速、事件频率与时间压缩",
                    accent = TextSecondary,
                    onClick = onOpenSettings,
                )

                Spacer(Modifier.height(20.dp))
                Text(
                    text = "GALAXY MAP v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "模拟星际导航 · 全部星图数据均存储于本地",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ShipHeroCard(
    ship: ShipStatus,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF0B2036),
                        Color(0xFF0C1830),
                        Color(0xFF111026),
                    ),
                ),
            )
            .border(1.dp, Cyan.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(15.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Cyan.copy(alpha = 0.1f))
                        .border(1.dp, Cyan.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.RocketLaunch,
                        contentDescription = null,
                        tint = Cyan,
                        modifier = Modifier.size(27.dp),
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            ship.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.width(6.dp))
                        NeonBadge("待命", color = SpaceGreen)
                    }
                    Text(
                        "${ship.className} · ${ship.registration}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("我的飞船", style = MaterialTheme.typography.labelSmall, color = CyanSoft)
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "查看我的飞船",
                        tint = TextMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                ShipStatusBar("能源", ship.energyPercent, Cyan, Modifier.weight(1f))
                ShipStatusBar("护盾", ship.shieldPercent, SpaceGreen, Modifier.weight(1f))
                ShipStatusBar("曲速核心", ship.warpCorePercent, NebulaViolet, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "巡航速度 ${"%.1f".format(ship.cruiseSpeedLyPerMin)} ly/min",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "累计 ${formatRouteDistance(ship.totalDistanceLy)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StellarGold,
                )
            }
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Panel.copy(alpha = 0.64f))
            .border(1.dp, Divider, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontSize = 21.sp,
            )
            Spacer(Modifier.width(2.dp))
            Text(unit, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

private fun shareJourney(context: Context, state: ProfileUiState) {
    val latest = state.history.firstOrNull()
    val text = if (latest != null) {
        buildString {
            append("【GALAXY MAP · 星际航行记录】\n")
            append("${latest.originName} → ${latest.destinationName}\n")
            append("航线：${latest.routeTitle} · ${latest.mode.displayName}\n")
            append("航程：${formatRouteDistance(latest.distanceLy)}\n")
            append("动态事件：${latest.eventCount} 个\n")
            append("我正在使用 GALAXY MAP 探索银河，你呢？")
        }
    } else {
        "我正在使用 GALAXY MAP 探索银河：${state.ship.name} 待命中，累计航程 ${formatRouteDistance(state.ship.totalDistanceLy)}。"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "分享星际航行"))
}
