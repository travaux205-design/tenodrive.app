package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.l10n.AppLocale
import com.example.core.l10n.LocalAppStrings
import com.example.core.l10n.stringsFor

private val LightColorScheme = lightColorScheme(
    primary = TenoDriveColors.Primary,
    onPrimary = Color.White,
    primaryContainer = TenoDriveColors.MintTint,
    onPrimaryContainer = TenoDriveColors.PrimaryDark,
    secondary = TenoDriveColors.Midnight,
    onSecondary = Color.White,
    secondaryContainer = TenoDriveColors.LightSurfaceVariant,
    onSecondaryContainer = TenoDriveColors.LightTextPrimary,
    background = TenoDriveColors.LightBackground,
    onBackground = TenoDriveColors.LightTextPrimary,
    surface = TenoDriveColors.LightSurface,
    onSurface = TenoDriveColors.LightTextPrimary,
    surfaceVariant = TenoDriveColors.LightSurfaceVariant,
    onSurfaceVariant = TenoDriveColors.LightTextSecondary,
    outline = TenoDriveColors.LightOutline,
    error = TenoDriveColors.Error,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = TenoDriveColors.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0C3328),
    onPrimaryContainer = Color(0xFF6EE7B7),
    secondary = Color(0xFFE2E8F0),
    onSecondary = Color(0xFF0B1117),
    secondaryContainer = TenoDriveColors.DarkSurfaceVariant,
    onSecondaryContainer = TenoDriveColors.DarkTextPrimary,
    background = TenoDriveColors.DarkBackground,
    onBackground = TenoDriveColors.DarkTextPrimary,
    surface = TenoDriveColors.DarkSurface,
    onSurface = TenoDriveColors.DarkTextPrimary,
    surfaceVariant = TenoDriveColors.DarkSurfaceVariant,
    onSurfaceVariant = TenoDriveColors.DarkTextSecondary,
    outline = TenoDriveColors.DarkOutline,
    error = TenoDriveColors.Error,
    onError = Color.White
)

private val TenoDriveShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Immutable
data class ExtendedColors(
    val isDark: Boolean,
    val subtleSurface: Color,
    val success: Color,
    val warning: Color,
    val info: Color,
    val pinkTint: Color,
    val sosBg: Color,
    val whatsappGreen: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        isDark = false,
        subtleSurface = TenoDriveColors.LightSurfaceSubtle,
        success = TenoDriveColors.Success,
        warning = TenoDriveColors.Warning,
        info = TenoDriveColors.Info,
        pinkTint = TenoDriveColors.MintTint,
        sosBg = TenoDriveColors.SosBg,
        whatsappGreen = TenoDriveColors.WhatsAppGreen
    )
}

@Composable
fun TenoDriveTheme(
    darkTheme: Boolean = false,
    locale: AppLocale = AppLocale.EN,
    content: @Composable () -> Unit
) {
    val isArabic = locale == AppLocale.AR
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = ExtendedColors(
        isDark = darkTheme,
        subtleSurface = if (darkTheme) TenoDriveColors.DarkSurfaceSubtle else TenoDriveColors.LightSurfaceSubtle,
        success = TenoDriveColors.Success,
        warning = TenoDriveColors.Warning,
        info = TenoDriveColors.Info,
        pinkTint = if (darkTheme) Color(0xFF0C3328) else TenoDriveColors.MintTint,
        sosBg = if (darkTheme) Color(0xFF3F1518) else TenoDriveColors.SosBg,
        whatsappGreen = TenoDriveColors.WhatsAppGreen
    )
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalExtendedColors provides extended,
        LocalAppStrings provides stringsFor(locale),
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = za2zo2aTypography(isArabic),
            shapes = TenoDriveShapes,
            content = content
        )
    }
}

@Composable
fun Za2zo2aTheme(
    darkTheme: Boolean = false,
    locale: AppLocale = AppLocale.EN,
    content: @Composable () -> Unit
) = TenoDriveTheme(darkTheme = darkTheme, locale = locale, content = content)
