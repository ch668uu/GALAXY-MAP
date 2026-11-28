package com.galaxymap.app.ui.search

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.DestinationType
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.data.model.shortName
import com.galaxymap.app.ui.components.DestinationArtwork
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.RiskBadge
import com.galaxymap.app.ui.components.SectionHeader
import com.galaxymap.app.ui.components.StarfieldBackground
import com.galaxymap.app.ui.components.formatLightYears
import com.galaxymap.app.ui.components.formatRating
import com.galaxymap.app.ui.components.modeColor
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.CyanSoft
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Divider
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.Panel
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.TextSecondary

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onOpenDestination: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current

    StarfieldBackground(modifier = modifier.fillMaxSize(), showNebula = true) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
        ) {
            item {
                SearchHeader()
                Spacer(Modifier.height(16.dp))
                SearchField(
                    query = state.query,
                    onQueryChange = viewModel::setQuery,
                    onSubmit = {
                        viewModel.submitSearch()
                        keyboard?.hide()
                    },
                    onClear = { viewModel.setQuery("") },
                )
                Spacer(Modifier.height(12.dp))
                CategorySelector(
                    selected = state.selectedType,
                    onSelected = viewModel::selectType,
                )
                Spacer(Modifier.height(18.dp))
            }

            if (state.query.isBlank() && state.selectedType == null) {
                if (state.recentSearches.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "最近搜索",
                            trailing = "清空",
                            onClick = viewModel::clearRecentSearches,
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.recentSearches) { recent ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Panel.copy(alpha = 0.8f))
                                        .border(1.dp, Divider, RoundedCornerShape(50))
                                        .clickable {
                                            viewModel.setQuery(recent)
                                            viewModel.submitSearch(recent)
                                        }
                                        .padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(recent, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                }
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                    }
                }

                if (state.favorites.isNotEmpty()) {
                    item {
                        SectionHeader(title = "我的收藏", trailing = "${state.favorites.size} 个目的地")
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.favorites, key = { it.id }) { destination ->
                                FavoriteMiniCard(
                                    destination = destination,
                                    onClick = { onOpenDestination(destination.id) },
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = StellarGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("热门目的地", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${state.hotDestinations.size} 个推荐",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                items(state.hotDestinations, key = { it.id }) { destination ->
                    DestinationResultRow(
                        destination = destination,
                        isFavorite = destination.id in state.favorites.map { it.id },
                        onClick = {
                            viewModel.openDestination(destination)
                            onOpenDestination(destination.id)
                        },
                        onFavorite = { viewModel.toggleFavorite(destination.id) },
                    )
                    Spacer(Modifier.height(9.dp))
                }

                item {
                    Spacer(Modifier.height(18.dp))
                    SectionHeader(title = "宇宙速览", trailing = "全目录 ${state.totalCount} 个坐标")
                    Spacer(Modifier.height(10.dp))
                    DiscoveryStats(state)
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (state.query.isNotBlank()) "搜索结果" else "分类浏览",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${state.results.size} 个目的地",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                        Spacer(Modifier.weight(1f))
                        if (state.selectedType != null) {
                            Text(
                                text = "清除筛选",
                                style = MaterialTheme.typography.labelMedium,
                                color = Cyan,
                                modifier = Modifier.clickable { viewModel.selectType(null) },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (state.results.isEmpty()) {
                    item {
                        EmptyState(
                            title = "没有找到这个坐标",
                            description = "试试搜索“猎户座星云”“比邻星 b”或“戴森球空间站”。也可能是该区域尚未被星图收录。",
                            actionLabel = "清除搜索",
                            onAction = viewModel::clearFilters,
                        )
                    }
                } else {
                    items(state.results, key = { it.id }) { destination ->
                        DestinationResultRow(
                            destination = destination,
                            isFavorite = destination.id in state.favorites.map { it.id },
                            onClick = {
                                viewModel.openDestination(destination)
                                onOpenDestination(destination.id)
                            },
                            onFavorite = { viewModel.toggleFavorite(destination.id) },
                        )
                        Spacer(Modifier.height(9.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "探索宇宙",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "输入目的地，规划你的下一段星际航程",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Cyan.copy(alpha = 0.09f))
                .border(1.dp, Cyan.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = Cyan,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("实时星图", style = MaterialTheme.typography.labelSmall, color = Cyan)
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                "搜索星系、星云、行星、空间站…",
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = Cyan)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Rounded.Clear, contentDescription = "清空", tint = TextMuted)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            onSubmit()
        }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DeepSpace.copy(alpha = 0.82f),
            unfocusedContainerColor = DeepSpace.copy(alpha = 0.72f),
            focusedBorderColor = Cyan.copy(alpha = 0.65f),
            unfocusedBorderColor = Divider,
            cursorColor = Cyan,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
        ),
    )
}

@Composable
private fun CategorySelector(
    selected: DestinationType?,
    onSelected: (DestinationType?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        item {
            CategoryPill(
                label = "全部",
                active = selected == null,
                onClick = { onSelected(null) },
                color = Cyan,
            )
        }
        items(DestinationType.entries.toList()) { type ->
            CategoryPill(
                label = type.displayName,
                active = selected == type,
                onClick = { onSelected(if (selected == type) null else type) },
                color = typeColor(type),
            )
        }
    }
}

@Composable
private fun CategoryPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    color: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) color.copy(alpha = 0.18f) else Panel.copy(alpha = 0.58f))
            .border(
                1.dp,
                if (active) color.copy(alpha = 0.65f) else Divider,
                RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) color else TextSecondary,
        )
    }
}

@Composable
private fun FavoriteMiniCard(
    destination: Destination,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .width(230.dp)
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = 0.7f))
            .border(1.dp, NebulaPink.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DestinationArtwork(
            destination = destination,
            modifier = Modifier
                .size(width = 76.dp, height = 82.dp)
                .clip(RoundedCornerShape(16.dp)),
        )
        Column(Modifier.padding(horizontal = 10.dp)) {
            Text(
                destination.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                destination.type.displayName + " · " + formatLightYears(destination.distanceFromEarthLy),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = StellarGold, modifier = Modifier.size(11.dp))
                Spacer(Modifier.width(3.dp))
                Text(formatRating(destination.rating), style = MaterialTheme.typography.labelSmall, color = StellarGold)
                Spacer(Modifier.width(7.dp))
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = NebulaPink, modifier = Modifier.size(11.dp))
            }
        }
    }
}

@Composable
fun DestinationResultRow(
    destination: Destination,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        borderColor = parseColor(destination.accentStart).copy(alpha = 0.22f),
        contentPadding = PaddingValues(10.dp),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DestinationArtwork(
                destination = destination,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = destination.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "取消收藏" else "收藏",
                        tint = if (isFavorite) NebulaPink else TextMuted,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onFavorite),
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = destination.englishName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = destination.summary,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    NeonBadge(destination.type.displayName, color = parseColor(destination.accentStart))
                    RiskBadge(destination.dangerLevel)
                    NeonBadge(
                        "推荐 ${destination.recommendedMode.shortName}",
                        color = modeColor(destination.recommendedMode.name),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        formatLightYears(destination.distanceFromEarthLy),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanSoft,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "★ ${formatRating(destination.rating)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StellarGold,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        destination.region,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoveryStats(state: SearchUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        StatBlock("目的地", "${state.totalCount}", Cyan, Modifier.weight(1f))
        StatBlock("已收藏", "${state.favorites.size}", NebulaPink, Modifier.weight(1f))
        StatBlock("最近搜索", "${state.recentSearches.size}", StellarGold, Modifier.weight(1f))
    }
}

@Composable
private fun StatBlock(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Panel.copy(alpha = 0.65f))
            .border(1.dp, Divider, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            color = color,
            fontSize = 22.sp,
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

private fun typeColor(type: DestinationType): Color = when (type) {
    DestinationType.SUPERCLUSTER -> Color(0xFF8A7DFF)
    DestinationType.GALAXY -> Color(0xFF7FB2FF)
    DestinationType.NEBULA -> NebulaPink
    DestinationType.STAR -> StellarGold
    DestinationType.PLANET -> Cyan
    DestinationType.MOON -> Color(0xFFC7D3E8)
    DestinationType.STATION -> Color(0xFF7EF0B2)
    DestinationType.RELIC -> Color(0xFFB69CFF)
    DestinationType.TRADE -> Color(0xFFFFD275)
    DestinationType.TOURIST -> Color(0xFFFF9FD6)
    DestinationType.DANGER -> Color(0xFFFF6A88)
}
