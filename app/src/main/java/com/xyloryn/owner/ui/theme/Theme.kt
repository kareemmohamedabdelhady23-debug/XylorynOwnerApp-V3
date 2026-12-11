package com.xyloryn.owner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.xyloryn.owner.model.XylorynThemeMode

data class XylorynThemePalette(
    val accent: Color,
    val accentSoft: Color,
    val surface: Color,
    val background: Color,
    val border: Color
)

val LocalXylorynPalette = staticCompositionLocalOf {
    XylorynThemePalette(
        accent = BloodRed,
        accentSoft = DarkCrimson,
        surface = CarbonBlack,
        background = ObsidianBlack,
        border = SubtleBorder
    )
}

@Composable
fun XylorynTheme(
    themeMode: XylorynThemeMode = XylorynThemeMode.OBSIDIAN,
    content: @Composable () -> Unit
) {
    val palette = when (themeMode) {
        XylorynThemeMode.OBSIDIAN -> XylorynThemePalette(
            accent = BloodRed,
            accentSoft = DarkCrimson,
            surface = CarbonBlack,
            background = ObsidianBlack,
            border = SubtleBorder
        )
        XylorynThemeMode.BLOOD_RED -> XylorynThemePalette(
            accent = Color(0xFFC4001D),
            accentSoft = Color(0xFF700018),
            surface = Color(0xFF1A1215),
            background = Color(0xFF0A0607),
            border = Color(0xFF3A1D23)
        )
        XylorynThemeMode.TITANIUM -> XylorynThemePalette(
            accent = TitaniumSilver,
            accentSoft = GunmetalGraphite,
            surface = Color(0xFF181B20),
            background = Color(0xFF090B0E),
            border = Color(0xFF333942)
        )
    }

    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = if (themeMode == XylorynThemeMode.TITANIUM) ObsidianBlack else TitaniumWhite,
        primaryContainer = palette.accentSoft,
        onPrimaryContainer = TitaniumWhite,
        secondary = TitaniumSilver,
        onSecondary = ObsidianBlack,
        secondaryContainer = GunmetalGraphite,
        onSecondaryContainer = TitaniumWhite,
        tertiary = palette.accentSoft,
        background = palette.background,
        onBackground = TitaniumWhite,
        surface = palette.surface,
        onSurface = TitaniumWhite,
        surfaceVariant = GunmetalGraphite,
        onSurfaceVariant = TitaniumSilver,
        outline = palette.border,
        error = BloodRed,
        onError = TitaniumWhite
    )

    CompositionLocalProvider(LocalXylorynPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = XylorynTypography,
            content = content
        )
    }
}
