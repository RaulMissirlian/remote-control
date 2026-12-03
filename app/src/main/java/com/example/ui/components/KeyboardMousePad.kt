package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.bluetooth.HidReportDescriptor
import com.example.ui.theme.LocalControllerPalette
import kotlin.math.hypot

private data class KeyDef(
    val label: String,
    val shiftLabel: String = label,
    val hidCode: Int,
    val forceShift: Boolean = false,
    val weight: Float = 1f
)

@Composable
fun KeyboardMousePad(
    hapticsEnabled: Boolean,
    onMouseMove: (dx: Int, dy: Int) -> Unit,
    onMouseScroll: (wheel: Int) -> Unit,
    onMouseButtonChange: (buttonMask: Int, pressed: Boolean) -> Unit,
    onMouseLeftClick: () -> Unit,
    onKeyPressChange: (hidCode: Int, modifierMask: Int, pressed: Boolean) -> Unit,
    onKeyTap: (hidCode: Int, modifierMask: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var cursorSpeed by remember { mutableFloatStateOf(1.5f) }
    var shiftActive by remember { mutableStateOf(false) }
    var capsLock by remember { mutableStateOf(false) }
    var ctrlActive by remember { mutableStateOf(false) }
    var altActive by remember { mutableStateOf(false) }
    var winActive by remember { mutableStateOf(false) }
    var symbolsOverlay by remember { mutableStateOf(false) }
    var mousepadOnLeft by remember { mutableStateOf(false) }

    val currentModifierMask =
        (if (shiftActive || capsLock) HidReportDescriptor.MOD_LEFT_SHIFT else 0) or
            (if (ctrlActive) HidReportDescriptor.MOD_LEFT_CTRL else 0) or
            (if (altActive) HidReportDescriptor.MOD_LEFT_ALT else 0) or
            (if (winActive) HidReportDescriptor.MOD_LEFT_META else 0)

    fun handleKeyPress(code: Int, forcedShift: Boolean, pressed: Boolean) {
        val mod = currentModifierMask or (if (forcedShift) HidReportDescriptor.MOD_LEFT_SHIFT else 0)
        onKeyPressChange(code, mod, pressed)
        if (!pressed && shiftActive && !capsLock) {
            shiftActive = false
        }
    }

    fun toggleShift() {
        if (shiftActive && !capsLock) {
            capsLock = true
        } else if (capsLock) {
            capsLock = false
            shiftActive = false
        } else {
            shiftActive = true
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 520.dp
        val keyHeight = if (isLandscape) {
            ((maxHeight - 28.dp) / 6f).coerceIn(30.dp, 46.dp)
        } else {
            40.dp
        }
        val fKeyHeight = if (isLandscape) (keyHeight * 0.78f).coerceAtLeast(26.dp) else 32.dp

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val keyboardBlock: @Composable (Modifier) -> Unit = { mod ->
                    PcGamingKeyboard(
                        keyHeight = keyHeight,
                        fKeyHeight = fKeyHeight,
                        shiftActive = shiftActive || capsLock,
                        capsLock = capsLock,
                        ctrlActive = ctrlActive,
                        altActive = altActive,
                        winActive = winActive,
                        symbolsOverlay = symbolsOverlay,
                        onToggleShift = ::toggleShift,
                        onToggleCaps = { capsLock = !capsLock; shiftActive = false },
                        onToggleCtrl = { ctrlActive = !ctrlActive },
                        onToggleAlt = { altActive = !altActive },
                        onToggleWin = { winActive = !winActive },
                        onToggleSymbols = { symbolsOverlay = !symbolsOverlay },
                        hapticsEnabled = hapticsEnabled,
                        onKeyPressChange = ::handleKeyPress,
                        modifier = mod
                    )
                }

                val mousepadBlock: @Composable (Modifier) -> Unit = { mod ->
                    MousepadSection(
                        cursorSpeed = cursorSpeed,
                        onCycleSpeed = {
                            cursorSpeed = when {
                                cursorSpeed < 1.2f -> 1.5f
                                cursorSpeed < 1.9f -> 2.3f
                                else -> 1.0f
                            }
                        },
                        onSwapSides = { mousepadOnLeft = !mousepadOnLeft },
                        hapticsEnabled = hapticsEnabled,
                        onMouseMove = onMouseMove,
                        onMouseScroll = onMouseScroll,
                        onMouseButtonChange = onMouseButtonChange,
                        onMouseLeftClick = onMouseLeftClick,
                        modifier = mod
                    )
                }

                if (mousepadOnLeft) {
                    mousepadBlock(Modifier.weight(0.36f).fillMaxHeight())
                    keyboardBlock(Modifier.weight(0.64f).fillMaxHeight())
                } else {
                    keyboardBlock(Modifier.weight(0.64f).fillMaxHeight())
                    mousepadBlock(Modifier.weight(0.36f).fillMaxHeight())
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MousepadSection(
                    cursorSpeed = cursorSpeed,
                    onCycleSpeed = {
                        cursorSpeed = when {
                            cursorSpeed < 1.2f -> 1.5f
                            cursorSpeed < 1.9f -> 2.3f
                            else -> 1.0f
                        }
                    },
                    onSwapSides = { mousepadOnLeft = !mousepadOnLeft },
                    hapticsEnabled = hapticsEnabled,
                    onMouseMove = onMouseMove,
                    onMouseScroll = onMouseScroll,
                    onMouseButtonChange = onMouseButtonChange,
                    onMouseLeftClick = onMouseLeftClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                PcGamingKeyboard(
                    keyHeight = keyHeight,
                    fKeyHeight = fKeyHeight,
                    shiftActive = shiftActive || capsLock,
                    capsLock = capsLock,
                    ctrlActive = ctrlActive,
                    altActive = altActive,
                    winActive = winActive,
                    symbolsOverlay = symbolsOverlay,
                    onToggleShift = ::toggleShift,
                    onToggleCaps = { capsLock = !capsLock; shiftActive = false },
                    onToggleCtrl = { ctrlActive = !ctrlActive },
                    onToggleAlt = { altActive = !altActive },
                    onToggleWin = { winActive = !winActive },
                    onToggleSymbols = { symbolsOverlay = !symbolsOverlay },
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = ::handleKeyPress,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PcGamingKeyboard(
    keyHeight: Dp,
    fKeyHeight: Dp,
    shiftActive: Boolean,
    capsLock: Boolean,
    ctrlActive: Boolean,
    altActive: Boolean,
    winActive: Boolean,
    symbolsOverlay: Boolean,
    onToggleShift: () -> Unit,
    onToggleCaps: () -> Unit,
    onToggleCtrl: () -> Unit,
    onToggleAlt: () -> Unit,
    onToggleWin: () -> Unit,
    onToggleSymbols: () -> Unit,
    hapticsEnabled: Boolean,
    onKeyPressChange: (hidCode: Int, forcedShift: Boolean, pressed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.shellStroke)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Row 1: ESC + F1..F12 + DEL (Direct PC/Game function bar)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val fRow = listOf(
                    KeyDef("ESC", hidCode = 0x29, weight = 1.25f),
                    KeyDef("F1", hidCode = 0x3A), KeyDef("F2", hidCode = 0x3B),
                    KeyDef("F3", hidCode = 0x3C), KeyDef("F4", hidCode = 0x3D),
                    KeyDef("F5", hidCode = 0x3E), KeyDef("F6", hidCode = 0x3F),
                    KeyDef("F7", hidCode = 0x40), KeyDef("F8", hidCode = 0x41),
                    KeyDef("F9", hidCode = 0x42), KeyDef("F10", hidCode = 0x43),
                    KeyDef("F11", hidCode = 0x44), KeyDef("F12", hidCode = 0x45),
                    KeyDef("DEL", hidCode = 0x4C, weight = 1.25f)
                )
                fRow.forEach { k ->
                    HoldableKeyButton(
                        label = k.label,
                        hidCode = k.hidCode,
                        forcedShift = false,
                        height = fKeyHeight,
                        compact = true,
                        hapticsEnabled = hapticsEnabled,
                        onKeyPressChange = onKeyPressChange,
                        modifier = Modifier.weight(k.weight)
                    )
                }
            }

            // Row 2: Dedicated Numbers 1..0 ALWAYS visible right above QWERTY (+ symbols when Shift/SYM)
            val numRow = if (symbolsOverlay) {
                listOf(
                    KeyDef("!", hidCode = 0x1E, forceShift = true),
                    KeyDef("@", hidCode = 0x1F, forceShift = true),
                    KeyDef("#", hidCode = 0x20, forceShift = true),
                    KeyDef("$", hidCode = 0x21, forceShift = true),
                    KeyDef("%", hidCode = 0x22, forceShift = true),
                    KeyDef("^", hidCode = 0x23, forceShift = true),
                    KeyDef("&", hidCode = 0x24, forceShift = true),
                    KeyDef("*", hidCode = 0x25, forceShift = true),
                    KeyDef("(", hidCode = 0x26, forceShift = true),
                    KeyDef(")", hidCode = 0x27, forceShift = true),
                    KeyDef("_", hidCode = 0x2D, forceShift = true),
                    KeyDef("+", hidCode = 0x2E, forceShift = true)
                )
            } else {
                listOf(
                    KeyDef("1", "!", 0x1E), KeyDef("2", "@", 0x1F),
                    KeyDef("3", "#", 0x20), KeyDef("4", "$", 0x21),
                    KeyDef("5", "%", 0x22), KeyDef("6", "^", 0x23),
                    KeyDef("7", "&", 0x24), KeyDef("8", "*", 0x25),
                    KeyDef("9", "(", 0x26), KeyDef("0", ")", 0x27),
                    KeyDef("-", "_", 0x2D), KeyDef("=", "+", 0x2E)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                numRow.forEach { k ->
                    HoldableKeyButton(
                        label = if (shiftActive && !symbolsOverlay) k.shiftLabel else k.label,
                        hidCode = k.hidCode,
                        forcedShift = k.forceShift,
                        height = keyHeight,
                        hapticsEnabled = hapticsEnabled,
                        onKeyPressChange = onKeyPressChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                HoldableIconKeyButton(
                    icon = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Borrar",
                    hidCode = 0x2A,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(1.4f)
                )
            }

            // Row 3: TAB + Q..P + [ ] /
            val row3 = if (symbolsOverlay) {
                listOf(
                    KeyDef("[", hidCode = 0x2F), KeyDef("]", hidCode = 0x30),
                    KeyDef("{", hidCode = 0x2F, forceShift = true), KeyDef("}", hidCode = 0x30, forceShift = true),
                    KeyDef("\\", hidCode = 0x31), KeyDef("|", hidCode = 0x31, forceShift = true),
                    KeyDef(";", hidCode = 0x33), KeyDef(":", hidCode = 0x33, forceShift = true),
                    KeyDef("'", hidCode = 0x34), KeyDef("\"", hidCode = 0x34, forceShift = true)
                )
            } else {
                listOf(
                    KeyDef("Q", hidCode = 0x14), KeyDef("W", hidCode = 0x1A),
                    KeyDef("E", hidCode = 0x08), KeyDef("R", hidCode = 0x15),
                    KeyDef("T", hidCode = 0x17), KeyDef("Y", hidCode = 0x1C),
                    KeyDef("U", hidCode = 0x18), KeyDef("I", hidCode = 0x0C),
                    KeyDef("O", hidCode = 0x12), KeyDef("P", hidCode = 0x13)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                HoldableKeyButton(
                    label = "TAB",
                    hidCode = 0x2B,
                    forcedShift = false,
                    height = keyHeight,
                    compact = true,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(1.25f)
                )
                row3.forEach { k ->
                    HoldableKeyButton(
                        label = if (shiftActive || symbolsOverlay) k.label else k.label.lowercase(),
                        hidCode = k.hidCode,
                        forcedShift = k.forceShift,
                        height = keyHeight,
                        hapticsEnabled = hapticsEnabled,
                        onKeyPressChange = onKeyPressChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                HoldableKeyButton(
                    label = "/",
                    hidCode = 0x38,
                    forcedShift = false,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(0.95f)
                )
            }

            // Row 4: CAPS + A..L + Ñ + ENTER
            val row4 = listOf(
                KeyDef("A", hidCode = 0x04), KeyDef("S", hidCode = 0x16),
                KeyDef("D", hidCode = 0x07), KeyDef("F", hidCode = 0x09),
                KeyDef("G", hidCode = 0x0A), KeyDef("H", hidCode = 0x0B),
                KeyDef("J", hidCode = 0x0D), KeyDef("K", hidCode = 0x0E),
                KeyDef("L", hidCode = 0x0F), KeyDef("Ñ", hidCode = 0x33)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                SpecialActionKey(
                    label = "CAPS",
                    icon = Icons.Rounded.KeyboardCapslock,
                    active = capsLock,
                    height = keyHeight,
                    onClick = onToggleCaps,
                    modifier = Modifier.weight(1.3f)
                )
                row4.forEach { k ->
                    HoldableKeyButton(
                        label = if (shiftActive) k.label else k.label.lowercase(),
                        hidCode = k.hidCode,
                        forcedShift = false,
                        height = keyHeight,
                        hapticsEnabled = hapticsEnabled,
                        onKeyPressChange = onKeyPressChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                HoldableIconKeyButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                    contentDescription = "Enter",
                    hidCode = 0x28,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    accent = true,
                    modifier = Modifier.weight(1.55f)
                )
            }

            // Row 5: SHIFT + Z..M + , + . + ? + UP Arrow
            val row5 = listOf(
                KeyDef("Z", hidCode = 0x1D), KeyDef("X", hidCode = 0x1B),
                KeyDef("C", hidCode = 0x06), KeyDef("V", hidCode = 0x19),
                KeyDef("B", hidCode = 0x05), KeyDef("N", hidCode = 0x11),
                KeyDef("M", hidCode = 0x10)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                ToggleTextKey(
                    label = "SHIFT",
                    active = shiftActive,
                    height = keyHeight,
                    onClick = onToggleShift,
                    modifier = Modifier.weight(1.5f)
                )
                row5.forEach { k ->
                    HoldableKeyButton(
                        label = if (shiftActive) k.label else k.label.lowercase(),
                        hidCode = k.hidCode,
                        forcedShift = false,
                        height = keyHeight,
                        hapticsEnabled = hapticsEnabled,
                        onKeyPressChange = onKeyPressChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                HoldableKeyButton(
                    label = ",",
                    hidCode = 0x36,
                    forcedShift = false,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(0.9f)
                )
                HoldableKeyButton(
                    label = ".",
                    hidCode = 0x37,
                    forcedShift = false,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(0.9f)
                )
                HoldableKeyButton(
                    label = "?",
                    hidCode = 0x38,
                    forcedShift = true,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(0.9f)
                )
                HoldableIconKeyButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Flecha Arriba",
                    hidCode = 0x52,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(1.1f)
                )
            }

            // Row 6: CTRL | WIN | ALT | SPACE | SYM | LEFT | DOWN | RIGHT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                ToggleTextKey(
                    label = "CTRL",
                    active = ctrlActive,
                    height = keyHeight,
                    onClick = onToggleCtrl,
                    modifier = Modifier.weight(1.15f)
                )
                ToggleTextKey(
                    label = "WIN",
                    active = winActive,
                    height = keyHeight,
                    onClick = onToggleWin,
                    modifier = Modifier.weight(1.0f)
                )
                ToggleTextKey(
                    label = "ALT",
                    active = altActive,
                    height = keyHeight,
                    onClick = onToggleAlt,
                    modifier = Modifier.weight(1.0f)
                )
                HoldableIconKeyButton(
                    icon = Icons.Rounded.SpaceBar,
                    contentDescription = "Espacio",
                    hidCode = 0x2C,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(3.15f)
                )
                ToggleTextKey(
                    label = "SYM",
                    active = symbolsOverlay,
                    height = keyHeight,
                    onClick = onToggleSymbols,
                    modifier = Modifier.weight(1.0f)
                )
                HoldableIconKeyButton(
                    icon = Icons.Rounded.KeyboardArrowLeft,
                    contentDescription = "Flecha Izquierda",
                    hidCode = 0x50,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(1.05f)
                )
                HoldableIconKeyButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Flecha Abajo",
                    hidCode = 0x51,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(1.05f)
                )
                HoldableIconKeyButton(
                    icon = Icons.Rounded.KeyboardArrowRight,
                    contentDescription = "Flecha Derecha",
                    hidCode = 0x4F,
                    height = keyHeight,
                    hapticsEnabled = hapticsEnabled,
                    onKeyPressChange = onKeyPressChange,
                    modifier = Modifier.weight(1.05f)
                )
            }
        }
    }
}

@Composable
private fun MousepadSection(
    cursorSpeed: Float,
    onCycleSpeed: () -> Unit,
    onSwapSides: () -> Unit,
    hapticsEnabled: Boolean,
    onMouseMove: (dx: Int, dy: Int) -> Unit,
    onMouseScroll: (wheel: Int) -> Unit,
    onMouseButtonChange: (buttonMask: Int, pressed: Boolean) -> Unit,
    onMouseLeftClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    var touchPos by remember { mutableStateOf<Offset?>(null) }
    var leftBtnPressed by remember { mutableStateOf(false) }
    var middleBtnPressed by remember { mutableStateOf(false) }
    var rightBtnPressed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Trackpad + Scroll Rail
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.5.dp,
                if (touchPos != null) palette.profileGlow else palette.shellStroke
            )
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Main Touchpad Canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("mousepad_surface")
                        .pointerInput(cursorSpeed, hapticsEnabled) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                touchPos = down.position
                                var prevPos = down.position
                                var totalTravel = 0f
                                var accumX = 0f
                                var accumY = 0f

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        break
                                    }
                                    change.consume()
                                    val rawDx = change.position.x - prevPos.x
                                    val rawDy = change.position.y - prevPos.y
                                    prevPos = change.position
                                    touchPos = change.position

                                    val stepDist = hypot(rawDx, rawDy)
                                    totalTravel += stepDist

                                    val accel = if (stepDist > 18f) 1.35f else 1.0f
                                    accumX += rawDx * cursorSpeed * accel
                                    accumY += rawDy * cursorSpeed * accel

                                    val sendDx = accumX.toInt()
                                    val sendDy = accumY.toInt()
                                    if (sendDx != 0 || sendDy != 0) {
                                        accumX -= sendDx
                                        accumY -= sendDy
                                        onMouseMove(sendDx, sendDy)
                                    }
                                }

                                touchPos = null
                                if (totalTravel < 12f) {
                                    if (hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    onMouseLeftClick()
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 20.dp.toPx()
                        var x = step
                        while (x < size.width) {
                            var y = step
                            while (y < size.height) {
                                drawCircle(
                                    color = palette.shellStroke.copy(alpha = 0.35f),
                                    radius = 1.1.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                y += step
                            }
                            x += step
                        }

                        touchPos?.let { pos ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        palette.profileGlow.copy(alpha = 0.32f),
                                        Color.Transparent
                                    ),
                                    center = pos,
                                    radius = 44.dp.toPx()
                                ),
                                radius = 44.dp.toPx(),
                                center = pos
                            )
                        }
                    }

                    // Header inside touchpad: label + swap sides + speed chip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mouse,
                                contentDescription = null,
                                tint = palette.profileGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "PAD",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.profileGlow
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.shellPadSurface,
                                border = BorderStroke(1.dp, palette.shellStroke),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onSwapSides)
                                    .testTag("swap_mousepad_side_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = "Cambiar lado del mousepad",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                        .size(14.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.shellPadSurface,
                                border = BorderStroke(1.dp, palette.shellStroke),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onCycleSpeed)
                                    .testTag("mouse_speed_btn")
                            ) {
                                Text(
                                    text = "${"%.1f".format(cursorSpeed)}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.profileGlow,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (touchPos == null) {
                        Text(
                            text = stringResource(R.string.mousepad_hint),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                    }
                }

                // Vertical Scroll Strip on Right Edge
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .fillMaxHeight()
                        .background(palette.shellPadSurface.copy(alpha = 0.78f))
                        .testTag("mouse_scroll_strip")
                        .pointerInput(hapticsEnabled) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                var prevY = down.position.y
                                var accumScroll = 0f

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        break
                                    }
                                    change.consume()
                                    val dy = change.position.y - prevY
                                    prevY = change.position.y
                                    accumScroll -= dy / 22f
                                    val wheel = accumScroll.toInt()
                                    if (wheel != 0) {
                                        accumScroll -= wheel
                                        if (hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onMouseScroll(wheel)
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropUp,
                            contentDescription = "Scroll arriba",
                            tint = palette.profileGlow.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "SCR",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Scroll abajo",
                            tint = palette.profileGlow.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Physical Left, Middle & Right Mouse Click Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            HoldableMouseButton(
                label = stringResource(R.string.mouse_left_click),
                pressed = leftBtnPressed,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = {
                    leftBtnPressed = it
                    onMouseButtonChange(HidReportDescriptor.MOUSE_LEFT, it)
                },
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("mouse_left_btn")
            )
            HoldableMouseButton(
                label = "M",
                pressed = middleBtnPressed,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = {
                    middleBtnPressed = it
                    onMouseButtonChange(HidReportDescriptor.MOUSE_MIDDLE, it)
                },
                modifier = Modifier
                    .weight(0.55f)
                    .testTag("mouse_middle_btn")
            )
            HoldableMouseButton(
                label = stringResource(R.string.mouse_right_click),
                pressed = rightBtnPressed,
                hapticsEnabled = hapticsEnabled,
                onPressedChange = {
                    rightBtnPressed = it
                    onMouseButtonChange(HidReportDescriptor.MOUSE_RIGHT, it)
                },
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("mouse_right_btn")
            )
        }
    }
}

@Composable
private fun HoldableMouseButton(
    label: String,
    pressed: Boolean,
    hapticsEnabled: Boolean,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .height(40.dp)
            .pointerInput(hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
        shape = RoundedCornerShape(12.dp),
        color = if (pressed) palette.profileAccent.copy(alpha = 0.28f) else palette.shellPadSurface,
        border = BorderStroke(
            width = if (pressed) 1.8.dp else 1.dp,
            color = if (pressed) palette.profileGlow else palette.shellStroke
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (pressed) palette.profileGlow else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HoldableKeyButton(
    label: String,
    hidCode: Int,
    forcedShift: Boolean,
    height: Dp,
    hapticsEnabled: Boolean,
    onKeyPressChange: (Int, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .height(height)
            .pointerInput(hidCode, forcedShift, hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onKeyPressChange(hidCode, forcedShift, true)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                    }
                    pressed = false
                    onKeyPressChange(hidCode, forcedShift, false)
                }
            },
        shape = RoundedCornerShape(8.dp),
        color = if (pressed) palette.profileAccent.copy(alpha = 0.34f) else palette.shellPadSurface,
        border = BorderStroke(
            width = if (pressed) 1.5.dp else 1.dp,
            color = if (pressed) palette.profileGlow else palette.shellStroke
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = if (compact || label.length > 2) 10.sp else 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (pressed) palette.profileGlow else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HoldableIconKeyButton(
    icon: ImageVector,
    contentDescription: String,
    hidCode: Int,
    height: Dp,
    hapticsEnabled: Boolean,
    onKeyPressChange: (Int, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .height(height)
            .pointerInput(hidCode, hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onKeyPressChange(hidCode, false, true)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                    }
                    pressed = false
                    onKeyPressChange(hidCode, false, false)
                }
            },
        shape = RoundedCornerShape(8.dp),
        color = when {
            pressed -> palette.profileAccent.copy(alpha = 0.4f)
            accent -> palette.profileContainer
            else -> palette.shellPadHighlight
        },
        border = BorderStroke(
            width = if (pressed || accent) 1.2.dp else 1.dp,
            color = if (pressed || accent) palette.profileGlow else palette.shellStroke
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (pressed || accent) palette.profileGlow else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SpecialActionKey(
    label: String,
    icon: ImageVector,
    active: Boolean,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Surface(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (active) palette.profileAccent.copy(alpha = 0.30f) else palette.shellPadHighlight,
        border = BorderStroke(1.dp, if (active) palette.profileGlow else palette.shellStroke)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) palette.profileGlow else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ToggleTextKey(
    label: String,
    active: Boolean,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Surface(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (active) palette.profileAccent.copy(alpha = 0.32f) else palette.shellPadHighlight,
        border = BorderStroke(1.dp, if (active) palette.profileGlow else palette.shellStroke)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) palette.profileGlow else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
