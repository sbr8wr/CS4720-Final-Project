package edu.virginia.cs4720.finalproject.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// HoosHungry Brand & Food Palette
private val NavyPrimaryLight = Color(0xFF1A365D)
private val OnNavyLight = Color(0xFFFFFFFF)
private val NavyContainerLight = Color(0xFFD6E4FF)
private val OnNavyContainerLight = Color(0xFF001A41)

private val AmberSecondaryLight = Color(0xFFC05621)
private val OnAmberLight = Color(0xFFFFFFFF)
private val AmberContainerLight = Color(0xFFFFDBCC)
private val OnAmberContainerLight = Color(0xFF360F00)

private val SageTertiaryLight = Color(0xFF2F6F4E)
private val OnSageLight = Color(0xFFFFFFFF)

private val WarmBackgroundLight = Color(0xFFFCFBF7)
private val WarmSurfaceLight = Color(0xFFFCFBF7)
private val WarmSurfaceVariantLight = Color(0xFFF1ECE1)
private val OnWarmSurfaceLight = Color(0xFF1E1B16)
private val OnWarmSurfaceVariantLight = Color(0xFF4C463E)

// Dark Scheme Colors
private val SkyPrimaryDark = Color(0xFF9EC5FF)
private val OnSkyDark = Color(0xFF002E6A)
private val SkyContainerDark = Color(0xFF004494)
private val OnSkyContainerDark = Color(0xFFD6E4FF)

private val ApricotSecondaryDark = Color(0xFFFFB596)
private val OnApricotDark = Color(0xFF561F00)
private val ApricotContainerDark = Color(0xFF7A3007)
private val OnApricotContainerDark = Color(0xFFFFDBCC)

private val MintTertiaryDark = Color(0xFF8CD5AC)
private val OnMintDark = Color(0xFF003821)

private val CharcoalBackgroundDark = Color(0xFF141311)
private val CharcoalSurfaceDark = Color(0xFF141311)
private val CharcoalSurfaceVariantDark = Color(0xFF25221E)
private val OnCharcoalSurfaceDark = Color(0xFFECE6DD)
private val OnCharcoalSurfaceVariantDark = Color(0xFFCFC6B8)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = OnNavyLight,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = OnNavyContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = OnAmberLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = SageTertiaryLight,
    onTertiary = OnSageLight,
    background = WarmBackgroundLight,
    onBackground = OnWarmSurfaceLight,
    surface = WarmSurfaceLight,
    onSurface = OnWarmSurfaceLight,
    surfaceVariant = WarmSurfaceVariantLight,
    onSurfaceVariant = OnWarmSurfaceVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyPrimaryDark,
    onPrimary = OnSkyDark,
    primaryContainer = SkyContainerDark,
    onPrimaryContainer = OnSkyContainerDark,
    secondary = ApricotSecondaryDark,
    onSecondary = OnApricotDark,
    secondaryContainer = ApricotContainerDark,
    onSecondaryContainer = OnApricotContainerDark,
    tertiary = MintTertiaryDark,
    onTertiary = OnMintDark,
    background = CharcoalBackgroundDark,
    onBackground = OnCharcoalSurfaceDark,
    surface = CharcoalSurfaceDark,
    onSurface = OnCharcoalSurfaceDark,
    surfaceVariant = CharcoalSurfaceVariantDark,
    onSurfaceVariant = OnCharcoalSurfaceVariantDark
)

@Composable
fun FinalProjectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}