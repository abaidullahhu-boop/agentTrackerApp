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
    primary = DashboardPrimary,
    onPrimary = DashboardOnPrimaryContainer,
    primaryContainer = Color(0xFF0A3F35),
    onPrimaryContainer = Color(0xFF6EFBBF),
    secondary = DashboardSecondary,
    onSecondary = Color.White,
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
