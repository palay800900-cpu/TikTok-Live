package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class DhammaExtendedColors(
    val stageBgTop: Color = TeakAmber,
    val stageBgMid: Color = TeakWarm,
    val stageBgBottom: Color = TeakDark,
    val matTop: Color = MatCrimsonTop,
    val matMid: Color = MatCrimsonMid,
    val matBottom: Color = MatCrimsonDeep,
    val goldRadiant: Color = GoldRadiant,
    val goldLight: Color = GoldLight,
    val goldPale: Color = GoldPale,
    val goldDark: Color = GoldDark,
    val robeLight: Color = RobeMaroonLight,
    val robeMid: Color = RobeMaroonMid,
    val robeDark: Color = RobeMaroonDark,
    val yawgiCream: Color = YawgiCream,
    val yawgiBrown: Color = YawgiBrown,
    val yawgiLongyi: Color = YawgiLongyi,
    val skinWarm: Color = SkinWarm,
    val skinShadow: Color = SkinShadow,
    val lotusPink: Color = LotusPink,
    val lotusSoft: Color = LotusSoft,
    val liveEmerald: Color = EmeraldLive,
    val liveEmeraldDeep: Color = EmeraldDeep,
    val giftRose: Color = RoseGift,
    val giftRoseDeep: Color = RoseDeep,
    val commentSky: Color = SkyComment,
    val shareViolet: Color = VioletShare,
    val teakPanel: Color = TeakMid,
    val teakDeepest: Color = TeakDeepest
)

val LocalDhammaColors = staticCompositionLocalOf { DhammaExtendedColors() }

private val DarkColorScheme = darkColorScheme(
    primary = GoldRadiant,
    onPrimary = TeakDark,
    primaryContainer = TeakAmber,
    onPrimaryContainer = GoldPale,
    secondary = EmeraldLive,
    onSecondary = TeakDeepest,
    secondaryContainer = EmeraldDeep,
    onSecondaryContainer = YawgiCream,
    tertiary = RoseGift,
    onTertiary = Color.White,
    tertiaryContainer = RoseDeep,
    onTertiaryContainer = LotusSoft,
    background = TeakDeepest,
    onBackground = YawgiCream,
    surface = TeakMid,
    onSurface = YawgiCream,
    surfaceVariant = TeakElevated,
    onSurfaceVariant = GoldPale.copy(alpha = 0.78f),
    outline = GoldRadiant.copy(alpha = 0.35f),
    outlineVariant = TeakAmber.copy(alpha = 0.45f)
)

private val LightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = Color.White,
    primaryContainer = CreamContainer,
    onPrimaryContainer = TeakInk,
    secondary = EmeraldDeep,
    onSecondary = Color.White,
    secondaryContainer = EmeraldLive.copy(alpha = 0.22f),
    onSecondaryContainer = EmeraldDeep,
    tertiary = RoseDeep,
    onTertiary = Color.White,
    tertiaryContainer = LotusSoft.copy(alpha = 0.45f),
    onTertiaryContainer = RoseDeep,
    background = CreamBackground,
    onBackground = TeakInk,
    surface = CreamSurface,
    onSurface = TeakInk,
    surfaceVariant = CreamContainer,
    onSurfaceVariant = TeakMutedInk,
    outline = GoldDark.copy(alpha = 0.35f),
    outlineVariant = GoldRadiant.copy(alpha = 0.25f)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DhammaLiveTheme(
    darkTheme: Boolean = true,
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

    CompositionLocalProvider(LocalDhammaColors provides DhammaExtendedColors()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
