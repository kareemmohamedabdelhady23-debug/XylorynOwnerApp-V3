package com.xyloryn.owner.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.EmeraldOptimal
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.ObsidianBlack
import com.xyloryn.owner.ui.theme.PureBlack
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

/**
 * Single-vehicle studio showcase for XYLORYN SUPER EDITION SP (3-Rotor Wankel Rotary).
 * Uses calm, eye-friendly entrance animation without distracting flicker.
 */
@Composable
fun VehicleHeroShowcase(
    isConnected: Boolean,
    healthPercent: Int,
    lightsActive: Boolean,
    beaconActive: Boolean,
    onOpenGarage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val lightsBoost by animateFloatAsState(
        targetValue = if (lightsActive) 1.0f else 0.55f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "lights_studio_glow"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(PureBlack, palette.background, palette.surface)
                )
            )
            .border(
                width = 1.dp,
                color = if (lightsActive || beaconActive) palette.accent.copy(alpha = 0.62f) else palette.border,
                shape = RoundedCornerShape(26.dp)
            )
            .clickable(onClick = onOpenGarage)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.vehicle_model),
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TitaniumWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.vehicle_edition),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(DarkCrimson.copy(alpha = 0.45f))
                            .border(1.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.demo_data_badge),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TitaniumWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) EmeraldOptimal else BloodRed)
                        )
                        Text(
                            text = if (isConnected) {
                                "${stringResource(R.string.health_summary_label)} $healthPercent%"
                            } else {
                                stringResource(R.string.status_disconnected)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TitaniumSilver
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Exact 16:9 dark studio photography of XYLORYN SUPER EDITION SP
            AnimatedVisibility(
                visible = appeared,
                enter = fadeIn(tween(650, easing = FastOutSlowInEasing))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.xyloryn_front),
                        contentDescription = stringResource(R.string.vehicle_model),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    Color.Transparent,
                                    palette.surface.copy(alpha = 0.90f)
                                )
                            )
                        )

                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.34f * lightsBoost),
                                    palette.accentSoft.copy(alpha = 0.16f * lightsBoost),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.50f, h * 0.88f),
                                radius = w * 0.45f
                            ),
                            topLeft = Offset(w * 0.05f, h * 0.72f),
                            size = Size(w * 0.90f, h * 0.30f)
                        )

                        if (beaconActive) {
                            drawCircle(
                                color = BloodRed.copy(alpha = 0.75f),
                                radius = w * 0.15f,
                                center = Offset(w * 0.50f, h * 0.54f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.demo_disclaimer),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = TitaniumSilver.copy(alpha = 0.78f)
                )

                if (lightsActive) {
                    Text(
                        text = stringResource(R.string.studio_lights_on),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = TitaniumWhite
                    )
                }
            }
        }
    }
}
