package com.galaxymap.app.ui.profile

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.data.model.HistoryEntry
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.formatDateTime
import com.galaxymap.app.ui.components.formatRouteDistance
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.search.DestinationResultRow
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Divider
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.Panel
import com.galaxymap.app.ui.theme.PanelHigh
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary
import com.galaxymap.app.ui.theme.WarningRed

@Composable
fun FavoritesScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOpenDestination: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScaffold(
        title = "收藏地点",
        subtitle = "已保存 ${state.favorites.size} 个星际坐标",
        onBack = onBack,
    ) {
        if (state.favorites.isEmpty()) {
            item {
                EmptyState(
                    title = "收藏夹还是空的",
                    description = "在目的地详情页点击心形按钮，就能把喜欢的星系、行星或空间站保存到这里。",
                    icon = Icons.Rounded.FavoriteBorder,
                )
            }
        } else {
            items(state.favorites.size) { index ->
                val destination = state.favorites[index]
                DestinationResultRow(
                    destination = destination,
                    isFavorite = true,
                    onClick = { onOpenDestination(destination.id) },
                    onFavorite = { viewModel.toggleFavorite(destination.id) },
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun HistoryScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOpenDestination: (String) -> Unit,
    onPlanRoute: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = PanelHigh,
            title = { Text("清空导航历史？", color = TextPrimary) },
            text = {
                Text(
                    "累计航程与导航次数也会一并重置。此操作无法撤销。",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        viewModel.clearHistory()
                    },
                ) {
                    Text("确认清空", color = WarningRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("取消", color = Cyan)
                }
            },
        )
    }

    ProfileScaffold(
        title = "导航历史",
        subtitle = "${state.history.size} 条已完成航线",
        onBack = onBack,
        actions = {
            if (state.history.isNotEmpty()) {
                IconButton(onClick = { showClearDialog = true }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "清空历史", tint = TextMuted)
                }
            }
        },
    ) {
        if (state.history.isEmpty()) {
            item {
                EmptyState(
                    title = "还没有完成过航行",
                    description = "选择一条航线并抵达目的地后，这次旅程会自动记录在这里。",
                    icon = Icons.Rounded.History,
                )
            }
        } else {
            items(state.history.size) { index ->
                val entry = state.history[index]
                HistoryCard(
                    entry = entry,
                    onOpen = { onOpenDestination(entry.destinationId) },
                    onReroute = { onPlanRoute(entry.destinationId) },
                    onShare = { shareHistory(context, entry) },
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HistoryCard(
    entry: HistoryEntry,
    onOpen: () -> Unit,
    onReroute: () -> Unit,
    onShare: () -> Unit,
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = Cyan.copy(alpha = 0.16f),
        contentPadding = PaddingValues(12.dp),
        onClick = onOpen,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Cyan.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Cyan, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${entry.originName} → ${entry.destinationName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        formatDateTime(entry.finishedAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                NeonBadge(entry.mode.displayName, color = Cyan)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HistoryMetric("航程", formatRouteDistance(entry.distanceLy), Modifier.weight(1f))
                HistoryMetric("方案", entry.routeTitle, Modifier.weight(1f))
                HistoryMetric("动态事件", "${entry.eventCount} 个", Modifier.weight(0.8f))
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "已抵达 · 航行记录已同步",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "分享路线", tint = TextMuted, modifier = Modifier.size(17.dp))
                }
                Text(
                    "再次前往",
                    style = MaterialTheme.typography.labelMedium,
                    color = Cyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Cyan.copy(alpha = 0.1f))
                        .clickable(onClick = onReroute)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun HistoryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFF081321))
            .padding(horizontal = 8.dp, vertical = 7.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
    }
}

@Composable
fun RecentSearchesScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOpenDestination: (String) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScaffold(
        title = "最近搜索",
        subtitle = "${state.recentSearches.size} 条搜索记录",
        onBack = onBack,
        actions = {
            if (state.recentSearches.isNotEmpty()) {
                IconButton(onClick = viewModel::clearRecentSearches) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "清空最近搜索", tint = TextMuted)
                }
            }
        },
    ) {
        if (state.recentSearches.isEmpty()) {
            item {
                EmptyState(
                    title = "暂无搜索记录",
                    description = "搜索过的星系、行星和空间站会自动保留在这里，方便下一次出发。",
                    icon = Icons.Rounded.Search,
                    actionLabel = "去搜索",
                    onAction = onOpenSearch,
                )
            }
        } else {
            items(state.recentSearches.size) { index ->
                val item = state.recentSearches[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Panel.copy(alpha = 0.64f))
                        .border(1.dp, Divider, RoundedCornerShape(14.dp))
                        .clickable {
                            val destination = item.destination
                            if (destination != null) {
                                onOpenDestination(destination.id)
                            } else {
                                onOpenSearch()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.width(24.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(33.dp)
                            .clip(CircleShape)
                            .background(Cyan.copy(alpha = 0.07f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Cyan.copy(alpha = 0.75f), modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.query,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            item.destination?.let { it.type.displayName + " · " + it.region } ?: "未匹配到星图坐标，点击重新搜索",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val accent = item.destination?.let { parseColor(it.accentStart) } ?: TextMuted
                    Text(
                        if (item.destination != null) "查看" else "搜索",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }
        }
    }
}

private fun shareHistory(context: android.content.Context, entry: HistoryEntry) {
    val text = buildString {
        append("【GALAXY MAP · 星际航线分享】\n")
        append("${entry.originName} → ${entry.destinationName}\n")
        append("方案：${entry.routeTitle} · ${entry.mode.displayName}\n")
        append("航程：${formatRouteDistance(entry.distanceLy)}\n")
        append("动态事件：${entry.eventCount} 个\n")
        append("快来 GALAXY MAP 规划你的星际航线。\n")
        append("官网 https://galaxymap.chyblog.top/")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "分享星际航线"))
}
