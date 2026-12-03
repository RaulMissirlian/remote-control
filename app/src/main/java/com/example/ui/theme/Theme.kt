package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ControllerProfile

@Immutable
data class ControllerPalette(
    val profileAccent: Color,
    val profileGlow: Color,
    val profileContainer: Color,
    val shellBg: Color,
    val shellPadSurface: Color,
    val shellPadHighlight: Color,
    val shellStroke: Color,
    val statusConnected: Color,
    val statusConnecting: Color,
    val statusWarning: Color,
    val statusError: Color,
    val psTriangle: Color,
    val psCircle: Color,
    val psCross: Color,
    val psSquare: Color,
    val xboxA: Color,
    val xboxB: Color,
    val xboxX: Color,
    val xboxY: Color
)

val LocalControllerPalette = staticCompositionLocalOf {
    ControllerPalette(
        profileAccent = PlayStationBlue,
        profileGlow = PlayStationBright,
        profileContainer = PlayStationContainer,
        shellBg = ObsidianBg,
        shellPadSurface = GraphiteElevated,
        shellPadHighlight = GraphiteContainerHigh,
        shellStroke = GraphiteStroke,
        statusConnected = StatusConnected,
        statusConnecting = StatusConnecting,
        statusWarning = StatusWarning,
        statusError = StatusError,
        psTriangle = PsTriangleGreen,
        psCircle = PsCircleRed,
        psCross = PsCrossBlue,
        psSquare = PsSquarePink,
        xboxA = XboxButtonA,
        xboxB = XboxButtonB,
        xboxX = XboxButtonX,
        xboxY = XboxButtonY
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TvGamePadTheme(
    profile: ControllerProfile = ControllerProfile.PLAYSTATION,
    content: @Composable () -> Unit
) {
    val targetAccent = when (profile) {
        ControllerProfile.PLAYSTATION -> PlayStationBlue
        ControllerProfile.XBOX -> XboxGreen
        ControllerProfile.KEYBOARD_MOUSE -> KeyboardCyan
    }
    val targetGlow = when (profile) {
        ControllerProfile.PLAYSTATION -> PlayStationBright
        ControllerProfile.XBOX -> XboxBright
        ControllerProfile.KEYBOARD_MOUSE -> KeyboardBright
    }
    val targetContainer = when (profile) {
        ControllerProfile.PLAYSTATION -> PlayStationContainer
        ControllerProfile.XBOX -> XboxContainer
        ControllerProfile.KEYBOARD_MOUSE -> KeyboardContainer
    }

    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(260),
        label = "accent"
    )
    val animatedGlow by animateColorAsState(
        targetValue = targetGlow,
        animationSpec = tween(260),
        label = "glow"
    )
    val animatedContainer by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(260),
        label = "container"
    )

    val colorScheme = darkColorScheme(
        primary = animatedGlow,
        onPrimary = ObsidianDeep,
        primaryContainer = animatedContainer,
        onPrimaryContainer = TextPrimary,
        secondary = animatedAccent,
        onSecondary = TextPrimary,
        secondaryContainer = GraphiteElevated,
        onSecondaryContainer = TextPrimary,
        tertiary = StatusConnected,
        background = ObsidianBg,
        onBackground = TextPrimary,
        surface = GraphiteSurface,
        onSurface = TextPrimary,
        surfaceVariant = GraphiteElevated,
        onSurfaceVariant = TextSecondary,
        outline = GraphiteStroke,
        error = StatusError,
        onError = TextPrimary
    )

    val palette = ControllerPalette(
        profileAccent = animatedAccent,
        profileGlow = animatedGlow,
        profileContainer = animatedContainer,
        shellBg = ObsidianBg,
        shellPadSurface = GraphiteElevated,
        shellPadHighlight = GraphiteContainerHigh,
        shellStroke = GraphiteStroke,
        statusConnected = StatusConnected,
        statusConnecting = StatusConnecting,
        statusWarning = StatusWarning,
        statusError = StatusError,
        psTriangle = PsTriangleGreen,
        psCircle = PsCircleRed,
        psCross = PsCrossBlue,
        psSquare = PsSquarePink,
        xboxA = XboxButtonA,
        xboxB = XboxButtonB,
        xboxX = XboxButtonX,
        xboxY = XboxButtonY
    )

    CompositionLocalProvider(LocalControllerPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
