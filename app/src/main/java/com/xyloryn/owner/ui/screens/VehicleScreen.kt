package com.xyloryn.owner.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.OwnerUiState
import com.xyloryn.owner.model.VehicleGalleryView
import com.xyloryn.owner.model.VehicleSubTab
import com.xyloryn.owner.model.VirtualPaintFinish
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.EmeraldOptimal
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

@Composable
fun VehicleScreen(
    uiState: OwnerUiState,
    onSelectSubTab: (VehicleSubTab) -> Unit,
    onSelectView: (VehicleGalleryView) -> Unit,
    onSelectPaint: (VirtualPaintFinish) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            V2ScreenHeader(
                title = stringResource(R.string.vehicle_screen_title),
                badge = stringResource(R.string.demo_data_badge)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VehicleSubTab.entries) { subTab ->
                    val active = subTab == uiState.vehicleSubTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) palette.accent else palette.surface)
                            .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(50))
                            .clickable { onSelectSubTab(subTab) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(subTab.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = TitaniumWhite
                        )
                    }
                }
            }
        }

        when (uiState.vehicleSubTab) {
            VehicleSubTab.GARAGE -> {
                item {
                    DigitalGarageShowcase(
                        selectedView = uiState.selectedGalleryView,
                        selectedPaint = uiState.selectedPaintFinish,
                        onSelectView = onSelectView,
                        onSelectPaint = onSelectPaint
                    )
                }
                item {
                    VehicleSpecsCard()
                }
            }

            VehicleSubTab.INTELLIGENCE -> {
                item {
                    VehicleIntelligenceCard(uiState = uiState)
                }
                item {
                    PerformanceAnalyticsCard()
                }
            }

            VehicleSubTab.TRIPS_NAV -> {
                item {
                    XylorynNavigationCard(savedLocations = uiState.savedLocations)
                }
                item {
                    TripReportsCard(uiState = uiState)
                }
                item {
                    VehicleTimelineCard(uiState = uiState)
                }
            }
        }
    }
}

@Composable
private fun DigitalGarageShowcase(
    selectedView: VehicleGalleryView,
    selectedPaint: VirtualPaintFinish,
    onSelectView: (VehicleGalleryView) -> Unit,
    onSelectPaint: (VirtualPaintFinish) -> Unit
) {
    val palette = LocalXylorynPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Text(
            text = stringResource(R.string.vehicle_gallery_title),
            style = MaterialTheme.typography.titleSmall,
            color = TitaniumWhite
        )
        Text(
            text = stringResource(R.string.drag_to_rotate_hint),
            style = MaterialTheme.typography.labelSmall,
            color = TitaniumSilver.copy(alpha = 0.72f)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
        ) {
            AnimatedContent(
                targetState = selectedView,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
                label = "v3_garage_gallery"
            ) { view ->
                Image(
                    painter = painterResource(id = view.drawableRes),
                    contentDescription = stringResource(view.labelRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (selectedPaint.tintHex != 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(selectedPaint.tintHex))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(VehicleGalleryView.entries) { view ->
                val selected = view == selectedView
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.accent else GunmetalGraphite)
                        .clickable { onSelectView(view) }
                        .padding(horizontal = 13.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(view.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.paint_preview_title),
            style = MaterialTheme.typography.labelSmall,
            color = TitaniumSilver
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VirtualPaintFinish.entries.forEach { finish ->
                val active = finish == selectedPaint
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) palette.accentSoft else GunmetalGraphite)
                        .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(50))
                        .clickable { onSelectPaint(finish) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = stringResource(finish.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleSpecsCard() {
    val palette = LocalXylorynPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.vehicle_specs_title),
            style = MaterialTheme.typography.titleMedium,
            color = TitaniumWhite
        )
        V2SpecRow(stringResource(R.string.spec_vin_label), stringResource(R.string.spec_vin_val))
        HorizontalDivider(color = palette.border)
        V2SpecRow(stringResource(R.string.spec_power_label), stringResource(R.string.spec_power_val))
        HorizontalDivider(color = palette.border)
        V2SpecRow(stringResource(R.string.spec_output_label), stringResource(R.string.spec_output_val))
        HorizontalDivider(color = palette.border)
        V2SpecRow(stringResource(R.string.spec_transmission_label), stringResource(R.string.spec_transmission_val))
        HorizontalDivider(color = palette.border)
        V2SpecRow(stringResource(R.string.spec_odometer_label), stringResource(R.string.spec_odometer_val))
    }
}

@Composable
private fun VehicleIntelligenceCard(uiState: OwnerUiState) {
    val palette = LocalXylorynPalette.current
    val s = uiState.vehicleStatus
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.health_summary_label),
                style = MaterialTheme.typography.titleMedium,
                color = TitaniumWhite
            )
            Text(
                text = "${s.healthPercent}% • ${stringResource(R.string.health_summary_val)}",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldOptimal
            )
        }
        HorizontalDivider(color = palette.border)
        V2SpecRow(stringResource(R.string.status_engine), "${stringResource(s.engineState.labelRes)} • ${s.rpm} RPM")
        V2SpecRow(stringResource(R.string.status_engine_temp), "${s.engineTempCelsius}°C")
        V2SpecRow(stringResource(R.string.status_gearbox), stringResource(R.string.status_gearbox_val))
        V2SpecRow(stringResource(R.string.status_cooling), "${s.coolingTempCelsius}°C • ${stringResource(R.string.status_cooling_val)}")
        V2SpecRow(stringResource(R.string.status_fuel), "${s.fuelPercent}% • 490 km")
        V2SpecRow(stringResource(R.string.status_battery), "${s.batteryPercent}% • 12.8V")
        V2SpecRow(stringResource(R.string.status_tires), "FL ${s.tireFrontPsi} • FR ${s.tireFrontPsi} • RL ${s.tireRearPsi} • RR ${s.tireRearPsi} PSI")
        V2SpecRow(stringResource(R.string.status_maintenance), stringResource(R.string.status_maintenance_val))
    }
}

@Composable
private fun PerformanceAnalyticsCard() {
    val palette = LocalXylorynPalette.current
    val fuelPoints = listOf(15.2f, 14.6f, 14.1f, 14.4f, 13.8f, 13.5f, 14.2f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.analytics_title),
            style = MaterialTheme.typography.titleMedium,
            color = TitaniumWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.analytics_fuel_trend),
            style = MaterialTheme.typography.bodyMedium,
            color = TitaniumSilver
        )
        Spacer(modifier = Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = w / (fuelPoints.size - 1)
            val minV = 12f
            val maxV = 16f

            val path = Path()
            fuelPoints.forEachIndexed { idx, v ->
                val x = idx * stepX
                val norm = (v - minV) / (maxV - minV)
                val y = h - (norm * (h * 0.78f) + h * 0.10f)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            drawPath(
                path = path,
                color = palette.accent,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )
            fuelPoints.forEachIndexed { idx, v ->
                val x = idx * stepX
                val norm = (v - minV) / (maxV - minV)
                val y = h - (norm * (h * 0.78f) + h * 0.10f)
                drawCircle(color = TitaniumWhite, radius = 6f, center = Offset(x, y))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.analytics_health_trend),
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldOptimal
        )
    }
}

@Composable
private fun XylorynNavigationCard(savedLocations: List<String>) {
    val palette = LocalXylorynPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Navigation,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.nav_map_title),
                style = MaterialTheme.typography.titleMedium,
                color = TitaniumWhite
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0C0F))
        ) {
            val w = size.width
            val h = size.height
            for (i in 1..4) {
                drawLine(
                    color = TitaniumSilver.copy(alpha = 0.08f),
                    start = Offset(0f, h * i / 5f),
                    end = Offset(w, h * i / 5f),
                    strokeWidth = 1f
                )
            }
            val route = Path().apply {
                moveTo(w * 0.12f, h * 0.75f)
                cubicTo(w * 0.35f, h * 0.75f, w * 0.45f, h * 0.25f, w * 0.86f, h * 0.30f)
            }
            drawPath(
                path = route,
                brush = Brush.horizontalGradient(listOf(TitaniumSilver, BloodRed)),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            drawCircle(color = TitaniumWhite, radius = 9f, center = Offset(w * 0.12f, h * 0.75f))
            drawCircle(color = BloodRed, radius = 10f, center = Offset(w * 0.86f, h * 0.30f))
        }

        Text(
            text = stringResource(R.string.nav_saved_places),
            style = MaterialTheme.typography.labelSmall,
            color = TitaniumSilver
        )
        savedLocations.forEach { place ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Place,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = place,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TitaniumWhite
                )
            }
        }
    }
}

@Composable
private fun TripReportsCard(uiState: OwnerUiState) {
    val palette = LocalXylorynPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.trip_reports_title),
            style = MaterialTheme.typography.titleMedium,
            color = TitaniumWhite
        )
        uiState.tripReports.forEachIndexed { idx, trip ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = trip.routeName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TitaniumWhite
                    )
                    Text(
                        text = "${trip.distanceKm} km • ${trip.durationMin} min • ${trip.avgConsumption} L/100km",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = TitaniumSilver
                    )
                }
                Text(
                    text = trip.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver.copy(alpha = 0.7f)
                )
            }
            if (idx < uiState.tripReports.lastIndex) {
                HorizontalDivider(color = palette.border)
            }
        }
    }
}

@Composable
private fun VehicleTimelineCard(uiState: OwnerUiState) {
    val palette = LocalXylorynPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Timeline,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.timeline_title),
                style = MaterialTheme.typography.titleMedium,
                color = TitaniumWhite
            )
        }
        uiState.timelineEvents.forEach { ev ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (ev.isHighlight) palette.accent else TitaniumSilver)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ev.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TitaniumWhite
                    )
                    Text(
                        text = ev.detail,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = TitaniumSilver
                    )
                }
                Text(
                    text = ev.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver.copy(alpha = 0.68f)
                )
            }
        }
    }
}

@Composable
internal fun V2ScreenHeader(title: String, badge: String) {
    val palette = LocalXylorynPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TitaniumWhite
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(GunmetalGraphite)
                .border(1.dp, palette.border, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = TitaniumSilver
            )
        }
    }
}

@Composable
internal fun V2SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TitaniumSilver
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TitaniumWhite
        )
    }
}
