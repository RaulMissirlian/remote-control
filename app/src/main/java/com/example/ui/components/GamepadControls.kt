package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ControllerProfile
import com.example.model.DpadDirection
import com.example.model.GamepadButton
import com.example.ui.theme.LocalControllerPalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun AnalogThumbstick(
    label: String,
    x: Float,
    y: Float,
    hapticsEnabled: Boolean,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    var isActive by remember { mutableStateOf(false) }

    val ringColor by animateColorAsState(
        targetValue = if (isActive) palette.profileGlow else palette.shellStroke,
        label = "stickRing"
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = label }
            .pointerInput(hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isActive = true
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val maxRadius = (this.size.width / 2f) * 0.66f

                    fun dispatch(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val clampedDist = dist.coerceAtMost(maxRadius)
                        val nx = if (dist > 0.001f) (dx / dist) * (clampedDist / maxRadius) else 0f
                        val ny = if (dist > 0.001f) (dy / dist) * (clampedDist / maxRadius) else 0f
                        onMove(nx, ny)
                    }

                    dispatch(down.position)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        dispatch(change.position)
                    }

                    isActive = false
                    onMove(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.minDimension / 2f - 4.dp.toPx()
            val travelR = outerR * 0.56f
            val knobR = outerR * 0.44f

            // Well shadow & metallic ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.65f), palette.shellPadSurface),
                    center = center,
                    radius = outerR
                ),
                radius = outerR,
                center = center
            )
            drawCircle(
                color = ringColor,
                radius = outerR,
                center = center,
                style = Stroke(width = if (isActive) 2.5.dp.toPx() else 1.5.dp.toPx())
            )

            // Crosshair guides
            drawLine(
                color = palette.shellStroke.copy(alpha = 0.45f),
                start = Offset(center.x - outerR * 0.65f, center.y),
                end = Offset(center.x + outerR * 0.65f, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = palette.shellStroke.copy(alpha = 0.45f),
                start = Offset(center.x, center.y - outerR * 0.65f),
                end = Offset(center.x, center.y + outerR * 0.65f),
                strokeWidth = 1.dp.toPx()
            )

            // Knob position
            val knobCenter = Offset(
                x = center.x + x * travelR,
                y = center.y + y * travelR
            )

            // Glow under active stick
            if (isActive) {
                drawCircle(
                    color = palette.profileGlow.copy(alpha = 0.25f),
                    radius = knobR * 1.25f,
                    center = knobCenter
                )
            }

            // Thumb cap
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.shellPadHighlight, palette.shellPadSurface),
                    center = knobCenter - Offset(knobR * 0.2f, knobR * 0.2f),
                    radius = knobR * 1.2f
                ),
                radius = knobR,
                center = knobCenter
            )
            drawCircle(
                color = if (isActive) palette.profileGlow else palette.shellStroke,
                radius = knobR,
                center = knobCenter,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = palette.shellStroke.copy(alpha = 0.55f),
                radius = knobR * 0.62f,
                center = knobCenter,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
        )
    }
}

@Composable
fun GamepadDpad(
    direction: DpadDirection,
    profile: ControllerProfile,
    hapticsEnabled: Boolean,
    onDirectionChange: (DpadDirection) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 126.dp
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    var lastSent by remember { mutableStateOf(DpadDirection.CENTER) }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Cruceta direccional" }
            .pointerInput(hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val deadZone = minOf(this.size.width, this.size.height) * 0.14f

                    fun updateFromPos(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val next = if (dist < deadZone) {
                            DpadDirection.CENTER
                        } else {
                            val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                            // 0 deg = Right, 90 = Down, -90 = Up, 180/-180 = Left
                            when {
                                angleDeg >= -22.5 && angleDeg < 22.5 -> DpadDirection.RIGHT
                                angleDeg >= 22.5 && angleDeg < 67.5 -> DpadDirection.DOWN_RIGHT
                                angleDeg >= 67.5 && angleDeg < 112.5 -> DpadDirection.DOWN
                                angleDeg >= 112.5 && angleDeg < 157.5 -> DpadDirection.DOWN_LEFT
                                angleDeg >= 157.5 || angleDeg < -157.5 -> DpadDirection.LEFT
                                angleDeg >= -157.5 && angleDeg < -112.5 -> DpadDirection.UP_LEFT
                                angleDeg >= -112.5 && angleDeg < -67.5 -> DpadDirection.UP
                                else -> DpadDirection.UP_RIGHT
                            }
                        }
                        if (next != lastSent) {
                            lastSent = next
                            if (next != DpadDirection.CENTER && hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onDirectionChange(next)
                        }
                    }

                    updateFromPos(down.position)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        updateFromPos(change.position)
                    }

                    lastSent = DpadDirection.CENTER
                    onDirectionChange(DpadDirection.CENTER)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = this.size.minDimension / 2f - 4.dp.toPx()

            // Outer circular dish (Xbox style) or recessed pad (PS style)
            drawCircle(
                color = if (profile == ControllerProfile.XBOX) {
                    palette.shellPadSurface
                } else {
                    palette.shellPadSurface.copy(alpha = 0.65f)
                },
                radius = radius,
                center = center
            )
            drawCircle(
                color = palette.shellStroke,
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Cross arms
            val armThick = radius * 0.56f
            val armLen = radius * 0.90f

            // Horizontal bar
            drawRoundRect(
                color = palette.shellPadHighlight,
                topLeft = Offset(center.x - armLen, center.y - armThick / 2f),
                size = androidx.compose.ui.geometry.Size(armLen * 2f, armThick),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
            )
            // Vertical bar
            drawRoundRect(
                color = palette.shellPadHighlight,
                topLeft = Offset(center.x - armThick / 2f, center.y - armLen),
                size = androidx.compose.ui.geometry.Size(armThick, armLen * 2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
            )

            // Active directional highlight
            val isUp = direction in setOf(DpadDirection.UP, DpadDirection.UP_LEFT, DpadDirection.UP_RIGHT)
            val isDown = direction in setOf(DpadDirection.DOWN, DpadDirection.DOWN_LEFT, DpadDirection.DOWN_RIGHT)
            val isLeft = direction in setOf(DpadDirection.LEFT, DpadDirection.UP_LEFT, DpadDirection.DOWN_LEFT)
            val isRight = direction in setOf(DpadDirection.RIGHT, DpadDirection.UP_RIGHT, DpadDirection.DOWN_RIGHT)

            fun drawArrow(angleDeg: Float, active: Boolean) {
                val rad = Math.toRadians(angleDeg.toDouble())
                val tipDist = radius * 0.72f
                val arrowCenter = Offset(
                    center.x + (cos(rad) * tipDist).toFloat(),
                    center.y + (sin(rad) * tipDist).toFloat()
                )
                drawCircle(
                    color = if (active) palette.profileGlow else palette.shellStroke,
                    radius = if (active) 7.dp.toPx() else 4.dp.toPx(),
                    center = arrowCenter
                )
            }

            drawArrow(-90f, isUp)
            drawArrow(90f, isDown)
            drawArrow(180f, isLeft)
            drawArrow(0f, isRight)
        }
    }
}

@Composable
fun FaceButtonsCluster(
    profile: ControllerProfile,
    pressedButtons: Set<GamepadButton>,
    hapticsEnabled: Boolean,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    clusterSize: Dp = 136.dp
) {
    val palette = LocalControllerPalette.current
    val btnSize = clusterSize * 0.36f

    Box(modifier = modifier.size(clusterSize)) {
        // NORTH: Triangle (PS) / Y (Xbox)
        FaceActionButton(
            button = GamepadButton.NORTH,
            pressed = GamepadButton.NORTH in pressedButtons,
            accentColor = if (profile == ControllerProfile.PLAYSTATION) palette.psTriangle else palette.xboxY,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.NORTH, it) },
            contentDescription = if (profile == ControllerProfile.PLAYSTATION) "Triángulo" else "Y",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(btnSize)
                .testTag("btn_north")
        ) { color ->
            if (profile == ControllerProfile.PLAYSTATION) {
                PlayStationSymbol(symbol = PsSymbol.TRIANGLE, color = color)
            } else {
                XboxLetter("Y", color)
            }
        }

        // EAST: Circle (PS) / B (Xbox)
        FaceActionButton(
            button = GamepadButton.EAST,
            pressed = GamepadButton.EAST in pressedButtons,
            accentColor = if (profile == ControllerProfile.PLAYSTATION) palette.psCircle else palette.xboxB,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.EAST, it) },
            contentDescription = if (profile == ControllerProfile.PLAYSTATION) "Círculo" else "B",
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(btnSize)
                .testTag("btn_east")
        ) { color ->
            if (profile == ControllerProfile.PLAYSTATION) {
                PlayStationSymbol(symbol = PsSymbol.CIRCLE, color = color)
            } else {
                XboxLetter("B", color)
            }
        }

        // SOUTH: Cross (PS) / A (Xbox)
        FaceActionButton(
            button = GamepadButton.SOUTH,
            pressed = GamepadButton.SOUTH in pressedButtons,
            accentColor = if (profile == ControllerProfile.PLAYSTATION) palette.psCross else palette.xboxA,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.SOUTH, it) },
            contentDescription = if (profile == ControllerProfile.PLAYSTATION) "Cruz" else "A",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(btnSize)
                .testTag("btn_south")
        ) { color ->
            if (profile == ControllerProfile.PLAYSTATION) {
                PlayStationSymbol(symbol = PsSymbol.CROSS, color = color)
            } else {
                XboxLetter("A", color)
            }
        }

        // WEST: Square (PS) / X (Xbox)
        FaceActionButton(
            button = GamepadButton.WEST,
            pressed = GamepadButton.WEST in pressedButtons,
            accentColor = if (profile == ControllerProfile.PLAYSTATION) palette.psSquare else palette.xboxX,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.WEST, it) },
            contentDescription = if (profile == ControllerProfile.PLAYSTATION) "Cuadrado" else "X",
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(btnSize)
                .testTag("btn_west")
        ) { color ->
            if (profile == ControllerProfile.PLAYSTATION) {
                PlayStationSymbol(symbol = PsSymbol.SQUARE, color = color)
            } else {
                XboxLetter("X", color)
            }
        }
    }
}

private enum class PsSymbol { TRIANGLE, CIRCLE, CROSS, SQUARE }

@Composable
private fun PlayStationSymbol(symbol: PsSymbol, color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val stroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        val pad = w * 0.16f
        when (symbol) {
            PsSymbol.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(w / 2f, pad)
                    lineTo(w - pad, h - pad)
                    lineTo(pad, h - pad)
                    close()
                }
                drawPath(path, color = color, style = stroke)
            }

            PsSymbol.CIRCLE -> {
                drawCircle(
                    color = color,
                    radius = (w / 2f) - pad,
                    style = stroke
                )
            }

            PsSymbol.CROSS -> {
                drawLine(color, Offset(pad, pad), Offset(w - pad, h - pad), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(w - pad, pad), Offset(pad, h - pad), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            PsSymbol.SQUARE -> {
                drawRect(
                    color = color,
                    topLeft = Offset(pad, pad),
                    size = androidx.compose.ui.geometry.Size(w - pad * 2f, h - pad * 2f),
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun XboxLetter(letter: String, color: Color) {
    Text(
        text = letter,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = color
    )
}

@Composable
fun FaceActionButton(
    button: GamepadButton,
    pressed: Boolean,
    accentColor: Color,
    hapticsEnabled: Boolean,
    onPressedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable (Color) -> Unit
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "btnScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (pressed) accentColor.copy(alpha = 0.28f) else palette.shellPadSurface,
        label = "btnBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (pressed) accentColor else palette.shellStroke,
        label = "btnBorder"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(if (pressed) 2.dp else 1.5.dp, borderColor, CircleShape)
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(button, hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onPressedChange(true)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                    }
                    onPressedChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content(accentColor)
    }
}

@Composable
fun HoldablePillButton(
    label: String,
    button: GamepadButton,
    pressed: Boolean,
    hapticsEnabled: Boolean,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    val activeCol = accentColor ?: palette.profileGlow
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "pillScale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .semantics { contentDescription = label }
            .pointerInput(button, hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onPressedChange(true)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                    }
                    onPressedChange(false)
                }
            },
        shape = RoundedCornerShape(14.dp),
        color = if (pressed) activeCol.copy(alpha = 0.25f) else palette.shellPadSurface,
        border = BorderStroke(
            width = if (pressed) 2.dp else 1.dp,
            color = if (pressed) activeCol else palette.shellStroke
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (pressed) activeCol else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun LeftShoulderPair(
    profile: ControllerProfile,
    pressedButtons: Set<GamepadButton>,
    hapticsEnabled: Boolean,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val leftTriggerLabel = if (profile == ControllerProfile.PLAYSTATION) "L2" else "LT"
    val leftBumperLabel = if (profile == ControllerProfile.PLAYSTATION) "L1" else "LB"

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HoldablePillButton(
            label = leftTriggerLabel,
            button = GamepadButton.L2,
            pressed = GamepadButton.L2 in pressedButtons,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.L2, it) },
            modifier = Modifier
                .width(64.dp)
                .testTag("btn_l2")
        )
        HoldablePillButton(
            label = leftBumperLabel,
            button = GamepadButton.L1,
            pressed = GamepadButton.L1 in pressedButtons,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.L1, it) },
            modifier = Modifier
                .width(64.dp)
                .testTag("btn_l1")
        )
    }
}

@Composable
fun RightShoulderPair(
    profile: ControllerProfile,
    pressedButtons: Set<GamepadButton>,
    hapticsEnabled: Boolean,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val rightBumperLabel = if (profile == ControllerProfile.PLAYSTATION) "R1" else "RB"
    val rightTriggerLabel = if (profile == ControllerProfile.PLAYSTATION) "R2" else "RT"

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HoldablePillButton(
            label = rightBumperLabel,
            button = GamepadButton.R1,
            pressed = GamepadButton.R1 in pressedButtons,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.R1, it) },
            modifier = Modifier
                .width(64.dp)
                .testTag("btn_r1")
        )
        HoldablePillButton(
            label = rightTriggerLabel,
            button = GamepadButton.R2,
            pressed = GamepadButton.R2 in pressedButtons,
            hapticsEnabled = hapticsEnabled,
            onPressedChange = { onButtonStateChange(GamepadButton.R2, it) },
            modifier = Modifier
                .width(64.dp)
                .testTag("btn_r2")
        )
    }
}

@Composable
fun ShoulderBar(
    profile: ControllerProfile,
    pressedButtons: Set<GamepadButton>,
    hapticsEnabled: Boolean,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LeftShoulderPair(
            profile = profile,
            pressedButtons = pressedButtons,
            hapticsEnabled = hapticsEnabled,
            onButtonStateChange = onButtonStateChange
        )
        RightShoulderPair(
            profile = profile,
            pressedButtons = pressedButtons,
            hapticsEnabled = hapticsEnabled,
            onButtonStateChange = onButtonStateChange
        )
    }
}

@Composable
fun CenterSystemButtons(
    profile: ControllerProfile,
    pressedButtons: Set<GamepadButton>,
    hapticsEnabled: Boolean,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val selectLabel = if (profile == ControllerProfile.PLAYSTATION) "SHARE" else "VIEW"
    val startLabel = if (profile == ControllerProfile.PLAYSTATION) "OPTIONS" else "MENU"
    val homeLabel = if (profile == ControllerProfile.PLAYSTATION) "PS" else "XBOX"

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (profile == ControllerProfile.PLAYSTATION) {
            HoldablePillButton(
                label = "TOUCHPAD",
                button = GamepadButton.TOUCHPAD,
                pressed = GamepadButton.TOUCHPAD in pressedButtons,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = { onButtonStateChange(GamepadButton.TOUCHPAD, it) },
                modifier = Modifier
                    .width(120.dp)
                    .height(48.dp)
                    .testTag("btn_touchpad")
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HoldablePillButton(
                label = selectLabel,
                button = GamepadButton.SELECT,
                pressed = GamepadButton.SELECT in pressedButtons,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = { onButtonStateChange(GamepadButton.SELECT, it) },
                modifier = Modifier.testTag("btn_select")
            )
            HoldablePillButton(
                label = homeLabel,
                button = GamepadButton.HOME,
                pressed = GamepadButton.HOME in pressedButtons,
                hapticsEnabled = hapticsEnabled,
                accentColor = palette.profileGlow,
                onPressedChange = { onButtonStateChange(GamepadButton.HOME, it) },
                modifier = Modifier.testTag("btn_home")
            )
            HoldablePillButton(
                label = startLabel,
                button = GamepadButton.START,
                pressed = GamepadButton.START in pressedButtons,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = { onButtonStateChange(GamepadButton.START, it) },
                modifier = Modifier.testTag("btn_start")
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HoldablePillButton(
                label = "L3",
                button = GamepadButton.L3,
                pressed = GamepadButton.L3 in pressedButtons,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = { onButtonStateChange(GamepadButton.L3, it) },
                modifier = Modifier
                    .width(56.dp)
                    .testTag("btn_l3")
            )
            HoldablePillButton(
                label = "R3",
                button = GamepadButton.R3,
                pressed = GamepadButton.R3 in pressedButtons,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = { onButtonStateChange(GamepadButton.R3, it) },
                modifier = Modifier
                    .width(56.dp)
                    .testTag("btn_r3")
            )
        }
    }
}
