package com.xyloryn.owner.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.TelemetryLoadState
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.EmeraldOptimal
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

private data class IntelligenceCardModel(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val progress: Float? = null
)

@Composable
fun VehicleStatusGrid(
    telemetryState: TelemetryLoadState,
    status: VehicleStatusData,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.section_vehicle_status),
                    style = MaterialTheme.typography.titleMedium,
                    color = TitaniumWhite
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(GunmetalGraphite)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.demo_data_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TitaniumSilver
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onRefresh)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.refresh_telemetry),
                    tint = TitaniumSilver,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.refresh_telemetry),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(
            targetState = telemetryState,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
            label = "v3_telemetry_state"
        ) { state ->
            when (state) {
                TelemetryLoadState.LOADING -> TelemetryLoadingCard()
                TelemetryLoadState.ERROR -> TelemetryErrorCard(onRetry = onRefresh)
                TelemetryLoadState.READY -> ReadyIntelligenceCards(status = status, accent = palette.accent)
            }
        }
    }
}

@Composable
private fun ReadyIntelligenceCards(status: VehicleStatusData, accent: Color) {
    val cards = listOf(
        IntelligenceCardModel(
            title = stringResource(R.string.status_engine),
            value = stringResource(status.engineState.labelRes),
            subtitle = "${status.rpm} ${stringResource(R.string.rpm_unit)} • ${stringResource(R.string.rotary_spec_badge)}",
            icon = Icons.Rounded.Speed,
            accentColor = accent
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_engine_temp),
            value = "${status.engineTempCelsius}°C",
            subtitle = stringResource(R.string.status_cooling_val),
            icon = Icons.Rounded.Thermostat,
            accentColor = TitaniumSilver
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_gearbox),
            value = "7-DCT",
            subtitle = stringResource(R.string.status_gearbox_val),
            icon = Icons.Rounded.Settings,
            accentColor = TitaniumSilver
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_fuel),
            value = "${status.fuelPercent}%",
            subtitle = stringResource(R.string.status_fuel_sub),
            icon = Icons.Rounded.LocalGasStation,
            accentColor = accent,
            progress = status.fuelPercent / 100f
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_battery),
            value = "${status.batteryPercent}%",
            subtitle = stringResource(R.string.status_battery_sub),
            icon = Icons.Rounded.BatteryChargingFull,
            accentColor = EmeraldOptimal,
            progress = status.batteryPercent / 100f
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_tires),
            value = "${status.tireFrontPsi} / ${status.tireRearPsi} PSI",
            subtitle = stringResource(R.string.status_tires_sub),
            icon = Icons.Rounded.TireRepair,
            accentColor = TitaniumSilver
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.health_summary_label),
            value = "${status.healthPercent}%",
            subtitle = stringResource(R.string.health_summary_val),
            icon = Icons.Rounded.FavoriteBorder,
            accentColor = EmeraldOptimal
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_cooling),
            value = "${status.coolingTempCelsius}°C",
            subtitle = stringResource(R.string.status_cooling_val),
            icon = Icons.Rounded.AcUnit,
            accentColor = TitaniumSilver
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_maintenance),
            value = "${status.maintenanceRemainingKm} km",
            subtitle = stringResource(R.string.status_maintenance_val),
            icon = Icons.Rounded.Build,
            accentColor = TitaniumSilver
        ),
        IntelligenceCardModel(
            title = stringResource(R.string.status_lock),
            value = stringResource(if (status.isLocked) R.string.status_locked else R.string.status_unlocked),
            subtitle = stringResource(
                if (status.isLocked) R.string.status_lock_sub_locked else R.string.status_lock_sub_unlocked
            ),
            icon = if (status.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
            accentColor = if (status.isLocked) TitaniumSilver else accent
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        val rows = cards.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { card ->
                        IntelligenceCardItem(
                            card = card,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun IntelligenceCardItem(
    card: IntelligenceCardModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Icon(
            imageVector = card.icon,
            contentDescription = card.title,
            tint = card.accentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = card.title,
            style = MaterialTheme.typography.labelSmall,
            color = TitaniumSilver
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = card.value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TitaniumWhite
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = card.subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = TitaniumSilver.copy(alpha = 0.78f)
        )
        if (card.progress != null) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { card.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = card.accentColor,
                trackColor = GunmetalGraphite,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TelemetryLoadingCard() {
    val palette = LocalXylorynPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = palette.accent,
            trackColor = GunmetalGraphite,
            strokeWidth = 3.dp,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.loading_telemetry),
            style = MaterialTheme.typography.bodyMedium,
            color = TitaniumSilver
        )
    }
}

@Composable
private fun TelemetryErrorCard(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DarkCrimson.copy(alpha = 0.25f))
            .border(1.dp, BloodRed.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = BloodRed,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.error_telemetry_title),
            style = MaterialTheme.typography.titleMedium,
            color = TitaniumWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.error_telemetry_body),
            style = MaterialTheme.typography.bodyMedium,
            color = TitaniumSilver
        )
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = BloodRed,
                contentColor = TitaniumWhite
            ),
            shape = RoundedCornerShape(50)
        ) {
            Text(text = stringResource(R.string.retry))
        }
    }
}
