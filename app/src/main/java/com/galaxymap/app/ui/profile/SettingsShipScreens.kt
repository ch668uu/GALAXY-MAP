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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.data.model.EventFrequency
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.PrimaryGlowButton
import com.galaxymap.app.ui.components.SectionHeader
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
import com.galaxymap.app.ui.theme.WarningRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI

@Composable
fun SettingsScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.userData.settings
    var voiceRate by remember(settings.voiceRate) { mutableFloatStateOf(settings.voiceRate) }

    ProfileScaffold(
        title = "导航设置",
        subtitle = "所有偏好均保存在本地设备",
        onBack = onBack,
    ) {
        item {
            SectionHeader(title = "语音导航")
            Spacer(Modifier.height(9.dp))
            ProfileMenuRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = "语音播报",
                subtitle = "导航指令、事件与抵达提醒",
                accent = Cyan,
                switchValue = settings.voiceEnabled,
                onClick = { viewModel.setVoiceEnabled(!settings.voiceEnabled) },
            )
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(13.dp),
                borderColor = Divider,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("播报语速", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${"%.2f".format(voiceRate)}×",
                            style = MaterialTheme.typography.labelMedium,
                            color = Cyan,
                        )
                    }
                    Slider(
                        value = voiceRate,
                        onValueChange = { voiceRate = it },
                        onValueChangeFinished = { viewModel.setVoiceRate(voiceRate) },
                        valueRange = 0.6f..1.3f,
                        colors = SliderDefaults.colors(
                            thumbColor = Cyan,
                            activeTrackColor = Cyan,
                            inactiveTrackColor = Color(0xFF1A3046),
                        ),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "慢速",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = viewModel::testVoice) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Cyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("试听语音", color = Cyan, style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("快速", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }

            SectionHeader(title = "航行安全")
            Spacer(Modifier.height(9.dp))
            ProfileMenuRow(
                icon = Icons.Rounded.Security,
                title = "智能绕行",
                subtitle = "遇到极高危事件时自动更改航线",
                accent = SpaceGreen,
                switchValue = settings.autoReroute,
                onClick = { viewModel.setAutoReroute(!settings.autoReroute) },
            )
            ProfileMenuRow(
                icon = Icons.Rounded.Bolt,
                title = "导航时间压缩",
                subtitle = "时间压缩倍率越高，模拟航行越快",
                accent = NebulaViolet,
                trailingText = "×${if (settings.speedMultiplier % 1f == 0f) settings.speedMultiplier.toInt() else settings.speedMultiplier}",
                onClick = {
                    val next = when {
                        settings.speedMultiplier < 1.4f -> 1.5f
                        settings.speedMultiplier < 1.9f -> 2f
                        settings.speedMultiplier < 2.9f -> 3f
                        else -> 1f
                    }
                    viewModel.setSpeedMultiplier(next)
                },
            )
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf(1f, 1.5f, 2f, 3f).forEach { multiplier ->
                    SelectChip(
                        text = "×${if (multiplier % 1f == 0f) multiplier.toInt() else multiplier}",
                        selected = settings.speedMultiplier == multiplier,
                        accent = NebulaViolet,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setSpeedMultiplier(multiplier) },
                    )
                }
            }

            SectionHeader(title = "地图与图层")
            Spacer(Modifier.height(9.dp))
            ProfileMenuRow(
                icon = Icons.Rounded.SettingsSuggest,
                title = "危险区域图层",
                subtitle = "显示禁区、未知区域和引力井",
                accent = WarningRed,
                switchValue = settings.showDangerLayer,
                onClick = { viewModel.setDangerLayer(!settings.showDangerLayer) },
            )
            ProfileMenuRow(
                icon = Icons.Rounded.Wifi,
                title = "地图地名标注",
                subtitle = "缩放时显示目的地与星域名称",
                accent = Cyan,
                switchValue = settings.showLabels,
                onClick = { viewModel.setLabels(!settings.showLabels) },
            )

            SectionHeader(title = "宇宙事件频率")
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                EventFrequency.entries.forEach { frequency ->
                    SelectChip(
                        text = when (frequency) {
                            EventFrequency.LOW -> "较少"
                            EventFrequency.NORMAL -> "标准"
                            EventFrequency.HIGH -> "高频"
                        },
                        selected = settings.eventFrequency == frequency,
                        accent = WarningOrange,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setEventFrequency(frequency) },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "事件频率提高后，航行中遇到自然异常、交通事件和搞怪事件的机会都会增加。",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 3.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SelectChip(
    text: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Panel.copy(alpha = 0.6f))
            .border(1.dp, if (selected) accent.copy(alpha = 0.5f) else Divider, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else TextSecondary,
        )
    }
}

@Composable
fun ShipScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ship = state.ship
    var checking by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    ProfileScaffold(
        title = "我的飞船",
        subtitle = "舰船状态与系统诊断",
        onBack = onBack,
        actions = {
            NeonBadge("待命", color = SpaceGreen, icon = Icons.Rounded.RocketLaunch)
        },
    ) {
        item {
            ShipSchematic(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, Cyan.copy(alpha = 0.2f), RoundedCornerShape(22.dp)),
            )
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        ship.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "${ship.className} · ${ship.registration}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                NeonBadge("自检就绪", color = SpaceGreen)
            }
            Spacer(Modifier.height(12.dp))
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                borderColor = Cyan.copy(alpha = 0.2f),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    ShipStatusBar("能源储备", ship.energyPercent, Cyan)
                    ShipStatusBar("偏振护盾", ship.shieldPercent, SpaceGreen)
                    ShipStatusBar("船体完整度", ship.hullPercent, StellarGold)
                    ShipStatusBar("曲速核心", ship.warpCorePercent, NebulaViolet)
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionHeader(title = "舰船参数")
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShipSpec("注册编号", ship.registration, Modifier.weight(1f))
                ShipSpec("巡航速度", "${"%.1f".format(ship.cruiseSpeedLyPerMin)} ly/min", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShipSpec("动力来源", "反物质曲速核心", Modifier.weight(1f))
                ShipSpec("舰载导航", "GALAXY MAP v1.0", Modifier.weight(1f))
            }
            Spacer(Modifier.height(18.dp))
            SectionHeader(title = "舰载系统")
            Spacer(Modifier.height(9.dp))
            ShipSystemRow(Icons.Rounded.Memory, "量子导航阵列", "校准正常 · 0.003% 误差")
            ShipSystemRow(Icons.Rounded.Security, "偏振护盾发生器", "待机 · 可承受 4 级粒子流")
            ShipSystemRow(Icons.Rounded.Bolt, "反物质曲速核心", "输出稳定 · 冷却循环正常")
            ShipSystemRow(Icons.Rounded.Wifi, "深空通信中继", "已连接银河交通网")
            Spacer(Modifier.height(16.dp))
            PrimaryGlowButton(
                text = if (checking) "正在执行系统自检…" else "执行飞船系统自检",
                onClick = {
                    if (!checking) {
                        checking = true
                        checkResult = null
                        scope.launch {
                            delay(1600)
                            checking = false
                            checkResult = "自检完成：4 个系统全部正常。建议在长途航行前补充 12% 能源。"
                        }
                    }
                },
                enabled = !checking,
                icon = Icons.Rounded.CheckCircle,
            )
            if (checking) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(color = Cyan, strokeWidth = 1.5.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("正在扫描舰船系统…", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
            if (checkResult != null) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(SpaceGreen.copy(alpha = 0.08f))
                        .border(1.dp, SpaceGreen.copy(alpha = 0.22f), RoundedCornerShape(13.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SpaceGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(checkResult.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ShipSpec(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Panel.copy(alpha = 0.66f))
            .border(1.dp, Divider, RoundedCornerShape(13.dp))
            .padding(horizontal = 11.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ShipSystemRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    status: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 7.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Panel.copy(alpha = 0.58f))
            .border(1.dp, Divider, RoundedCornerShape(13.dp))
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text(status, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(SpaceGreen),
        )
    }
}

@Composable
private fun ShipSchematic(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "ship-schematic")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ship-phase",
    )
    Canvas(modifier = modifier.background(DeepSpace)) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0B2138), Color(0xFF030914), Color(0xFF010205)),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.maxDimension * 0.7f,
            ),
        )
        val center = Offset(size.width * 0.5f, size.height * 0.48f)
        val scale = size.minDimension * 0.35f
        repeat(3) { ring ->
            drawCircle(
                color = Cyan.copy(alpha = 0.07f - ring * 0.015f),
                radius = scale * (1.3f + ring * 0.25f),
                center = center + Offset(0f, scale * 0.42f),
                style = Stroke(0.8f),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Cyan.copy(alpha = 0.17f), Color.Transparent),
                center = center,
                radius = scale * 1.3f,
            ),
            radius = scale * 1.3f,
            center = center,
        )
        val hull = Path().apply {
            moveTo(center.x, center.y - scale * 0.82f)
            lineTo(center.x + scale * 0.18f, center.y - scale * 0.3f)
            lineTo(center.x + scale * 0.5f, center.y + scale * 0.08f)
            lineTo(center.x + scale * 0.24f, center.y + scale * 0.18f)
            lineTo(center.x + scale * 0.12f, center.y + scale * 0.54f)
            lineTo(center.x, center.y + scale * 0.44f)
            lineTo(center.x - scale * 0.12f, center.y + scale * 0.54f)
            lineTo(center.x - scale * 0.24f, center.y + scale * 0.18f)
            lineTo(center.x - scale * 0.5f, center.y + scale * 0.08f)
            lineTo(center.x - scale * 0.18f, center.y - scale * 0.3f)
            close()
        }
        drawPath(
            hull,
            brush = Brush.linearGradient(
                listOf(Color(0xFF9FE8FF), Color(0xFF315D88), Color(0xFF0B1B2F)),
                start = Offset(center.x, center.y - scale),
                end = Offset(center.x, center.y + scale),
            ),
        )
        drawPath(hull, color = Cyan.copy(alpha = 0.7f), style = Stroke(1.2f))
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = center + Offset(0f, -scale * 0.62f),
            end = center + Offset(0f, scale * 0.32f),
            strokeWidth = 1.2f,
        )
        repeat(6) { index ->
            val y = center.y - scale * 0.35f + index * scale * 0.13f
            drawLine(
                color = Cyan.copy(alpha = 0.32f),
                start = Offset(center.x - scale * 0.16f, y),
                end = Offset(center.x + scale * 0.16f, y),
                strokeWidth = 0.7f,
            )
        }
        listOf(-1f, 1f).forEach { side ->
            val nacelle = Offset(center.x + side * scale * 0.37f, center.y + scale * 0.16f)
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Cyan.copy(alpha = 0.45f), Color(0xFF102B45)),
                    start = nacelle + Offset(-scale * 0.06f, 0f),
                    end = nacelle + Offset(scale * 0.06f, 0f),
                ),
                topLeft = nacelle + Offset(-scale * 0.065f, -scale * 0.3f),
                size = androidx.compose.ui.geometry.Size(scale * 0.13f, scale * 0.55f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(scale * 0.04f),
            )
            drawCircle(
                color = if (phase > 0.5f) StellarGold else WarningOrange,
                radius = scale * 0.035f,
                center = nacelle + Offset(0f, scale * 0.28f),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.8f), Cyan.copy(alpha = 0.2f), Color.Transparent),
                center = center + Offset(0f, -scale * 0.22f),
                radius = scale * 0.15f,
            ),
            radius = scale * 0.15f,
            center = center + Offset(0f, -scale * 0.22f),
        )
        repeat(24) { index ->
            val angle = index * 2f * PI.toFloat() / 24f
            val radius = scale * (1.15f + (index % 3) * 0.12f)
            drawCircle(
                color = Cyan.copy(alpha = 0.18f),
                radius = 0.8f,
                center = center + Offset(kotlin.math.cos(angle) * radius, kotlin.math.sin(angle) * radius * 0.55f),
            )
        }
        drawLine(
            color = Cyan.copy(alpha = 0.15f),
            start = Offset(0f, size.height - 22f),
            end = Offset(size.width, size.height - 22f),
            strokeWidth = 0.6f,
            cap = StrokeCap.Round,
        )
    }
}
