package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ControlElementId
import com.example.model.ControlMode
import com.example.model.ControllerCustomization
import com.example.model.ControllerProfile
import com.example.model.DpadDirection
import com.example.model.GamepadButton
import com.example.model.StickTuning
import com.example.model.TvConnectionState
import com.example.model.TvRemoteAction
import com.example.ui.components.AnalogThumbstick
import com.example.ui.components.ButtonRemapDialog
import com.example.ui.components.CenterSystemButtons
import com.example.ui.components.CompactProfilePill
import com.example.ui.components.EditableControlSlot
import com.example.ui.components.EditorToolbar
import com.example.ui.components.FaceButtonsCluster
import com.example.ui.components.GamepadDpad
import com.example.ui.components.KeyboardMousePad
import com.example.ui.components.LeftShoulderPair
import com.example.ui.components.QuickTvMiniBar
import com.example.ui.components.RightShoulderPair
import com.example.ui.components.TvRemotePad
import com.example.ui.theme.LocalControllerPalette
import com.example.viewmodel.MainUiState

@Composable
fun ControllerScreen(
    uiState: MainUiState,
    onBackToConnection: () -> Unit,
    onSelectProfile: (ControllerProfile) -> Unit,
    onSelectMode: (ControlMode) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onSelectEditElement: (ControlElementId) -> Unit,
    onMoveElementBy: (Boolean, ControlElementId, Float, Float) -> Unit,
    onSetElementScale: (Boolean, ControlElementId, Float) -> Unit,
    onSetElementVisible: (Boolean, ControlElementId, Boolean) -> Unit,
    onShowRemapDialog: (Boolean) -> Unit,
    onMapButton: (GamepadButton, GamepadButton) -> Unit,
    onUpdateStickTuning: (StickTuning) -> Unit,
    onResetCustomizations: (Boolean) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    onDpadChange: (DpadDirection) -> Unit,
    onTvRemoteAction: (TvRemoteAction) -> Unit,
    onMouseMove: (Int, Int) -> Unit,
    onMouseScroll: (Int) -> Unit,
    onMouseButtonChange: (Int, Boolean) -> Unit,
    onMouseLeftClick: () -> Unit,
    onKeyPressChange: (Int, Int, Boolean) -> Unit,
    onKeyTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current

    BackHandler {
        when {
            uiState.showRemapDialog -> onShowRemapDialog(false)
            uiState.isEditMode -> onExitEditMode()
            else -> onBackToConnection()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.profileGlow.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                }
        ) {
            // Top Bar: Back, Connection Status, Profile Switcher, Mode Toggle, Edit Controls, Haptics
            ControllerTopBar(
                uiState = uiState,
                onBack = onBackToConnection,
                onSelectProfile = onSelectProfile,
                onSelectMode = onSelectMode,
                onToggleEditMode = onToggleEditMode,
                onToggleHaptics = { onToggleHaptics(!uiState.hapticsEnabled) }
            )

            // Main Body: TV Remote, Keyboard+Mousepad, or Editable PlayStation/Xbox Gamepad
            if (uiState.controlMode == ControlMode.TV_REMOTE) {
                TvRemotePad(
                    hapticsEnabled = uiState.hapticsEnabled,
                    onAction = onTvRemoteAction,
                    modifier = Modifier.weight(1f)
                )
            } else if (uiState.profile == ControllerProfile.KEYBOARD_MOUSE) {
                KeyboardMousePad(
                    hapticsEnabled = uiState.hapticsEnabled,
                    onMouseMove = onMouseMove,
                    onMouseScroll = onMouseScroll,
                    onMouseButtonChange = onMouseButtonChange,
                    onMouseLeftClick = onMouseLeftClick,
                    onKeyPressChange = onKeyPressChange,
                    onKeyTap = onKeyTap,
                    modifier = Modifier.weight(1f)
                )
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    val isLandscape = maxWidth > maxHeight && maxWidth >= 520.dp
                    val customization = uiState.activeCustomization(isLandscape)

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isLandscape) {
                            LandscapeGamepadLayout(
                                uiState = uiState,
                                customization = customization,
                                onSelectEditElement = onSelectEditElement,
                                onMoveElementBy = { id, dx, dy ->
                                    onMoveElementBy(true, id, dx, dy)
                                },
                                onLeftStickMove = onLeftStickMove,
                                onRightStickMove = onRightStickMove,
                                onButtonStateChange = onButtonStateChange,
                                onDpadChange = onDpadChange,
                                onTvRemoteAction = onTvRemoteAction
                            )
                        } else {
                            PortraitGamepadLayout(
                                uiState = uiState,
                                customization = customization,
                                onSelectEditElement = onSelectEditElement,
                                onMoveElementBy = { id, dx, dy ->
                                    onMoveElementBy(false, id, dx, dy)
                                },
                                onLeftStickMove = onLeftStickMove,
                                onRightStickMove = onRightStickMove,
                                onButtonStateChange = onButtonStateChange,
                                onDpadChange = onDpadChange,
                                onTvRemoteAction = onTvRemoteAction
                            )
                        }

                        // Floating Editor Toolbar when Edit Mode is active
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.isEditMode,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp)
                        ) {
                            val selectedId = uiState.selectedEditElement
                            val selectedPlacement = customization.placementFor(selectedId)
                            EditorToolbar(
                                selectedElement = selectedId,
                                placement = selectedPlacement,
                                onScaleChange = { newScale ->
                                    onSetElementScale(isLandscape, selectedId, newScale)
                                },
                                onToggleVisible = {
                                    onSetElementVisible(isLandscape, selectedId, !selectedPlacement.visible)
                                },
                                onOpenRemap = { onShowRemapDialog(true) },
                                onReset = { onResetCustomizations(isLandscape) },
                                onDone = onExitEditMode
                            )
                        }
                    }

                    if (uiState.showRemapDialog) {
                        ButtonRemapDialog(
                            profile = uiState.profile,
                            buttonMapping = customization.buttonMapping,
                            stickTuning = customization.stickTuning,
                            onMapButton = onMapButton,
                            onUpdateStickTuning = onUpdateStickTuning,
                            onResetAll = { onResetCustomizations(isLandscape) },
                            onDismiss = { onShowRemapDialog(false) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ControllerTopBar(
    uiState: MainUiState,
    onBack: () -> Unit,
    onSelectProfile: (ControllerProfile) -> Unit,
    onSelectMode: (ControlMode) -> Unit,
    onToggleEditMode: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    val palette = LocalControllerPalette.current
    val connectedDevice = (uiState.connectionState as? TvConnectionState.Connected)?.device

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("back_to_connection_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver a conexión Bluetooth"
            )
        }

        // Connection Status Pill
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(50),
            color = if (connectedDevice != null) {
                palette.statusConnected.copy(alpha = 0.12f)
            } else {
                palette.statusWarning.copy(alpha = 0.12f)
            },
            border = BorderStroke(
                1.dp,
                if (connectedDevice != null) {
                    palette.statusConnected.copy(alpha = 0.45f)
                } else {
                    palette.statusWarning.copy(alpha = 0.45f)
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BluetoothConnected,
                    contentDescription = null,
                    tint = if (connectedDevice != null) palette.statusConnected else palette.statusWarning,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = connectedDevice?.name ?: stringResource(R.string.status_preview_mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Profile Switcher (PS / XBOX)
        CompactProfilePill(
            profile = uiState.profile,
            onToggleProfile = onSelectProfile
        )

        // Edit Controls Toggle (visible in PlayStation/Xbox Gamepad mode)
        AnimatedVisibility(
            visible = uiState.controlMode == ControlMode.GAMEPAD &&
                uiState.profile != ControllerProfile.KEYBOARD_MOUSE
        ) {
            Surface(
                shape = CircleShape,
                color = if (uiState.isEditMode) palette.profileAccent else palette.shellPadSurface,
                border = BorderStroke(
                    1.dp,
                    if (uiState.isEditMode) palette.profileGlow else palette.shellStroke
                ),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleEditMode)
                    .testTag("edit_controls_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.edit_controls),
                        tint = if (uiState.isEditMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Mode Toggle: Gamepad <-> TV Remote
        Surface(
            shape = RoundedCornerShape(50),
            color = palette.shellPadSurface,
            border = BorderStroke(1.dp, palette.shellStroke)
        ) {
            Row(modifier = Modifier.padding(2.dp)) {
                ModeToggleChip(
                    icon = Icons.Rounded.SportsEsports,
                    contentDescription = stringResource(R.string.mode_gamepad),
                    selected = uiState.controlMode == ControlMode.GAMEPAD,
                    onClick = { onSelectMode(ControlMode.GAMEPAD) },
                    modifier = Modifier.testTag("mode_gamepad_btn")
                )
                ModeToggleChip(
                    icon = Icons.Rounded.SettingsRemote,
                    contentDescription = stringResource(R.string.mode_tv_remote),
                    selected = uiState.controlMode == ControlMode.TV_REMOTE,
                    onClick = { onSelectMode(ControlMode.TV_REMOTE) },
                    modifier = Modifier.testTag("mode_tv_remote_btn")
                )
            }
        }

        // Haptics Toggle
        IconButton(
            onClick = onToggleHaptics,
            modifier = Modifier
                .size(44.dp)
                .testTag("toggle_haptics_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Vibration,
                contentDescription = stringResource(R.string.haptics_label),
                tint = if (uiState.hapticsEnabled) {
                    palette.profileGlow
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                }
            )
        }
    }
}

@Composable
private fun ModeToggleChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (selected) palette.profileAccent.copy(alpha = 0.30f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) palette.profileGlow else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun LandscapeGamepadLayout(
    uiState: MainUiState,
    customization: ControllerCustomization,
    onSelectEditElement: (ControlElementId) -> Unit,
    onMoveElementBy: (ControlElementId, Float, Float) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    onDpadChange: (DpadDirection) -> Unit,
    onTvRemoteAction: (TvRemoteAction) -> Unit
) {
    val isPlayStation = uiState.profile == ControllerProfile.PLAYSTATION

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            EditableControlSlot(
                id = ControlElementId.LEFT_SHOULDERS,
                placement = customization.placementFor(ControlElementId.LEFT_SHOULDERS),
                isEditMode = uiState.isEditMode,
                isSelected = uiState.selectedEditElement == ControlElementId.LEFT_SHOULDERS,
                onSelect = { onSelectEditElement(ControlElementId.LEFT_SHOULDERS) },
                onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.LEFT_SHOULDERS, dx, dy) }
            ) {
                LeftShoulderPair(
                    profile = uiState.profile,
                    pressedButtons = uiState.physicalPressedButtons,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onButtonStateChange = onButtonStateChange
                )
            }

            EditableControlSlot(
                id = ControlElementId.RIGHT_SHOULDERS,
                placement = customization.placementFor(ControlElementId.RIGHT_SHOULDERS),
                isEditMode = uiState.isEditMode,
                isSelected = uiState.selectedEditElement == ControlElementId.RIGHT_SHOULDERS,
                onSelect = { onSelectEditElement(ControlElementId.RIGHT_SHOULDERS) },
                onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.RIGHT_SHOULDERS, dx, dy) }
            ) {
                RightShoulderPair(
                    profile = uiState.profile,
                    pressedButtons = uiState.physicalPressedButtons,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onButtonStateChange = onButtonStateChange
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Half
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(end = 8.dp)
            ) {
                if (isPlayStation) {
                    EditableControlSlot(
                        id = ControlElementId.DPAD,
                        placement = customization.placementFor(ControlElementId.DPAD),
                        isEditMode = uiState.isEditMode,
                        isSelected = uiState.selectedEditElement == ControlElementId.DPAD,
                        onSelect = { onSelectEditElement(ControlElementId.DPAD) },
                        onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.DPAD, dx, dy) },
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        GamepadDpad(
                            direction = uiState.gamepadState.dpad,
                            profile = uiState.profile,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onDirectionChange = onDpadChange,
                            size = 116.dp
                        )
                    }

                    EditableControlSlot(
                        id = ControlElementId.LEFT_STICK,
                        placement = customization.placementFor(ControlElementId.LEFT_STICK),
                        isEditMode = uiState.isEditMode,
                        isSelected = uiState.selectedEditElement == ControlElementId.LEFT_STICK,
                        onSelect = { onSelectEditElement(ControlElementId.LEFT_STICK) },
                        onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.LEFT_STICK, dx, dy) },
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        AnalogThumbstick(
                            label = "L3",
                            x = uiState.gamepadState.leftX,
                            y = uiState.gamepadState.leftY,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onMove = onLeftStickMove,
                            size = 116.dp
                        )
                    }
                } else {
                    EditableControlSlot(
                        id = ControlElementId.LEFT_STICK,
                        placement = customization.placementFor(ControlElementId.LEFT_STICK),
                        isEditMode = uiState.isEditMode,
                        isSelected = uiState.selectedEditElement == ControlElementId.LEFT_STICK,
                        onSelect = { onSelectEditElement(ControlElementId.LEFT_STICK) },
                        onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.LEFT_STICK, dx, dy) },
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        AnalogThumbstick(
                            label = "LS",
                            x = uiState.gamepadState.leftX,
                            y = uiState.gamepadState.leftY,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onMove = onLeftStickMove,
                            size = 120.dp
                        )
                    }

                    EditableControlSlot(
                        id = ControlElementId.DPAD,
                        placement = customization.placementFor(ControlElementId.DPAD),
                        isEditMode = uiState.isEditMode,
                        isSelected = uiState.selectedEditElement == ControlElementId.DPAD,
                        onSelect = { onSelectEditElement(ControlElementId.DPAD) },
                        onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.DPAD, dx, dy) },
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        GamepadDpad(
                            direction = uiState.gamepadState.dpad,
                            profile = uiState.profile,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onDirectionChange = onDpadChange,
                            size = 110.dp
                        )
                    }
                }
            }

            // Center Console Hub + Quick TV Mini Bar
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(4.dp))
                EditableControlSlot(
                    id = ControlElementId.CENTER_BUTTONS,
                    placement = customization.placementFor(ControlElementId.CENTER_BUTTONS),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.CENTER_BUTTONS,
                    onSelect = { onSelectEditElement(ControlElementId.CENTER_BUTTONS) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.CENTER_BUTTONS, dx, dy) }
                ) {
                    CenterSystemButtons(
                        profile = uiState.profile,
                        pressedButtons = uiState.physicalPressedButtons,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onButtonStateChange = onButtonStateChange
                    )
                }

                EditableControlSlot(
                    id = ControlElementId.TV_MINI_BAR,
                    placement = customization.placementFor(ControlElementId.TV_MINI_BAR),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.TV_MINI_BAR,
                    onSelect = { onSelectEditElement(ControlElementId.TV_MINI_BAR) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.TV_MINI_BAR, dx, dy) }
                ) {
                    QuickTvMiniBar(
                        hapticsEnabled = uiState.hapticsEnabled,
                        onAction = onTvRemoteAction
                    )
                }
            }

            // Right Half
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 8.dp)
            ) {
                EditableControlSlot(
                    id = ControlElementId.FACE_BUTTONS,
                    placement = customization.placementFor(ControlElementId.FACE_BUTTONS),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.FACE_BUTTONS,
                    onSelect = { onSelectEditElement(ControlElementId.FACE_BUTTONS) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.FACE_BUTTONS, dx, dy) },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    FaceButtonsCluster(
                        profile = uiState.profile,
                        pressedButtons = uiState.physicalPressedButtons,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onButtonStateChange = onButtonStateChange,
                        clusterSize = 126.dp
                    )
                }

                EditableControlSlot(
                    id = ControlElementId.RIGHT_STICK,
                    placement = customization.placementFor(ControlElementId.RIGHT_STICK),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.RIGHT_STICK,
                    onSelect = { onSelectEditElement(ControlElementId.RIGHT_STICK) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.RIGHT_STICK, dx, dy) },
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    AnalogThumbstick(
                        label = if (isPlayStation) "R3" else "RS",
                        x = uiState.gamepadState.rightX,
                        y = uiState.gamepadState.rightY,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onMove = onRightStickMove,
                        size = 116.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun PortraitGamepadLayout(
    uiState: MainUiState,
    customization: ControllerCustomization,
    onSelectEditElement: (ControlElementId) -> Unit,
    onMoveElementBy: (ControlElementId, Float, Float) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onButtonStateChange: (GamepadButton, Boolean) -> Unit,
    onDpadChange: (DpadDirection) -> Unit,
    onTvRemoteAction: (TvRemoteAction) -> Unit
) {
    val isPlayStation = uiState.profile == ControllerProfile.PLAYSTATION

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            EditableControlSlot(
                id = ControlElementId.LEFT_SHOULDERS,
                placement = customization.placementFor(ControlElementId.LEFT_SHOULDERS),
                isEditMode = uiState.isEditMode,
                isSelected = uiState.selectedEditElement == ControlElementId.LEFT_SHOULDERS,
                onSelect = { onSelectEditElement(ControlElementId.LEFT_SHOULDERS) },
                onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.LEFT_SHOULDERS, dx, dy) }
            ) {
                LeftShoulderPair(
                    profile = uiState.profile,
                    pressedButtons = uiState.physicalPressedButtons,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onButtonStateChange = onButtonStateChange
                )
            }

            EditableControlSlot(
                id = ControlElementId.RIGHT_SHOULDERS,
                placement = customization.placementFor(ControlElementId.RIGHT_SHOULDERS),
                isEditMode = uiState.isEditMode,
                isSelected = uiState.selectedEditElement == ControlElementId.RIGHT_SHOULDERS,
                onSelect = { onSelectEditElement(ControlElementId.RIGHT_SHOULDERS) },
                onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.RIGHT_SHOULDERS, dx, dy) }
            ) {
                RightShoulderPair(
                    profile = uiState.profile,
                    pressedButtons = uiState.physicalPressedButtons,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onButtonStateChange = onButtonStateChange
                )
            }
        }

        EditableControlSlot(
            id = ControlElementId.CENTER_BUTTONS,
            placement = customization.placementFor(ControlElementId.CENTER_BUTTONS),
            isEditMode = uiState.isEditMode,
            isSelected = uiState.selectedEditElement == ControlElementId.CENTER_BUTTONS,
            onSelect = { onSelectEditElement(ControlElementId.CENTER_BUTTONS) },
            onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.CENTER_BUTTONS, dx, dy) }
        ) {
            CenterSystemButtons(
                profile = uiState.profile,
                pressedButtons = uiState.physicalPressedButtons,
                hapticsEnabled = uiState.hapticsEnabled,
                onButtonStateChange = onButtonStateChange
            )
        }

        // Primary Upper Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isPlayStation) {
                EditableControlSlot(
                    id = ControlElementId.DPAD,
                    placement = customization.placementFor(ControlElementId.DPAD),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.DPAD,
                    onSelect = { onSelectEditElement(ControlElementId.DPAD) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.DPAD, dx, dy) }
                ) {
                    GamepadDpad(
                        direction = uiState.gamepadState.dpad,
                        profile = uiState.profile,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onDirectionChange = onDpadChange,
                        size = 130.dp
                    )
                }
            } else {
                EditableControlSlot(
                    id = ControlElementId.LEFT_STICK,
                    placement = customization.placementFor(ControlElementId.LEFT_STICK),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.LEFT_STICK,
                    onSelect = { onSelectEditElement(ControlElementId.LEFT_STICK) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.LEFT_STICK, dx, dy) }
                ) {
                    AnalogThumbstick(
                        label = "LS",
                        x = uiState.gamepadState.leftX,
                        y = uiState.gamepadState.leftY,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onMove = onLeftStickMove,
                        size = 130.dp
                    )
                }
            }

            EditableControlSlot(
                id = ControlElementId.FACE_BUTTONS,
                placement = customization.placementFor(ControlElementId.FACE_BUTTONS),
                isEditMode = uiState.isEditMode,
                isSelected = uiState.selectedEditElement == ControlElementId.FACE_BUTTONS,
                onSelect = { onSelectEditElement(ControlElementId.FACE_BUTTONS) },
                onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.FACE_BUTTONS, dx, dy) }
            ) {
                FaceButtonsCluster(
                    profile = uiState.profile,
                    pressedButtons = uiState.physicalPressedButtons,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onButtonStateChange = onButtonStateChange,
                    clusterSize = 134.dp
                )
            }
        }

        // Secondary Lower Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isPlayStation) {
                EditableControlSlot(
                    id = ControlElementId.LEFT_STICK,
                    placement = customization.placementFor(ControlElementId.LEFT_STICK),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.LEFT_STICK,
                    onSelect = { onSelectEditElement(ControlElementId.LEFT_STICK) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.LEFT_STICK, dx, dy) }
                ) {
                    AnalogThumbstick(
                        label = "L3",
                        x = uiState.gamepadState.leftX,
                        y = uiState.gamepadState.leftY,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onMove = onLeftStickMove,
                        size = 124.dp
                    )
                }
            } else {
                EditableControlSlot(
                    id = ControlElementId.DPAD,
                    placement = customization.placementFor(ControlElementId.DPAD),
                    isEditMode = uiState.isEditMode,
                    isSelected = uiState.selectedEditElement == ControlElementId.DPAD,
                    onSelect = { onSelectEditElement(ControlElementId.DPAD) },
                    onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.DPAD, dx, dy) }
                ) {
                    GamepadDpad(
                        direction = uiState.gamepadState.dpad,
                        profile = uiState.profile,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onDirectionChange = onDpadChange,
                        size = 124.dp
                    )
                }
            }

            EditableControlSlot(
                id = ControlElementId.RIGHT_STICK,
                placement = customization.placementFor(ControlElementId.RIGHT_STICK),
                isEditMode = uiState.isEditMode,
                isSelected = uiState.selectedEditElement == ControlElementId.RIGHT_STICK,
                onSelect = { onSelectEditElement(ControlElementId.RIGHT_STICK) },
                onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.RIGHT_STICK, dx, dy) }
            ) {
                AnalogThumbstick(
                    label = if (isPlayStation) "R3" else "RS",
                    x = uiState.gamepadState.rightX,
                    y = uiState.gamepadState.rightY,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onMove = onRightStickMove,
                    size = 124.dp
                )
            }
        }

        EditableControlSlot(
            id = ControlElementId.TV_MINI_BAR,
            placement = customization.placementFor(ControlElementId.TV_MINI_BAR),
            isEditMode = uiState.isEditMode,
            isSelected = uiState.selectedEditElement == ControlElementId.TV_MINI_BAR,
            onSelect = { onSelectEditElement(ControlElementId.TV_MINI_BAR) },
            onDragDeltaDp = { dx, dy -> onMoveElementBy(ControlElementId.TV_MINI_BAR, dx, dy) },
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            QuickTvMiniBar(
                hapticsEnabled = uiState.hapticsEnabled,
                onAction = onTvRemoteAction
            )
        }
    }
}
