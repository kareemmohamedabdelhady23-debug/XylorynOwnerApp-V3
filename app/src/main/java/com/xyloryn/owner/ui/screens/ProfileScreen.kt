package com.xyloryn.owner.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.OwnerUiState
import com.xyloryn.owner.model.XylorynThemeMode
import com.xyloryn.owner.ui.components.XylorynEmblem
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.GunmetalGraphite
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

@Composable
fun ProfileScreen(
    uiState: OwnerUiState,
    onSelectDriverProfile: (String) -> Unit,
    onSelectThemeMode: (XylorynThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSimulateLoading: () -> Unit,
    onSimulateError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            V2ScreenHeader(
                title = stringResource(R.string.profile_screen_title),
                badge = stringResource(R.string.demo_data_badge)
            )
        }

        // Digital Owner Card for KAREEM + XYLORYN SUPER EDITION SP
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1E2228),
                                palette.surface,
                                palette.accentSoft.copy(alpha = 0.42f)
                            )
                        )
                    )
                    .border(1.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.membership_card_title),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                        color = TitaniumSilver
                    )
                    XylorynEmblem(size = 32.dp, redIllumination = 0.55f)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(GunmetalGraphite)
                            .border(1.5.dp, palette.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.language == AppLanguage.ARABIC) "ك" else "K",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TitaniumWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.owner_full_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TitaniumWhite
                        )
                        Text(
                            text = stringResource(R.string.vehicle_model),
                            style = MaterialTheme.typography.labelSmall,
                            color = TitaniumWhite.copy(alpha = 0.88f)
                        )
                        Text(
                            text = stringResource(R.string.owner_tier),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TitaniumSilver
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Image(
                    painter = painterResource(id = R.drawable.xyloryn_front),
                    contentDescription = stringResource(R.string.vehicle_model),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.membership_id),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
                    )
                    Text(
                        text = stringResource(R.string.spec_vin_val),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TitaniumWhite
                    )
                }
            }
        }

        // Vehicle Ownership Timeline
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
                        style = MaterialTheme.typography.titleSmall,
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
                            Text(text = ev.title, style = MaterialTheme.typography.titleSmall, color = TitaniumWhite)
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

        // Driver Experience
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = TitaniumSilver,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.driver_profiles_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TitaniumWhite
                    )
                }

                uiState.driverProfiles.forEach { profile ->
                    val active = profile.id == uiState.activeDriverId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) palette.accentSoft.copy(alpha = 0.42f) else GunmetalGraphite.copy(alpha = 0.45f))
                            .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(14.dp))
                            .clickable { onSelectDriverProfile(profile.id) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = profile.name, style = MaterialTheme.typography.titleSmall, color = TitaniumWhite)
                            Text(
                                text = "${profile.roleLabel} • ${profile.preferredTemp}°C",
                                style = MaterialTheme.typography.labelSmall,
                                color = TitaniumSilver
                            )
                        }
                        Text(
                            text = stringResource(profile.preferredMode.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) TitaniumWhite else TitaniumSilver
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.monthly_usage_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver
                )
                V2SpecRow("Distance (Dec Demo)", "312.4 km")
                V2SpecRow("Avg Consumption", "14.2 L/100km")
            }
        }

        // Custom Themes
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = TitaniumSilver,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.theme_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TitaniumWhite
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    XylorynThemeMode.entries.forEach { mode ->
                        val active = mode == uiState.themeMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) palette.accent else GunmetalGraphite)
                                .clickable { onSelectThemeMode(mode) }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(mode.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = TitaniumWhite
                            )
                        }
                    }
                }
            }
        }

        // Language & Region (RTL)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = TitaniumSilver,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.language_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TitaniumWhite
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileOptionButton(
                        label = stringResource(R.string.language_english),
                        selected = uiState.language == AppLanguage.ENGLISH,
                        onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                        modifier = Modifier.weight(1f)
                    )
                    ProfileOptionButton(
                        label = stringResource(R.string.language_arabic),
                        selected = uiState.language == AppLanguage.ARABIC,
                        onClick = { onSelectLanguage(AppLanguage.ARABIC) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Prototype Diagnostics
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
                    text = stringResource(R.string.demo_tools_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = TitaniumWhite
                )
                OutlinedButton(
                    onClick = onSimulateLoading,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, SolidColor(palette.border)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(text = stringResource(R.string.simulate_loading), color = TitaniumWhite)
                }
                OutlinedButton(
                    onClick = onSimulateError,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, SolidColor(BloodRed.copy(alpha = 0.7f))),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(text = stringResource(R.string.simulate_error), color = BloodRed)
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.app_version_footer),
                style = MaterialTheme.typography.labelSmall,
                color = TitaniumSilver.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun ProfileOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalXylorynPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) palette.accent else GunmetalGraphite)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TitaniumWhite
        )
    }
}
