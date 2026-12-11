package com.xyloryn.owner.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.model.OwnerTab
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.PureBlack
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

/**
 * V3 Floating Glass Bottom Navigation: balanced blur, delicate glass border,
 * soft shadow, and calm active-tab indicator.
 */
@Composable
fun XylorynBottomBar(
    selectedTab: OwnerTab,
    onSelectTab: (OwnerTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    val shape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Translucent frosted glass backdrop
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(
                    elevation = 24.dp,
                    shape = shape,
                    ambientColor = PureBlack,
                    spotColor = PureBlack
                )
                .clip(shape)
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(20.dp)
                    } else {
                        Modifier
                    }
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB81E2228),
                            Color(0xD80A0C0F)
                        )
                    )
                )
        )

        // Glass surface & interactive items
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0x88101216))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            TitaniumWhite.copy(alpha = 0.24f),
                            TitaniumSilver.copy(alpha = 0.08f)
                        )
                    ),
                    shape = shape
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OwnerTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.03f else 0.98f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    label = "v3_tab_scale"
                )
                val tint by animateColorAsState(
                    targetValue = if (isSelected) TitaniumWhite else TitaniumSilver.copy(alpha = 0.65f),
                    animationSpec = tween(260),
                    label = "v3_tab_tint"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) palette.accent.copy(alpha = 0.18f) else Color.Transparent,
                    animationSpec = tween(260),
                    label = "v3_pill_bg"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (isSelected) TitaniumWhite.copy(alpha = 0.16f) else Color.Transparent,
                    animationSpec = tween(260),
                    label = "v3_pill_border"
                )

                val icon: ImageVector = when (tab) {
                    OwnerTab.HOME -> Icons.Rounded.Home
                    OwnerTab.VEHICLE -> Icons.Rounded.DirectionsCar
                    OwnerTab.CONTROLS -> Icons.Rounded.Tune
                    OwnerTab.SERVICES -> Icons.Rounded.Build
                    OwnerTab.PROFILE -> Icons.Rounded.Person
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillBg)
                        .border(0.8.dp, pillBorder, RoundedCornerShape(22.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(vertical = 7.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(tab.labelRes),
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 16.dp else 0.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) palette.accent else Color.Transparent)
                    )
                }
            }
        }
    }
}
