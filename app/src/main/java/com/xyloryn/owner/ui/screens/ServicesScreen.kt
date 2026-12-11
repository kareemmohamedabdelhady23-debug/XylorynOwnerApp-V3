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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.OwnerUiState
import com.xyloryn.owner.model.ServicesSubTab
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.EmeraldOptimal
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

@Composable
fun ServicesScreen(
    uiState: OwnerUiState,
    onSelectSubTab: (ServicesSubTab) -> Unit,
    onRequestConcierge: () -> Unit,
    onStageOtaDemo: () -> Unit,
    onTriggerEmergencyDemo: () -> Unit,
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
                title = stringResource(R.string.services_screen_title),
                badge = stringResource(R.string.demo_data_badge)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ServicesSubTab.entries) { subTab ->
                    val active = subTab == uiState.servicesSubTab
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

        when (uiState.servicesSubTab) {
            ServicesSubTab.MAINTENANCE -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.accentSoft.copy(alpha = 0.28f))
                            .border(1.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = null,
                            tint = TitaniumWhite,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.service_concierge_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TitaniumWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.service_concierge_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        if (uiState.conciergeRequested) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = TitaniumWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.service_booked_msg),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TitaniumWhite
                                )
                            }
                        } else {
                            Button(
                                onClick = onRequestConcierge,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = TitaniumWhite
                                ),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(text = stringResource(R.string.service_book_cta))
                            }
                        }
                    }
                }

                item {
                    ServiceInfoCard(
                        icon = Icons.Rounded.Build,
                        title = stringResource(R.string.service_maintenance_title),
                        subtitle = stringResource(R.string.service_maintenance_sub)
                    )
                }
                item {
                    ServiceInfoCard(
                        icon = Icons.Rounded.DirectionsCar,
                        title = "Rotary & Parts History (Demo)",
                        subtitle = "3-Rotor Apex Seals verified • Pirelli Trofeo RS balanced"
                    )
                }
                item {
                    ServiceInfoCard(
                        icon = Icons.Rounded.MenuBook,
                        title = stringResource(R.string.service_manual_title),
                        subtitle = stringResource(R.string.service_manual_sub)
                    )
                }
            }

            ServicesSubTab.OTA -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.ota_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TitaniumWhite
                            )
                        }
                        Text(
                            text = stringResource(R.string.ota_current_ver),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                        Text(
                            text = stringResource(R.string.ota_available_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TitaniumWhite
                        )
                        Text(
                            text = stringResource(R.string.ota_available_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )

                        if (uiState.otaUpdateStaged) {
                            Text(
                                text = stringResource(R.string.ota_up_to_date),
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldOptimal
                            )
                        } else {
                            Button(
                                onClick = onStageOtaDemo,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = TitaniumWhite
                                ),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(text = stringResource(R.string.ota_install_cta))
                            }
                        }
                    }
                }
            }

            ServicesSubTab.ASSISTANCE -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(DarkCrimson.copy(alpha = 0.34f))
                            .border(1.dp, BloodRed.copy(alpha = 0.78f), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Sos,
                                contentDescription = null,
                                tint = BloodRed,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.emergency_mode_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TitaniumWhite
                            )
                        }
                        Text(
                            text = stringResource(R.string.emergency_mode_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                        if (uiState.emergencyDispatchedDemo) {
                            Text(
                                text = stringResource(R.string.emergency_sos_sent),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TitaniumWhite
                            )
                        } else {
                            Button(
                                onClick = onTriggerEmergencyDemo,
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
                }

                item {
                    ServiceInfoCard(
                        icon = Icons.Rounded.DirectionsCar,
                        title = stringResource(R.string.service_roadside_title),
                        subtitle = stringResource(R.string.service_roadside_sub)
                    )
                }

                item {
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
                            text = stringResource(R.string.faq_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TitaniumWhite
                        )
                        Text(
                            text = "• How does Demo Mode work?\nAll telemetry, Engine Start, and remote actions are local UI simulations without a physical vehicle connection.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                        Text(
                            text = "• Recommended tire pressure?\n34 PSI front / 36 PSI rear cold for Pirelli P Zero Trofeo RS.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceInfoCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val palette = LocalXylorynPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(GunmetalGraphite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = TitaniumWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = TitaniumWhite)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TitaniumSilver)
        }
    }
}
