package com.xyloryn.owner.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.ActionConfirmation
import com.xyloryn.owner.model.QuickActionType
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.theme.CarbonElevated
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

private data class QuickActionItem(
    val type: QuickActionType,
    val labelRes: Int,
    val icon: ImageVector,
    val isActive: Boolean
)

@Composable
fun QuickActionsBar(
    status: VehicleStatusData,
    confirmation: ActionConfirmation?,
    onActionClick: (QuickActionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    val actions = listOf(
        QuickActionItem(QuickActionType.LOCK, R.string.action_lock, Icons.Rounded.Lock, status.isLocked),
        QuickActionItem(QuickActionType.UNLOCK, R.string.action_unlock, Icons.Rounded.LockOpen, !status.isLocked),
        QuickActionItem(QuickActionType.LIGHTS, R.string.action_lights, Icons.Rounded.Highlight, status.lightsActive),
        QuickActionItem(QuickActionType.CLIMATE, R.string.action_climate, Icons.Rounded.AcUnit, status.climateActive),
        QuickActionItem(QuickActionType.TRUNK, R.string.action_trunk, Icons.Rounded.DirectionsCar, status.isTrunkOpen),
        QuickActionItem(QuickActionType.FIND_VEHICLE, R.string.action_find, Icons.Rounded.MyLocation, status.beaconActive)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.section_quick_actions),
                style = MaterialTheme.typography.titleMedium,
                color = TitaniumWhite
            )
            Text(
                text = stringResource(R.string.quick_actions_note),
                style = MaterialTheme.typography.labelSmall,
                color = TitaniumSilver.copy(alpha = 0.72f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(actions, key = { it.type }) { item ->
                QuickActionTile(
                    item = item,
                    onClick = { onActionClick(item.type) }
                )
            }
        }

        AnimatedVisibility(
            visible = confirmation != null,
            enter = fadeIn(tween(260)) + expandVertically(tween(280)),
            exit = fadeOut(tween(240)) + shrinkVertically(tween(260))
        ) {
            confirmation?.let { conf ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(palette.accentSoft.copy(alpha = 0.55f), CarbonElevated)
                            )
                        )
                        .border(1.dp, palette.accent.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = TitaniumWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = conf.message,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TitaniumWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    item: QuickActionItem,
    onClick: () -> Unit
) {
    val palette = LocalXylorynPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "action_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (item.isActive) palette.accent else palette.border,
        animationSpec = tween(250),
        label = "action_border"
    )

    val containerBg by animateColorAsState(
        targetValue = if (item.isActive) palette.accentSoft.copy(alpha = 0.42f) else palette.surface,
        animationSpec = tween(250),
        label = "action_bg"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(containerBg)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp, horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (item.isActive) palette.accent else GunmetalGraphite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = stringResource(item.labelRes),
                tint = TitaniumWhite,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(item.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (item.isActive) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (item.isActive) TitaniumWhite else TitaniumSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
