package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TaivinaDarkColorScheme = darkColorScheme(
    primary = WhatsAppGreen,
    onPrimary = WhatsAppDarkText,
    primaryContainer = EmeraldCardElevated,
    onPrimaryContainer = MintTextPrimary,
    secondary = GoldAccent,
    onSecondary = WhatsAppDarkText,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldSoft,
    tertiary = MintTextSecondary,
    onTertiary = EmeraldDeep,
    background = EmeraldDeep,
    onBackground = MintTextPrimary,
    surface = EmeraldNight,
    onSurface = MintTextPrimary,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = MintTextSecondary,
    outline = EmeraldBorder,
    error = ErrorCoral,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFDADA),
)

private val TaivinaLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = LightOnSurface,
    secondary = GoldAccent,
    onSecondary = WhatsAppDarkText,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = WhatsAppGreen,
    onTertiary = WhatsAppDarkText,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun TaivinaMikekaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TaivinaDarkColorScheme else TaivinaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
