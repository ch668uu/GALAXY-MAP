package com.galaxymap.app.ui.detail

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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.displayName
import com.galaxymap.app.data.model.shortName
import com.galaxymap.app.ui.components.DangerMeter
import com.galaxymap.app.ui.components.DestinationArtwork
import com.galaxymap.app.ui.components.EmptyState
import com.galaxymap.app.ui.components.GlassPanel
import com.galaxymap.app.ui.components.NeonBadge
import com.galaxymap.app.ui.components.PrimaryGlowButton
import com.galaxymap.app.ui.components.QuotePanel
import com.galaxymap.app.ui.components.RiskBadge
import com.galaxymap.app.ui.components.ScreenDivider
import com.galaxymap.app.ui.components.SectionHeader
import com.galaxymap.app.ui.components.StarfieldBackground
import com.galaxymap.app.ui.components.formatCount
import com.galaxymap.app.ui.components.formatGravity
import com.galaxymap.app.ui.components.formatLightYears
import com.galaxymap.app.ui.components.formatRating
import com.galaxymap.app.ui.components.formatTemperature
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.components.riskColor
import com.galaxymap.app.ui.components.starGrade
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

@Composable
fun DestinationDetailScreen(
    viewModel: DestinationDetailViewModel,
    onBack: () -> Unit,
    onPlanRoute: (String) -> Unit,
    onOpenDestination: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val destination = state.destination
    val context = LocalContext.current

    if (destination == null) {
        StarfieldBackground(modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmptyState(
                    title = "坐标已从星图移除",
                    description = "这个目的地可能已被星际交通管理局临时封锁。",
                    actionLabel = "返回星图",
                    onAction = onBack,
                )
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        StarfieldBackground(modifier = Modifier.fillMaxSize(), showNebula = false) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 116.dp),
            ) {
                item {
                    DetailHero(
                        destination = destination,
                        isFavorite = state.isFavorite,
                        onBack = onBack,
                        onFavorite = viewModel::toggleFavorite,
                        onShare = {
                            shareDestination(context, destination)
                        },
                    )
                }
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Spacer(Modifier.height(16.dp))
                        DetailTitle(destination)
                        Spacer(Modifier.height(16.dp))
                        QuotePanel(destination.summary, accent = parseColor(destination.accentStart))
                        Spacer(Modifier.height(20.dp))
                        QuickMetrics(destination)
                        Spacer(Modifier.height(16.dp))
                        ScreenDivider()
                        Spacer(Modifier.height(20.dp))
                        SectionHeader(title = "环境档案")
                        Spacer(Modifier.height(10.dp))
                        EnvironmentGrid(destination)
                        Spacer(Modifier.height(18.dp))
                        SectionHeader(title = "目标评估")
                        Spacer(Modifier.height(10.dp))
                        AssessmentCard(destination)
                        Spacer(Modifier.height(22.dp))
                        SectionHeader(
                            title = "关于这里",
                            trailing = destination.honor.takeIf { it.isNotBlank() },
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = destination.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            lineHeight = 26.sp,
                        )
                        Spacer(Modifier.height(20.dp))
                        SectionHeader(title = "相关设施")
                        Spacer(Modifier.height(10.dp))
                        FacilitiesGrid(destination)
                        Spacer(Modifier.height(22.dp))
                        SectionHeader(
                            title = "旅行者评价",
                            trailing = "${formatRating(destination.rating)} · ${formatCount(destination.reviewCount)} 条",
                        )
                        Spacer(Modifier.height(10.dp))
                        ReviewSection(destination)
                        Spacer(Modifier.height(22.dp))
                        SectionHeader(title = "相似目的地")
                        Spacer(Modifier.height(10.dp))
                    }
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.similar, key = { it.id }) { similar ->
                            SimilarCard(
                                destination = similar,
                                onClick = { onOpenDestination(similar.id) },
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, DeepSpace.copy(alpha = 0.96f), DeepSpace),
                    ),
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier
                    .size(width = 56.dp, height = 52.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Panel.copy(alpha = 0.92f))
                    .border(1.dp, Divider, RoundedCornerShape(15.dp))
                    .clickable { viewModel.toggleFavorite() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (state.isFavorite) "取消收藏" else "收藏",
                    tint = if (state.isFavorite) NebulaPink else TextSecondary,
                    modifier = Modifier.size(21.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (state.isFavorite) "已收藏" else "收藏",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.isFavorite) NebulaPink else TextMuted,
                )
            }
            PrimaryGlowButton(
                text = "到这里去",
                onClick = { onPlanRoute(destination.id) },
                icon = Icons.Rounded.RocketLaunch,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DetailHero(
    destination: Destination,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onShare: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(352.dp),
    ) {
        DestinationArtwork(
            destination = destination,
            modifier = Modifier.fillMaxSize(),
            animate = true,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.3f),
                            Color.Transparent,
                            DeepSpace.copy(alpha = 0.98f),
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBackIos,
                contentDescription = "返回",
                onClick = onBack,
            )
            Spacer(Modifier.weight(1f))
            RoundIconButton(
                icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "收藏",
                onClick = onFavorite,
                tint = if (isFavorite) NebulaPink else TextPrimary,
            )
            Spacer(Modifier.width(8.dp))
            RoundIconButton(
                icon = Icons.Rounded.Share,
                contentDescription = "分享",
                onClick = onShare,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                NeonBadge(destination.type.displayName, color = parseColor(destination.accentStart))
                RiskBadge(destination.dangerLevel)
            }
            Spacer(Modifier.height(9.dp))
            Text(
                text = destination.name,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            if (destination.englishName.isNotBlank()) {
                Text(
                    text = destination.englishName,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanSoft,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Place, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    destination.region,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun DetailTitle(destination: Destination) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = destination.parentName.ifBlank { destination.region },
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { index ->
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (index < destination.rating.roundToInt()) StellarGold else Color(0xFF34465A),
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${formatRating(destination.rating)} · ${formatCount(destination.reviewCount)} 条评价",
                    style = MaterialTheme.typography.labelMedium,
                    color = StellarGold,
                )
            }
        }
        NeonBadge(
            text = formatLightYears(destination.distanceFromEarthLy),
            color = Cyan,
            icon = Icons.Rounded.Place,
        )
    }
}

@Composable
private fun QuickMetrics(destination: Destination) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCell("坐标", destination.coordinateLabel.substringBefore(" · "), Modifier.weight(1f))
        MetricCell("危险等级", "${destination.dangerLevel} / 5", Modifier.weight(0.7f), riskColor(destination.dangerLevel))
        MetricCell("推荐方式", destination.recommendedMode.shortName, Modifier.weight(0.7f), parseColor(destination.accentEnd))
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Panel.copy(alpha = 0.68f))
            .border(1.dp, Divider, RoundedCornerShape(13.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EnvironmentGrid(destination: Destination) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EnvironmentRow("星际坐标", destination.coordinateLabel, Cyan)
        EnvironmentRow("大气成分", destination.atmosphere, Cyan)
        EnvironmentRow("表面温度", formatTemperature(destination.temperatureC), StellarGold)
        EnvironmentRow("表面重力", formatGravity(destination.gravityG), NebulaPink)
        EnvironmentRow("文明等级", destination.civilizationLevel, parseColor(destination.accentEnd))
    }
}

@Composable
private fun EnvironmentRow(label: String, value: String, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(Panel.copy(alpha = 0.55f))
            .border(1.dp, Divider, RoundedCornerShape(13.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(Modifier.width(9.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.width(75.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AssessmentCard(destination: Destination) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = riskColor(destination.dangerLevel).copy(alpha = 0.28f),
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("危险程度", style = MaterialTheme.typography.labelMedium, color = TextSecondary, modifier = Modifier.width(75.dp))
                DangerMeter(destination.dangerLevel)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("推荐访问时间", style = MaterialTheme.typography.labelMedium, color = TextSecondary, modifier = Modifier.width(95.dp))
                Text(destination.bestVisit, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("荣誉评级", style = MaterialTheme.typography.labelMedium, color = TextSecondary, modifier = Modifier.width(75.dp))
                Text(destination.honor.ifBlank { "未评级" }, style = MaterialTheme.typography.bodySmall, color = StellarGold)
            }
        }
    }
}

@Composable
private fun FacilitiesGrid(destination: Destination) {
    val facilities = destination.facilities.ifEmpty { listOf("暂无设施记录") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        facilities.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { facility ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Cyan.copy(alpha = 0.055f))
                            .border(1.dp, Cyan.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(Cyan))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            facility,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ReviewSection(destination: Destination) {
    val reviews = rememberReviews(destination)
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        reviews.forEach { review ->
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(13.dp),
                borderColor = Divider,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(parseColor(destination.accentStart).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                review.author.take(1),
                                color = parseColor(destination.accentStart),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        Spacer(Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(review.author, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            Text(review.date, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Text(starGrade(review.rating), color = StellarGold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        review.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SimilarCard(
    destination: Destination,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = 0.75f))
            .border(1.dp, Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        DestinationArtwork(
            destination = destination,
            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp),
        )
        Column(Modifier.padding(10.dp)) {
            Text(
                destination.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                destination.type.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = TextPrimary,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color(0x8807111F))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

private data class ReviewSample(
    val author: String,
    val date: String,
    val rating: Float,
    val content: String,
)

private fun rememberReviews(destination: Destination): List<ReviewSample> {
    val typeText = when (destination.type.displayName) {
        "星云" -> "整片星云比宣传图还大。导航语音在关键时刻突然开始念诗，建议关掉语音。"
        "行星" -> "降落许可排队比想象中久，但地平线值得。记得多带一层保温膜。"
        "空间站" -> "补给效率很高，卫生间也很干净。唯一的问题是纪念品商店太贵。"
        "文明遗迹" -> "信号在遗址边缘全部消失，三秒后恢复。我不确定那三秒里发生了什么。"
        "危险区域" -> "景色无与伦比，但请严格遵守安全距离。我的护盾报警了四次。"
        "贸易中心" -> "在这里买到了一块会唱歌的陨石。卖家说它来自一个已经不存在的星系。"
        else -> "很难用地球上的语言形容。总之，值得把这次航行写进人生履历。"
    }
    val secondText = when (destination.dangerLevel) {
        0, 1 -> "服务机器人非常热情，甚至帮我重新叠了睡袋。会再来。"
        2 -> "整体体验不错，就是靠近观景台时信号会变差。"
        3 -> "风景绝佳，但建议不要带小孩和容易晕飞船的朋友。"
        else -> "我活着回来了，这本身就是一个五星好评。"
    }
    return listOf(
        ReviewSample(
            author = "星际旅人_${(destination.id.hashCode() and 0xFF)}",
            date = "3 个标准日前",
            rating = destination.rating,
            content = typeText,
        ),
        ReviewSample(
            author = "环银河慢车",
            date = "17 个标准日前",
            rating = (destination.rating - 0.2f).coerceAtLeast(3f),
            content = secondText,
        ),
    )
}

private fun shareDestination(context: android.content.Context, destination: Destination) {
    val text = buildString {
        append("【GALAXY MAP】我发现了 ${destination.name}\n")
        append("${destination.type.displayName} · ${destination.region}\n")
        append("距地球 ${formatLightYears(destination.distanceFromEarthLy)} · 风险 ${destination.dangerLevel}/5\n")
        append(destination.summary)
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "分享星际坐标"))
}
