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
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.ControlsSubTab
import com.xyloryn.owner.model.DriveMode
import com.xyloryn.owner.model.OwnerUiState
import com.xyloryn.owner.model.QuickActionType
import com.xyloryn.owner.ui.components.QuickActionsBar
import com.xyloryn.owner.ui.theme.EmeraldOptimal
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

@Composable
fun ControlsScreen(
    uiState: OwnerUiState,
    onSelectSubTab: (ControlsSubTab) -> Unit,
    onQuickAction: (QuickActionType) -> Unit,
    onToggleWindowVent: () -> Unit,
    onSelectDriveMode: (DriveMode) -> Unit,
    onCabinTempChange: (Int) -> Unit,
    onAmbientGlowChange: (Float) -> Unit,
    onToggleSchedule: (String) -> Unit,
    onValetModeChange: (Boolean) -> Unit,
    onPrivacyModeChange: (Boolean) -> Unit,
    onToggleDigitalKey: (Boolean) -> Unit,
    onToggleMediaPlay: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            V2ScreenHeader(
                title = stringResource(R.string.controls_screen_title),
                badge = stringResource(R.string.demo_data_badge)
            )
        }

        item {
            Text(
                text = stringResource(R.string.controls_demo_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = TitaniumSilver
            )
        }

        // Sub-tabs: Remote | Climate | Security & Key | Media
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ControlsSubTab.entries) { subTab ->
                    val active = subTab == uiState.controlsSubTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) palette.accent else palette.surface)
                            .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(50))
                            .clickable { onSelectSubTab(subTab) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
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

        when (uiState.controlsSubTab) {
            ControlsSubTab.REMOTE -> {
                item {
                    QuickActionsBar(
                        status = uiState.vehicleStatus,
                        confirmation = uiState.lastConfirmation,
                        onActionClick = onQuickAction
                    )
                }

                // Drive Mode Selector
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.drive_mode_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TitaniumWhite
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DriveMode.entries.forEach { mode ->
                                val selected = mode == uiState.driveMode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) palette.accent else GunmetalGraphite)
                                        .clickable { onSelectDriveMode(mode) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(mode.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TitaniumWhite
                                    )
                                }
                            }
                        }
                    }
                }

                // Window & Trunk Status
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.window_status_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = TitaniumWhite
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(
                                    if (uiState.vehicleStatus.windowsVented) R.string.windows_vented else R.string.windows_closed
                                ) + " • " + stringResource(
                                    if (uiState.vehicleStatus.isTrunkOpen) R.string.trunk_open else R.string.trunk_closed
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TitaniumSilver
                            )
                        }
                        Button(
                            onClick = onToggleWindowVent,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GunmetalGraphite,
                                contentColor = TitaniumWhite
                            ),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(text = stringResource(R.string.toggle_vent))
                        }
                    }
                }
            }

            ControlsSubTab.CLIMATE -> {
                // Cabin Temp & Crimson Ambient Glow
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.climate_target_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = TitaniumWhite
                            )
                            Text(
                                text = "${uiState.targetCabinTemp}°C",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.accent
                            )
                        }
                        Slider(
                            value = uiState.targetCabinTemp.toFloat(),
                            onValueChange = { onCabinTempChange(it.toInt()) },
                            valueRange = 16f..26f,
                            colors = SliderDefaults.colors(
                                thumbColor = TitaniumWhite,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = GunmetalGraphite
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.ambient_glow_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = TitaniumWhite
                            )
                            Text(
                                text = "${(uiState.ambientGlowPercent * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.accent
                            )
                        }
                        Slider(
                            value = uiState.ambientGlowPercent,
                            onValueChange = onAmbientGlowChange,
                            colors = SliderDefaults.colors(
                                thumbColor = TitaniumWhite,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = GunmetalGraphite
                            )
                        )
                    }
                }

                // Climate Scheduler (N)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.climate_scheduler_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TitaniumWhite
                        )
                        uiState.climateSchedules.forEach { schedule ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${schedule.label} • ${schedule.targetTemp}°C",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TitaniumWhite
                                    )
                                    Text(
                                        text = schedule.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TitaniumSilver
                                    )
                                }
                                Switch(
                                    checked = schedule.enabled,
                                    onCheckedChange = { onToggleSchedule(schedule.id) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = TitaniumWhite,
                                        checkedTrackColor = palette.accent,
                                        uncheckedThumbColor = TitaniumSilver,
                                        uncheckedTrackColor = GunmetalGraphite
                                    )
                                )
                            }
                        }
                    }
                }
            }

            ControlsSubTab.SECURITY -> {
                // Digital Key Card (E)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.accentSoft.copy(alpha = 0.28f))
                            .border(1.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = TitaniumWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.digital_key_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TitaniumWhite
                                )
                            }
                            Switch(
                                checked = uiState.digitalKeyActive,
                                onCheckedChange = onToggleDigitalKey,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TitaniumWhite,
                                    checkedTrackColor = EmeraldOptimal,
                                    uncheckedThumbColor = TitaniumSilver,
                                    uncheckedTrackColor = GunmetalGraphite
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.digital_key_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.door_status_all_closed),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldOptimal
                        )
                    }
                }

                // Valet & Privacy Mode Toggles
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToggleRow(
                            title = stringResource(R.string.valet_mode_title),
                            subtitle = stringResource(R.string.valet_mode_sub),
                            checked = uiState.valetModeEnabled,
                            onCheckedChange = onValetModeChange
                        )
                        ToggleRow(
                            title = stringResource(R.string.privacy_mode_title),
                            subtitle = stringResource(R.string.privacy_mode_sub),
                            checked = uiState.privacyModeEnabled,
                            onCheckedChange = onPrivacyModeChange
                        )
                    }
                }

                // Access History
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.access_history_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TitaniumWhite
                        )
                        V2SpecRow("Digital Key • Tariq", "Today 07:12 (Demo)")
                        V2SpecRow("Perimeter Armed", "Yesterday 22:40 (Demo)")
                    }
                }
            }

            ControlsSubTab.MEDIA -> {
                val track = uiState.mediaTracks[uiState.currentTrackIndex]
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = TitaniumWhite
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TitaniumWhite
                                )
                                Text(
                                    text = "${track.artist} • ${track.playlist}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TitaniumSilver
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { uiState.mediaProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = palette.accent,
                            trackColor = GunmetalGraphite,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onPrevTrack) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = TitaniumWhite)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .clickable(onClick = onToggleMediaPlay),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = TitaniumWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            IconButton(onClick = onNextTrack) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = TitaniumWhite)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.media_services),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = TitaniumSilver.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalXylorynPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = TitaniumWhite)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TitaniumSilver)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TitaniumWhite,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = TitaniumSilver,
                uncheckedTrackColor = GunmetalGraphite
            )
        )
    }
}
