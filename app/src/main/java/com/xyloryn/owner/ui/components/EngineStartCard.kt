package com.xyloryn.owner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.EngineStartState
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.EmeraldOptimal
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

/**
 * V3 Engine Start Experience for the 3-Rotor Wankel Rotary powertrain (UI Simulation Only).
 */
@Composable
fun EngineStartCard(
    engineState: EngineStartState,
    targetRpm: Int,
    engineTempCelsius: Int,
    onToggleEngineStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    val isRunningOrStarting = engineState != EngineStartState.ENGINE_OFF

    val animatedRpm by animateIntAsState(
        targetValue = targetRpm,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "rotary_rpm"
    )
    val rpmFraction by animateFloatAsState(
        targetValue = (targetRpm / 9500f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "rotary_rpm_arc"
    )
    val stateColor by animateColorAsState(
        targetValue = when (engineState) {
            EngineStartState.ENGINE_OFF -> TitaniumSilver
            EngineStartState.IGNITION -> Color(0xFFF59E0B)
            EngineStartState.ENGINE_STARTING -> BloodRed
            EngineStartState.ENGINE_RUNNING -> EmeraldOptimal
        },
        animationSpec = tween(350),
        label = "engine_state_color"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xB8181B20), palette.surface)
                )
            )
            .border(
                width = 1.dp,
                color = if (isRunningOrStarting) palette.accent.copy(alpha = 0.65f) else palette.border,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                XylorynEmblem(
                    size = 24.dp,
                    redIllumination = if (isRunningOrStarting) 0.85f else 0.2f
                )
                Text(
                    text = stringResource(R.string.rotary_spec_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = TitaniumWhite
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GunmetalGraphite)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(engineState.labelRes),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = stateColor
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Smooth 3-Rotor RPM Arc Gauge
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(116.dp)) {
                    drawArc(
                        color = GunmetalGraphite,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                    if (rpmFraction > 0.005f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(TitaniumSilver, BloodRed, BloodRed)
                            ),
                            startAngle = 135f,
                            sweepAngle = 270f * rpmFraction,
                            useCenter = false,
                            style = Stroke(width = 12f, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$animatedRpm",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TitaniumWhite
                    )
                    Text(
                        text = stringResource(R.string.rpm_unit),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Tactile ENGINE START / STOP Button
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isRunningOrStarting) {
                                    listOf(GunmetalGraphite, Color(0xFF23272D))
                                } else {
                                    listOf(DarkCrimson, BloodRed)
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (isRunningOrStarting) TitaniumSilver.copy(alpha = 0.4f) else BloodRed,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(onClick = onToggleEngineStart)
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            if (isRunningOrStarting) R.string.engine_stop_btn else R.string.engine_start_btn
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TitaniumWhite
                    )
                }

                Text(
                    text = "${stringResource(R.string.status_engine_temp)}: ${engineTempCelsius}°C",
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.engine_sim_note),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TitaniumSilver.copy(alpha = 0.72f)
        )
    }
}
