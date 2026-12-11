package com.xyloryn.owner.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.AlertSeverity
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.OwnerUiState
import com.xyloryn.owner.model.QuickActionType
import com.xyloryn.owner.model.VehicleAlert
import com.xyloryn.owner.ui.components.EngineStartCard
import com.xyloryn.owner.ui.components.QuickActionsBar
import com.xyloryn.owner.ui.components.VehicleHeroShowcase
import com.xyloryn.owner.ui.components.VehicleStatusGrid
import com.xyloryn.owner.ui.components.XylorynWordmark
import com.xyloryn.owner.ui.theme.AmberNotice
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.CarbonBlack
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.SubtleBorder
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: OwnerUiState,
    onToggleEngineStart: () -> Unit,
    onQuickAction: (QuickActionType) -> Unit,
    onRefreshTelemetry: () -> Unit,
    onOpenGarage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onCloseNotifications: () -> Unit,
    onSelectAlertSeverity: (AlertSeverity?) -> Unit,
    onToggleDemoNotifications: (Boolean) -> Unit,
    onClearAlerts: () -> Unit,
    onOpenEmergency: () -> Unit,
    onCloseEmergency: () -> Unit,
    onTriggerEmergencyDemo: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    val unreadCount = uiState.alerts.count { it.isUnread }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            HomeTopSection(
                language = uiState.language,
                unreadCount = unreadCount,
                onOpenNotifications = onOpenNotifications,
                onOpenEmergency = onOpenEmergency,
                onOpenProfile = onOpenProfile,
                onToggleLanguage = onToggleLanguage
            )
        }

        item {
            VehicleHeroShowcase(
                isConnected = uiState.vehicleStatus.isConnected,
                healthPercent = uiState.vehicleStatus.healthPercent,
                lightsActive = uiState.vehicleStatus.lightsActive,
                beaconActive = uiState.vehicleStatus.beaconActive,
                onOpenGarage = onOpenGarage
            )
        }

        // V3 Engine Start Experience (3-Rotor Wankel Rotary Simulation)
        item {
            EngineStartCard(
                engineState = uiState.vehicleStatus.engineState,
                targetRpm = uiState.vehicleStatus.rpm,
                engineTempCelsius = uiState.vehicleStatus.engineTempCelsius,
                onToggleEngineStart = onToggleEngineStart
            )
        }

        item {
            QuickActionsBar(
                status = uiState.vehicleStatus,
                confirmation = uiState.lastConfirmation,
                onActionClick = onQuickAction
            )
        }

        item {
            VehicleStatusGrid(
                telemetryState = uiState.telemetryState,
                status = uiState.vehicleStatus,
                onRefresh = onRefreshTelemetry
            )
        }

        // Maintenance Reminder Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenMaintenance)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.service_maintenance_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TitaniumWhite
                    )
                    Text(
                        text = stringResource(R.string.service_maintenance_sub),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = TitaniumSilver
                    )
                }
            }
        }
    }

    if (uiState.showNotificationsSheet) {
        NotificationCenterDialog(
            alerts = uiState.alerts,
            selectedSeverity = uiState.selectedAlertSeverity,
            notificationsEnabled = uiState.demoNotificationsEnabled,
            onSelectSeverity = onSelectAlertSeverity,
            onToggleNotifications = onToggleDemoNotifications,
            onClearAll = onClearAlerts,
            onDismiss = onCloseNotifications
        )
    }

    if (uiState.showEmergencySheet) {
        EmergencyModeDialog(
            dispatchedDemo = uiState.emergencyDispatchedDemo,
            onDispatchDemo = onTriggerEmergencyDemo,
            onDismiss = onCloseEmergency
        )
    }
}

@Composable
private fun HomeTopSection(
    language: AppLanguage,
    unreadCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val palette = LocalXylorynPalette.current
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val ownerFirstName = stringResource(R.string.owner_default_name)
    val greeting = when {
        hour < 12 -> stringResource(R.string.greeting_morning, ownerFirstName)
        hour < 18 -> stringResource(R.string.greeting_afternoon, ownerFirstName)
        else -> stringResource(R.string.greeting_evening, ownerFirstName)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            XylorynWordmark(emblemSize = 28.dp, fontSize = 15.sp)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(DarkCrimson.copy(alpha = 0.45f))
                        .border(1.dp, BloodRed.copy(alpha = 0.65f), CircleShape)
                        .clickable(onClick = onOpenEmergency),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sos,
                        contentDescription = stringResource(R.string.emergency_mode_title),
                        tint = TitaniumWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.surface)
                        .border(1.dp, palette.border, RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "عربي" else "EN",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TitaniumSilver
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.surface)
                        .border(1.dp, palette.border, CircleShape)
                        .clickable(onClick = onOpenNotifications),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = stringResource(R.string.notifications_title),
                        tint = TitaniumWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 7.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(BloodRed)
                        )
                    }
                }

                // Kareem Avatar
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GunmetalGraphite)
                        .border(1.5.dp, palette.accent.copy(alpha = 0.85f), CircleShape)
                        .clickable(onClick = onOpenProfile),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == AppLanguage.ARABIC) "ك" else "K",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TitaniumWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineMedium,
            color = TitaniumWhite
        )
    }
}

@Composable
private fun NotificationCenterDialog(
    alerts: List<VehicleAlert>,
    selectedSeverity: AlertSeverity?,
    notificationsEnabled: Boolean,
    onSelectSeverity: (AlertSeverity?) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val filtered = if (selectedSeverity == null) alerts else alerts.filter { it.severity == selectedSeverity }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonBlack,
        titleContentColor = TitaniumWhite,
        textContentColor = TitaniumSilver,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.notifications_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.notifications_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver.copy(alpha = 0.7f)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.notifications_toggle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TitaniumWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TitaniumWhite,
                            checkedTrackColor = BloodRed,
                            uncheckedThumbColor = TitaniumSilver,
                            uncheckedTrackColor = GunmetalGraphite
                        )
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        val active = selectedSeverity == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) BloodRed else GunmetalGraphite)
                                .clickable { onSelectSeverity(null) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.notif_filter_all),
                                style = MaterialTheme.typography.labelSmall,
                                color = TitaniumWhite
                            )
                        }
                    }
                    items(AlertSeverity.entries) { sev ->
                        val active = sev == selectedSeverity
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) BloodRed else GunmetalGraphite)
                                .clickable { onSelectSeverity(sev) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = stringResource(sev.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = TitaniumWhite
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    Text(
                        text = stringResource(R.string.notifications_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    filtered.take(6).forEachIndexed { idx, alert ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(alert.severity.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (alert.severity) {
                                        AlertSeverity.PRIORITY -> BloodRed
                                        AlertSeverity.ADVISORY -> AmberNotice
                                        AlertSeverity.INFO -> TitaniumSilver
                                    }
                                )
                                Text(
                                    text = alert.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TitaniumSilver.copy(alpha = 0.65f)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(alert.messageRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TitaniumWhite
                            )
                        }
                        if (idx < filtered.take(6).lastIndex) {
                            HorizontalDivider(color = SubtleBorder)
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (alerts.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text(text = stringResource(R.string.clear_all), color = TitaniumSilver)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.close),
                    color = BloodRed,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun EmergencyModeDialog(
    dispatchedDemo: Boolean,
    onDispatchDemo: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonBlack,
        titleContentColor = TitaniumWhite,
        textContentColor = TitaniumSilver,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Sos,
                    contentDescription = null,
                    tint = BloodRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.emergency_mode_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.emergency_mode_sub),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${stringResource(R.string.spec_vin_label)}: ${stringResource(R.string.spec_vin_val)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TitaniumWhite
                )
                if (dispatchedDemo) {
                    Text(
                        text = stringResource(R.string.emergency_sos_sent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TitaniumWhite
                    )
                } else {
                    Button(
                        onClick = onDispatchDemo,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BloodRed,
                            contentColor = TitaniumWhite
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(R.string.emergency_call_sos))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.close), color = TitaniumSilver)
            }
        }
    )
}
