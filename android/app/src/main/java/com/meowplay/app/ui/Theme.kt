package com.meowplay.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.meowplay.app.model.SoundCategory

/** Strawberry Milk design tokens, ported 1:1 from the iOS MeowTheme. */
@Immutable
data class MeowPalette(
    val strawberry: Color,
    val peach: Color,
    val lavender: Color,
    val butter: Color,
    val mint: Color,
    val roseInk: Color,
    val lavenderInk: Color,
    val mintInk: Color,
    val butterInk: Color,
    val cream: Color,
    val blush: Color,
    val card: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dark: Boolean,
) {
    val accentBrush: Brush
        get() = Brush.linearGradient(listOf(strawberry, peach), start = Offset.Zero, end = Offset(600f, 600f))

    val pageBrush: Brush
        get() = Brush.verticalGradient(listOf(cream, blush))

    fun categoryColor(category: SoundCategory): Color = when (category) {
        SoundCategory.GREETING -> if (dark) Color(0xFFF7AE86) else Color(0xFFF2996B)
        SoundCategory.AFFECTION -> strawberry
        SoundCategory.ATTENTION -> if (dark) Color(0xFFF0BF5C) else Color(0xFFE0A93B)
        SoundCategory.COME_HERE -> if (dark) Color(0xFFA797F5) else Color(0xFF8E7BF0)
        SoundCategory.FOOD_TIME -> if (dark) Color(0xFFE7A47E) else Color(0xFFD98C5F)
        SoundCategory.PLAY_TIME -> if (dark) Color(0xFF6FD3BA) else Color(0xFF4FBFA4)
        SoundCategory.CALM_AND_COZY -> if (dark) Color(0xFF8EA9F2) else Color(0xFF6F8FE8)
        SoundCategory.CURIOUS_AND_SOCIAL -> if (dark) Color(0xFFBB8BE3) else Color(0xFFA56BD6)
    }
}

val LightPalette = MeowPalette(
    strawberry = Color(0xFFFF6F91),
    peach = Color(0xFFFFB088),
    lavender = Color(0xFFB49CFF),
    butter = Color(0xFFFFD66B),
    mint = Color(0xFF8BE0C9),
    roseInk = Color(0xFFD94C74),
    lavenderInk = Color(0xFF7C63D8),
    mintInk = Color(0xFF2F9B84),
    butterInk = Color(0xFFA8730C),
    cream = Color(0xFFFFF4EE),
    blush = Color(0xFFFFE9EF),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFFFD3DD),
    textPrimary = Color(0xFF3A2A33),
    textSecondary = Color(0xFF8A7680),
    dark = false,
)

val DarkPalette = MeowPalette(
    strawberry = Color(0xFFFF8FA9),
    peach = Color(0xFFFFC2A3),
    lavender = Color(0xFFC4B0FF),
    butter = Color(0xFFFFE08A),
    mint = Color(0xFF9EEBD6),
    roseInk = Color(0xFFFF8FA9),
    lavenderInk = Color(0xFFC4B0FF),
    mintInk = Color(0xFF9EEBD6),
    butterInk = Color(0xFFFFE08A),
    cream = Color(0xFF1E1622),
    blush = Color(0xFF2A1E2E),
    card = Color(0xFF2B2130),
    cardBorder = Color(0xFF4A3A50),
    textPrimary = Color(0xFFFDF3F6),
    textSecondary = Color(0xFFBFAEB6),
    dark = true,
)

val LocalMeowPalette = staticCompositionLocalOf { LightPalette }

@Composable
@ReadOnlyComposable
fun meowPalette(): MeowPalette = LocalMeowPalette.current

@Composable
fun MeowPlayTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val palette = if (dark) DarkPalette else LightPalette
    val colorScheme = if (dark) {
        darkColorScheme(
            primary = palette.strawberry,
            secondary = palette.peach,
            background = palette.cream,
            surface = palette.card,
            onSurface = palette.textPrimary,
            onBackground = palette.textPrimary,
        )
    } else {
        lightColorScheme(
            primary = palette.strawberry,
            secondary = palette.peach,
            background = palette.cream,
            surface = palette.card,
            onSurface = palette.textPrimary,
            onBackground = palette.textPrimary,
        )
    }
    CompositionLocalProvider(LocalMeowPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}

/** Cream-to-blush page canvas with two soft glows (simplified from the SwiftUI version). */
@Composable
fun MeowBackground(content: @Composable BoxScope.() -> Unit) {
    val palette = meowPalette()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.pageBrush)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(palette.strawberry.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(60f, 60f),
                        radius = 520f,
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(palette.peach.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(720f, 260f),
                        radius = 480f,
                    )
                )
        )
        content()
    }
}
