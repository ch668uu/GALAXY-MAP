package com.galaxymap.app.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.Divider
import com.galaxymap.app.ui.theme.TextMuted

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val items = listOf(
    BottomDestination(Routes.MAP, "地图", Icons.Rounded.Public),
    BottomDestination(Routes.SEARCH, "搜索", Icons.Rounded.Search),
    BottomDestination(Routes.ROUTE, "路线", Icons.AutoMirrored.Rounded.AltRoute),
    BottomDestination(Routes.SERVICES, "星际服务", Icons.Rounded.Storefront),
    BottomDestination(Routes.PROFILE, "我的", Icons.Rounded.Person),
)

@Composable
fun GalaxyBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        DeepSpace.copy(alpha = 0.0f),
                        DeepSpace.copy(alpha = 0.96f),
                        Color(0xFF020610),
                    ),
                ),
            )
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Divider, Color.Transparent),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route ||
                    (item.route == Routes.MAP && currentRoute == null)
                BottomItem(
                    item = item,
                    selected = selected,
                    onClick = { onSelect(item.route) },
                )
            }
        }
    }
}

@Composable
private fun BottomItem(
    item: BottomDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint by animateColorAsState(
        targetValue = if (selected) Cyan else TextMuted,
        label = "bottom-tint",
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        label = "bottom-pill",
    )
    Column(
        modifier = Modifier
            .width(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 26.dp)
                .clip(RoundedCornerShape(50))
                .background(Cyan.copy(alpha = 0.12f * pillAlpha)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontSize = 10.sp,
        )
        Box(
            Modifier
                .padding(top = 2.dp)
                .size(3.dp)
                .clip(CircleShape)
                .background(Cyan.copy(alpha = pillAlpha)),
        )
    }
}
