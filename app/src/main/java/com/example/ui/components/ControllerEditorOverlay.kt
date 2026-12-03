package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.ControlElementId
import com.example.model.ControllerProfile
import com.example.model.ElementPlacement
import com.example.model.GamepadButton
import com.example.model.StickTuning
import com.example.ui.theme.LocalControllerPalette
import kotlin.math.roundToInt

@Composable
fun EditableControlSlot(
    id: ControlElementId,
    placement: ElementPlacement,
    isEditMode: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDragDeltaDp: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (!isEditMode && !placement.visible) {
        return
    }

    val palette = LocalControllerPalette.current
    val density = LocalDensity.current
    val borderColor by animateColorAsState(
        targetValue = when {
            !isEditMode -> Color.Transparent
            isSelected -> palette.profileGlow
            else -> palette.shellStroke
        },
        label = "editSlotBorder"
    )

    Box(
        modifier = modifier
            .zIndex(if (isEditMode && isSelected) 10f else 1f)
            .offset {
                with(density) {
                    IntOffset(
                        x = placement.offsetX.dp.roundToPx(),
                        y = placement.offsetY.dp.roundToPx()
                    )
                }
            }
            .graphicsLayer {
                scaleX = placement.scale
                scaleY = placement.scale
            }
            .alpha(if (isEditMode && !placement.visible) 0.35f else 1f)
            .then(
                if (isEditMode) {
                    Modifier
                        .drawBehind {
                            val stroke = Stroke(
                                width = if (isSelected) 2.2.dp.toPx() else 1.2.dp.toPx(),
                                pathEffect = if (isSelected) {
                                    null
                                } else {
                                    PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                }
                            )
                            drawRoundRect(
                                color = borderColor,
                                cornerRadius = CornerRadius(16.dp.toPx()),
                                style = stroke
                            )
                        }
                        .padding(4.dp)
                } else {
                    Modifier
                }
            )
    ) {
        content()

        // Transparent touch-capture overlay during Edit Mode so dragging moves the control
        // instead of triggering stick/button presses
        if (isEditMode) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .testTag("edit_slot_${id.name.lowercase()}")
                    .pointerInput(id) {
                        detectTapGestures(
                            onTap = { onSelect() }
                        )
                    }
                    .pointerInput(id) {
                        detectDragGestures(
                            onDragStart = { onSelect() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                with(density) {
                                    onDragDeltaDp(
                                        dragAmount.x.toDp().value,
                                        dragAmount.y.toDp().value
                                    )
                                }
                            }
                        )
                    }
            ) {
                if (isSelected) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.profileAccent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragIndicator,
                            contentDescription = "Mover ${id.labelEs}",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorToolbar(
    selectedElement: ControlElementId,
    placement: ElementPlacement,
    onScaleChange: (Float) -> Unit,
    onToggleVisible: () -> Unit,
    onOpenRemap: () -> Unit,
    onReset: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, palette.profileGlow.copy(alpha = 0.6f)),
        tonalElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedElement.labelEs,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.profileGlow
                    )
                    Text(
                        text = stringResource(R.string.edit_hint_drag),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onToggleVisible,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("editor_visibility_btn")
                ) {
                    Icon(
                        imageVector = if (placement.visible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(R.string.edit_visible_label),
                        tint = if (placement.visible) palette.profileGlow else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("editor_reset_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.edit_reset),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("editor_done_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.statusConnected,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.edit_done),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.edit_size_label)} ${(placement.scale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(102.dp)
                )
                Slider(
                    value = placement.scale,
                    onValueChange = onScaleChange,
                    valueRange = 0.65f..1.40f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_scale_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.profileGlow,
                        activeTrackColor = palette.profileAccent
                    )
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.profileContainer,
                    border = BorderStroke(1.dp, palette.profileGlow.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenRemap)
                        .testTag("editor_open_remap_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = palette.profileGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.edit_remap_buttons),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.profileGlow
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ButtonRemapDialog(
    profile: ControllerProfile,
    buttonMapping: Map<GamepadButton, GamepadButton>,
    stickTuning: StickTuning,
    onMapButton: (GamepadButton, GamepadButton) -> Unit,
    onUpdateStickTuning: (StickTuning) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalControllerPalette.current
    var editingPhysicalButton by remember { mutableStateOf<GamepadButton?>(null) }

    val remappableButtons = remember(profile) {
        buildList {
            add(GamepadButton.SOUTH)
            add(GamepadButton.EAST)
            add(GamepadButton.WEST)
            add(GamepadButton.NORTH)
            add(GamepadButton.L1)
            add(GamepadButton.R1)
            add(GamepadButton.L2)
            add(GamepadButton.R2)
            add(GamepadButton.L3)
            add(GamepadButton.R3)
            add(GamepadButton.SELECT)
            add(GamepadButton.START)
            if (profile == ControllerProfile.PLAYSTATION) {
                add(GamepadButton.TOUCHPAD)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 580.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, palette.shellStroke)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.remap_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.remap_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stick Calibration Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.shellPadSurface,
                        border = BorderStroke(1.dp, palette.shellStroke)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.stick_deadzone_label),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${(stickTuning.deadzone * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.profileGlow
                                )
                            }
                            Slider(
                                value = stickTuning.deadzone,
                                onValueChange = { onUpdateStickTuning(stickTuning.copy(deadzone = it)) },
                                valueRange = 0f..0.30f
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.stick_sensitivity_label),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${"%.1f".format(stickTuning.sensitivity)}x",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.profileGlow
                                )
                            }
                            Slider(
                                value = stickTuning.sensitivity,
                                onValueChange = { onUpdateStickTuning(stickTuning.copy(sensitivity = it)) },
                                valueRange = 0.6f..1.5f
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.stick_invert_y_label),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Switch(
                                    checked = stickTuning.invertRightY,
                                    onCheckedChange = {
                                        onUpdateStickTuning(stickTuning.copy(invertRightY = it))
                                    }
                                )
                            }
                        }
                    }

                    // Button Mapping List
                    remappableButtons.forEach { physical ->
                        val mappedTarget = buttonMapping[physical] ?: physical
                        val isRemapped = mappedTarget != physical
                        val isExpanded = editingPhysicalButton == physical

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isExpanded) palette.profileContainer else palette.shellPadSurface,
                            border = BorderStroke(
                                width = if (isExpanded || isRemapped) 1.5.dp else 1.dp,
                                color = when {
                                    isExpanded -> palette.profileGlow
                                    isRemapped -> palette.profileAccent
                                    else -> palette.shellStroke
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    editingPhysicalButton = if (isExpanded) null else physical
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = physical.displayName(profile),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = mappedTarget.displayName(profile),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isRemapped) palette.profileGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isRemapped) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }

                                if (isExpanded) {
                                    Spacer(Modifier.height(10.dp))
                                    HorizontalDivider(color = palette.shellStroke)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        remappableButtons.forEach { candidate ->
                                            val selected = mappedTarget == candidate
                                            FilterChip(
                                                selected = selected,
                                                onClick = {
                                                    onMapButton(physical, candidate)
                                                    editingPhysicalButton = null
                                                },
                                                label = {
                                                    Text(
                                                        text = candidate.displayName(profile),
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = palette.profileAccent,
                                                    selectedLabelColor = Color.White
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onResetAll) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.edit_reset))
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.profileAccent)
                    ) {
                        Text(stringResource(R.string.edit_done), color = Color.White)
                    }
                }
            }
        }
    }
}
