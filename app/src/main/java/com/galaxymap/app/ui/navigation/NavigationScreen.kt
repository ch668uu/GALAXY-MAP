package com.galaxymap.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.galaxymap.app.data.model.EventCategory
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.domain.navigation.EventAction
import com.galaxymap.app.domain.navigation.NavStatus
import com.galaxymap.app.domain.navigation.NavigationUiState
import com.galaxymap.app.domain.route.WaypointKind
import com.galaxymap.app.ui.components.DangerMeter
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.PrimaryGlowButton
import com.galaxymap.app.ui.components.SectionHeader
import com.galaxymap.app.ui.components.TinyStatusDot
import com.galaxymap.app.ui.components.formatClock
import com.galaxymap.app.ui.components.formatCountdown
import com.galaxymap.app.ui.components.formatDurationMinutes
import com.galaxymap.app.ui.components.formatInstructionDistance
import com.galaxymap.app.ui.components.formatRating
import com.galaxymap.app.ui.components.riskColor
import com.galaxymap.app.ui.components.riskLabel
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.CyanSoft
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Divider
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.NebulaViolet
import com.galaxymap.app.ui.theme.Panel
import com.galaxymap.app.ui.theme.PanelHigh
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary
import com.galaxymap.app.ui.theme.WarningOrange
import com.galaxymap.app.ui.theme.WarningRed

@Composable
fun NavigationScreen(
    viewModel: NavigationViewModel,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val userData by viewModel.userData.collectAsStateWithLifecycle()
    var showEndDialog by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val navigation = state

    BackHandler {
        if (navigation?.status == NavStatus.ARRIVED) {
            viewModel.finishNavigation()
            onFinished()
        } else {
            showEndDialog = true
        }
    }

    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            containerColor = PanelHigh,
            title = {
                Text("结束导航？", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Text(
                    "当前航行数据不会写入历史记录。你确定要结束这次星际导航吗？",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEndDialog = false
                        viewModel.finishNavigation()
                        onFinished()
                    },
                ) {
                    Text("结束导航", color = WarningRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) {
                    Text("继续航行", color = Cyan)
                }
            },
        )
    }

    if (navigation == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DeepSpace),
        ) {
            EmptyState(
                title = "导航尚未开始",
                description = "请先在星际路线页面选择一条航线。",
                icon = Icons.Rounded.Navigation,
                actionLabel = "返回路线",
                onAction = onFinished,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    val activeEvent = navigation.activeEvent
    val accent = com.galaxymap.app.ui.components.parseColor(navigation.route.colorHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpace),
    ) {
        NavigationMap(state = navigation, modifier = Modifier.fillMaxSize())
        CosmicEventOverlay(
            activeEvent = activeEvent,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            NavigationStatusRow(
                state = navigation,
                voiceEnabled = userData.settings.voiceEnabled,
                menuOpen = menuOpen,
                onMenuOpenChange = { menuOpen = it },
                onEnd = { showEndDialog = true },
                onVoice = viewModel::toggleVoice,
                onTestEvent = {
                    menuOpen = false
                    viewModel.triggerTestEvent()
                },
                onEndFromMenu = {
                    menuOpen = false
                    showEndDialog = true
                },
            )
            Spacer(Modifier.height(8.dp))
            InstructionCard(navigation, accent)
            Spacer(Modifier.height(9.dp))
            NavigationStats(navigation)
            AnimatedVisibility(
                visible = activeEvent != null,
                enter = fadeIn(tween(230)) + scaleIn(initialScale = 0.96f, animationSpec = tween(250)),
                exit = fadeOut(tween(160)),
            ) {
                if (activeEvent != null) {
                    Spacer(Modifier.height(9.dp))
                    ActiveEventCard(
                        navigation = navigation,
                        onAction = viewModel::resolveEvent,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            RouteProgressPanel(navigation)
            Spacer(Modifier.height(9.dp))
            NavigationControls(
                state = navigation,
                voiceEnabled = userData.settings.voiceEnabled,
                onPause = viewModel::togglePause,
                onVoice = viewModel::toggleVoice,
                onSpeed = viewModel::cycleTimeMultiplier,
            )
        }

        AnimatedVisibility(
            visible = navigation.status == NavStatus.ARRIVED,
            enter = fadeIn(tween(450)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize(),
        ) {
            ArrivalOverlay(
                state = navigation,
                onFinish = {
                    viewModel.finishNavigation()
                    onFinished()
                },
            )
        }
    }
}

@Composable
private fun NavigationStatusRow(
    state: NavigationUiState,
    voiceEnabled: Boolean,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onEnd: () -> Unit,
    onVoice: () -> Unit,
    onTestEvent: () -> Unit,
    onEndFromMenu: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RoundControl(icon = Icons.Rounded.Close, description = "结束导航", onClick = onEnd)
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val (label, color) = when (state.status) {
                    NavStatus.RUNNING -> "实时导航" to SpaceGreen
                    NavStatus.PAUSED -> "导航已暂停" to WarningOrange
                    NavStatus.WAITING -> "等待航道" to StellarGold
                    NavStatus.ARRIVED -> "已抵达" to StellarGold
                }
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                )
                Spacer(Modifier.width(9.dp))
                NeonBadge(
                    text = "×${formatTimeScale(state.timeMultiplier)} 时间压缩",
                    color = NebulaViolet,
                    icon = Icons.Rounded.Bolt,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${state.route.origin.name}  →  ${state.route.destination.name}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        RoundControl(
            icon = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
            description = if (voiceEnabled) "关闭语音" else "开启语音",
            onClick = onVoice,
            active = voiceEnabled,
        )
        Spacer(Modifier.width(7.dp))
        Box {
            RoundControl(
                icon = Icons.Rounded.MoreHoriz,
                description = "更多导航选项",
                onClick = { onMenuOpenChange(true) },
            )
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { onMenuOpenChange(false) },
                containerColor = PanelHigh,
            ) {
                DropdownMenuItem(
                    text = { Text("模拟随机宇宙事件", color = TextPrimary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Flare, contentDescription = null, tint = StellarGold)
                    },
                    onClick = onTestEvent,
                )
                DropdownMenuItem(
                    text = { Text("结束导航", color = WarningRed) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = WarningRed)
                    },
                    onClick = onEndFromMenu,
                )
            }
        }
    }
}

@Composable
private fun RoundControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    active: Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (active) Cyan.copy(alpha = 0.12f) else Color(0xCC07111F))
            .border(1.dp, if (active) Cyan.copy(alpha = 0.32f) else Color(0xFF23384D), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) Cyan else TextSecondary,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun InstructionCard(state: NavigationUiState, accent: Color) {
    val waypoint = state.nextWaypoint
    val icon = when (waypoint.kind) {
        WaypointKind.DEPART -> Icons.Rounded.Navigation
        WaypointKind.TURN -> Icons.Rounded.TurnRight
        WaypointKind.JUMP -> Icons.Rounded.Bolt
        WaypointKind.WARNING -> Icons.Rounded.WarningAmber
        WaypointKind.ARRIVE -> Icons.Rounded.Flag
        WaypointKind.CRUISE -> Icons.Rounded.Navigation
    }
    val iconColor = when (waypoint.kind) {
        WaypointKind.WARNING -> WarningOrange
        WaypointKind.ARRIVE -> StellarGold
        else -> accent
    }
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = iconColor.copy(alpha = 0.42f),
        contentPadding = PaddingValues(13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(57.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(iconColor.copy(alpha = 0.12f))
                    .border(1.dp, iconColor.copy(alpha = 0.28f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatInstructionDistance(state.distanceToNextWaypointLy),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = waypoint.action,
                        style = MaterialTheme.typography.labelMedium,
                        color = iconColor,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = waypoint.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = waypoint.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun NavigationStats(state: NavigationUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        StatCell("剩余航行", formatDurationMinutes(state.remainingDurationMinutes), Modifier.weight(1.1f), Cyan)
        StatCell(
            "预计抵达",
            if (state.status == NavStatus.PAUSED || state.status == NavStatus.WAITING) {
                "--:--"
            } else {
                formatClock(state.etaEpochMillis)
            },
            Modifier.weight(0.9f),
            TextPrimary,
        )
        StatCell("当前航速", formatSpeed(state.currentSpeedLyPerMinute), Modifier.weight(1.2f), StellarGold)
        StatCell("剩余航程", formatInstructionDistance(state.remainingDistanceLy), Modifier.weight(1.1f), TextPrimary)
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xDD071321))
            .border(1.dp, Color(0xFF1B3147), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            value,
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

@Composable
private fun ActiveEventCard(
    navigation: NavigationUiState,
    onAction: (EventAction) -> Unit,
) {
    val event = navigation.activeEvent ?: return
    val accent = when (event.event.category) {
        EventCategory.NATURAL -> WarningRed
        EventCategory.TRAFFIC -> WarningOrange
        EventCategory.COMEDY -> NebulaPink
    }
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.65f),
        contentPadding = PaddingValues(13.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    event.event.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                NeonBadge(
                    "${event.event.category.displayName} · ${event.remainingSeconds.toInt()}s",
                    color = accent,
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = event.event.message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = event.event.advice,
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (event.autoRerouteInSeconds != null) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = NebulaViolet, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "智能绕行将在 ${event.autoRerouteInSeconds} 秒后自动执行",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaViolet,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                EventActionButton(
                    label = "绕行",
                    icon = Icons.Rounded.TurnRight,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { onAction(EventAction.DETOUR) },
                )
                EventActionButton(
                    label = "等待",
                    icon = Icons.Rounded.Pause,
                    accent = WarningOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { onAction(EventAction.WAIT) },
                )
                EventActionButton(
                    label = "继续",
                    icon = Icons.Rounded.Navigation,
                    accent = Cyan,
                    modifier = Modifier.weight(1f),
                    onClick = { onAction(EventAction.CONTINUE) },
                )
            }
        }
    }
}

@Composable
private fun EventActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .height(35.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
    }
}

@Composable
private fun RouteProgressPanel(state: NavigationUiState) {
    val accent = com.galaxymap.app.ui.components.parseColor(state.route.colorHex)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xEE071321))
            .border(1.dp, Color(0xFF1B334A), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.route.origin.name,
                style = MaterialTheme.typography.labelSmall,
                color = Cyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${(state.progress * 100f).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
            )
            Text(
                text = state.route.destination.name,
                style = MaterialTheme.typography.labelSmall,
                color = StellarGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
        }
        Spacer(Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF1A2D40)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(state.progress.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(Cyan, accent, StellarGold)),
                    ),
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TinyStatusDot(SpaceGreen, "飞船状态良好")
            Spacer(Modifier.width(10.dp))
            Text(
                "风险 ${riskLabel(state.riskLevel)}",
                style = MaterialTheme.typography.labelSmall,
                color = riskColor(state.riskLevel),
            )
            if (state.detourCount > 0) {
                Spacer(Modifier.width(10.dp))
                Text(
                    "绕行 ${state.detourCount} 次",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningOrange,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                "事件 ${state.eventLog.size}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun NavigationControls(
    state: NavigationUiState,
    voiceEnabled: Boolean,
    onPause: () -> Unit,
    onVoice: () -> Unit,
    onSpeed: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ControlWithLabel(
            icon = if (state.status == NavStatus.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
            label = if (state.status == NavStatus.PAUSED) "继续" else "暂停",
            accent = if (state.status == NavStatus.PAUSED) Cyan else TextPrimary,
            onClick = onPause,
        )
        ControlWithLabel(
            icon = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
            label = if (voiceEnabled) "语音" else "静音",
            accent = if (voiceEnabled) Cyan else TextMuted,
            onClick = onVoice,
        )
        ControlWithLabel(
            icon = Icons.Rounded.Speed,
            label = "×${formatTimeScale(state.timeMultiplier)}",
            accent = NebulaViolet,
            onClick = onSpeed,
        )
        ControlWithLabel(
            icon = Icons.Rounded.WaterDrop,
            label = "能量 ${(100 - state.progress * 18f).toInt()}%",
            accent = StellarGold,
            onClick = null,
        )
    }
}

@Composable
private fun ControlWithLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onClick: (() -> Unit)?,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(CircleShape)
                .background(Color(0xEE071321))
                .border(1.dp, accent.copy(alpha = 0.25f), CircleShape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun ArrivalOverlay(
    state: NavigationUiState,
    onFinish: () -> Unit,
) {
    val blocker = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xE6020610),
                        Color(0xF0050E1C),
                        Color(0xFF020610),
                    ),
                ),
            )
            .clickable(
                interactionSource = blocker,
                indication = null,
                onClick = {},
            ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(StellarGold.copy(alpha = 0.12f))
                    .border(1.dp, StellarGold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = StellarGold,
                    modifier = Modifier.size(42.dp),
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                "已抵达目的地",
                style = MaterialTheme.typography.labelMedium,
                color = StellarGold,
                letterSpacing = 3.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                state.route.destination.name,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                state.route.destination.region,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Spacer(Modifier.height(24.dp))
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = StellarGold.copy(alpha = 0.24f),
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                    ArrivalMetric("航行距离", formatInstructionDistance(state.route.distanceLy + state.detourExtraLy))
                    ArrivalMetric("动态事件", "${state.eventLog.size} 个")
                    ArrivalMetric("航行评价", if (state.detourCount > 1) "B+" else "A")
                }
            }
            Spacer(Modifier.height(22.dp))
            PrimaryGlowButton(
                text = "完成导航",
                onClick = onFinish,
                icon = Icons.Rounded.Check,
                color = StellarGold,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "本次航行已写入导航历史 · GALAXY MAP",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun ArrivalMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = StellarGold,
            maxLines = 1,
        )
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

private fun formatTimeScale(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString() else value.toString()
}

private fun formatSpeed(lyPerMinute: Double): String {
    if (lyPerMinute <= 0.0) return "待命"
    if (lyPerMinute < 0.05) {
        return "${"%.1f".format(lyPerMinute * 525_600.0)} c"
    }
    return "${"%.1f".format(lyPerMinute)} ly/min"
}
