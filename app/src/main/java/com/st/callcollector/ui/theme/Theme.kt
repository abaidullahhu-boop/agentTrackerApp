package com.st.callcollector.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DashboardLightScheme = lightColorScheme(
    primary = DashboardPrimary,
    onPrimary = DashboardOnPrimary,
    primaryContainer = DashboardPrimaryContainer,
    onPrimaryContainer = DashboardOnPrimaryContainer,
    secondary = DashboardSecondary,
    onSecondary = Color.White,
    tertiary = DashboardOutline,
    onTertiary = Color.White,
    background = DashboardBackground,
    onBackground = DashboardOnSurface,
    surface = DashboardBackground,
    onSurface = DashboardOnSurface,
    surfaceVariant = DashboardSurfaceVariant,
    onSurfaceVariant = DashboardOnSurfaceVariant,
    outline = DashboardOutline,
    error = DashboardError,
    onError = Color.White
)

private val DashboardDarkScheme = darkColorScheme(
    primary = Color(0xFF4EDEA4),
    onPrimary = Color(0xFF002114),
    primaryContainer = Color(0xFF005237),
    onPrimaryContainer = Color(0xFF6EFBBF),
    background = Color(0xFF0B1724),
    onBackground = Color(0xFFEAF1FF),
    surface = Color(0xFF0B1724),
    onSurface = Color(0xFFEAF1FF)
)

@Composable
fun CallCollectorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DashboardDarkScheme
        else -> DashboardLightScheme
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}
