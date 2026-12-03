package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothHidManager
import com.example.bluetooth.HidReportDescriptor
import com.example.data.PreferencesRepository
import com.example.model.AppScreen
import com.example.model.ControlElementId
import com.example.model.ControlMode
import com.example.model.ControllerCustomization
import com.example.model.ControllerProfile
import com.example.model.DpadDirection
import com.example.model.ElementPlacement
import com.example.model.GamepadButton
import com.example.model.GamepadState
import com.example.model.StickTuning
import com.example.model.TvBluetoothDevice
import com.example.model.TvConnectionState
import com.example.model.TvRemoteAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.hypot

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.CONNECTION,
    val controlMode: ControlMode = ControlMode.GAMEPAD,
    val profile: ControllerProfile = ControllerProfile.PLAYSTATION,
    val hapticsEnabled: Boolean = true,
    val lastTvName: String? = null,
    val btHardwareAvailable: Boolean = true,
    val btEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val isHidSupported: Boolean = true,
    val isHidRegistered: Boolean = false,
    val isScanning: Boolean = false,
    val pairedDevices: List<TvBluetoothDevice> = emptyList(),
    val discoveredDevices: List<TvBluetoothDevice> = emptyList(),
    val connectionState: TvConnectionState = TvConnectionState.Disconnected,
    val isPreviewMode: Boolean = false,
    val gamepadState: GamepadState = GamepadState(),
    val physicalPressedButtons: Set<GamepadButton> = emptySet(),
    val isEditMode: Boolean = false,
    val selectedEditElement: ControlElementId = ControlElementId.FACE_BUTTONS,
    val showRemapDialog: Boolean = false,
    val customizations: Map<Pair<ControllerProfile, Boolean>, ControllerCustomization> = emptyMap()
) {
    fun activeCustomization(isLandscape: Boolean): ControllerCustomization =
        customizations[profile to isLandscape] ?: ControllerCustomization()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val hidManager = BluetoothHidManager(application.applicationContext)
    private val prefs = PreferencesRepository(application.applicationContext)

    private val _currentScreen = MutableStateFlow(AppScreen.CONNECTION)
    private val _controlMode = MutableStateFlow(ControlMode.GAMEPAD)
    private val _isPreviewMode = MutableStateFlow(false)
    private val _gamepadState = MutableStateFlow(GamepadState())
    private val _physicalPressed = MutableStateFlow<Set<GamepadButton>>(emptySet())
    private val _isEditMode = MutableStateFlow(false)
    private val _selectedEditElement = MutableStateFlow(ControlElementId.FACE_BUTTONS)
    private val _showRemapDialog = MutableStateFlow(false)

    private var wasConnected = false
    private var mouseButtonsMask = 0
    private val pressedKeys = linkedSetOf<Int>()

    val uiState: StateFlow<MainUiState> = combine(
        combine(
            _currentScreen,
            _controlMode,
            prefs.selectedProfile,
            prefs.hapticsEnabled,
            prefs.lastTvName
        ) { screen, mode, profile, haptics, lastTv ->
            Quint(screen, mode, profile, haptics, lastTv)
        },
        combine(
            hidManager.btHardwareAvailable,
            hidManager.btEnabled,
            hidManager.hasPermissions,
            hidManager.isHidSupported,
            hidManager.isHidRegistered
        ) { hw, enabled, perm, hidSup, hidReg ->
            Quint(hw, enabled, perm, hidSup, hidReg)
        },
        combine(
            hidManager.isScanning,
            hidManager.pairedDevices,
            hidManager.discoveredDevices,
            hidManager.connectionState,
            _isPreviewMode
        ) { scanning, paired, discovered, conn, preview ->
            Quint(scanning, paired, discovered, conn, preview)
        },
        combine(
            _gamepadState,
            _physicalPressed,
            _isEditMode,
            _selectedEditElement,
            _showRemapDialog
        ) { pad, phys, editing, selEl, remapDlg ->
            Quint(pad, phys, editing, selEl, remapDlg)
        },
        prefs.allCustomizations
    ) { nav, btStatus, btDevices, inputEditor, custMap ->
        MainUiState(
            currentScreen = nav.a,
            controlMode = nav.b,
            profile = nav.c,
            hapticsEnabled = nav.d,
            lastTvName = nav.e,
            btHardwareAvailable = btStatus.a,
            btEnabled = btStatus.b,
            hasPermissions = btStatus.c,
            isHidSupported = btStatus.d,
            isHidRegistered = btStatus.e,
            isScanning = btDevices.a,
            pairedDevices = btDevices.b,
            discoveredDevices = btDevices.c,
            connectionState = btDevices.d,
            isPreviewMode = btDevices.e,
            gamepadState = inputEditor.a,
            physicalPressedButtons = inputEditor.b,
            isEditMode = inputEditor.c,
            selectedEditElement = inputEditor.d,
            showRemapDialog = inputEditor.e,
            customizations = custMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        hidManager.initialize()
        viewModelScope.launch {
            hidManager.connectionState.collect { state ->
                if (state is TvConnectionState.Connected) {
                    prefs.saveLastTv(state.device.name, state.device.address)
                    if (!wasConnected) {
                        wasConnected = true
                        _isPreviewMode.value = false
                        _currentScreen.value = AppScreen.CONTROLLER
                    }
                } else {
                    wasConnected = false
                }
            }
        }
    }

    fun requiredBluetoothPermissions(): Array<String> = hidManager.requiredPermissions()

    fun refreshBluetoothState() {
        hidManager.refreshState()
    }

    fun startScan() {
        hidManager.startScan()
    }

    fun stopScan() {
        hidManager.stopScan()
    }

    fun connectToDevice(address: String) {
        hidManager.connectToDevice(address)
    }

    fun disconnect() {
        resetGamepadInputs()
        _isEditMode.value = false
        hidManager.disconnect()
        _currentScreen.value = AppScreen.CONNECTION
    }

    fun selectProfile(profile: ControllerProfile) {
        if (profile == ControllerProfile.KEYBOARD_MOUSE) {
            _isEditMode.value = false
            _showRemapDialog.value = false
            _controlMode.value = ControlMode.GAMEPAD
            resetGamepadInputs()
        }
        viewModelScope.launch {
            prefs.setProfile(profile)
        }
    }

    fun setControlMode(mode: ControlMode) {
        _controlMode.value = mode
        if (mode == ControlMode.TV_REMOTE) {
            _isEditMode.value = false
            resetGamepadInputs()
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setHapticsEnabled(enabled)
        }
    }

    fun openControllerScreen(preview: Boolean = false) {
        _isPreviewMode.value = preview
        _currentScreen.value = AppScreen.CONTROLLER
    }

    fun navigateBackToConnection() {
        _isEditMode.value = false
        _showRemapDialog.value = false
        resetGamepadInputs()
        _currentScreen.value = AppScreen.CONNECTION
    }

    // ==============================================
    // Gamepad Input + Calibration & Mapping Engine
    // ==============================================

    fun updateLeftStick(rawX: Float, rawY: Float) {
        val tuning = currentStickTuning()
        val (nx, ny) = applyStickTuning(rawX, rawY, tuning, isRightStick = false)
        _gamepadState.update { current ->
            val next = current.copy(leftX = nx, leftY = ny)
            hidManager.sendGamepadReport(next)
            next
        }
    }

    fun updateRightStick(rawX: Float, rawY: Float) {
        val tuning = currentStickTuning()
        val (nx, ny) = applyStickTuning(rawX, rawY, tuning, isRightStick = true)
        _gamepadState.update { current ->
            val next = current.copy(rightX = nx, rightY = ny)
            hidManager.sendGamepadReport(next)
            next
        }
    }

    fun setButtonPressed(physicalButton: GamepadButton, pressed: Boolean) {
        val nextPhysical = if (pressed) {
            _physicalPressed.value + physicalButton
        } else {
            _physicalPressed.value - physicalButton
        }
        _physicalPressed.value = nextPhysical

        val mapping = currentButtonMapping()
        val resolvedButtons = nextPhysical.map { mapping[it] ?: it }.toSet()

        _gamepadState.update { current ->
            val next = current.copy(
                pressedButtons = resolvedButtons,
                leftTrigger = if (GamepadButton.L2 in resolvedButtons) 1f else 0f,
                rightTrigger = if (GamepadButton.R2 in resolvedButtons) 1f else 0f
            )
            hidManager.sendGamepadReport(next)
            next
        }
    }

    fun setDpadDirection(direction: DpadDirection) {
        _gamepadState.update { current ->
            if (current.dpad == direction) return@update current
            val next = current.copy(dpad = direction)
            hidManager.sendGamepadReport(next)
            next
        }
    }

    fun sendTvRemoteAction(action: TvRemoteAction) {
        hidManager.sendTvRemoteAction(action)
    }

    fun sendMouseMove(dx: Int, dy: Int) {
        hidManager.sendMouseReport(mouseButtonsMask, dx, dy, 0)
    }

    fun sendMouseScroll(wheel: Int) {
        hidManager.sendMouseReport(mouseButtonsMask, 0, 0, wheel)
    }

    fun setMouseButtonPressed(buttonMask: Int, pressed: Boolean) {
        mouseButtonsMask = if (pressed) {
            mouseButtonsMask or buttonMask
        } else {
            mouseButtonsMask and buttonMask.inv()
        }
        hidManager.sendMouseReport(mouseButtonsMask, 0, 0, 0)
    }

    fun sendMouseLeftClick() {
        hidManager.sendMouseClick(HidReportDescriptor.MOUSE_LEFT)
    }

    fun setKeyPressed(hidCode: Int, modifierMask: Int, pressed: Boolean) {
        if (pressed) {
            pressedKeys.add(hidCode)
        } else {
            pressedKeys.remove(hidCode)
        }
        hidManager.sendKeyboardState(
            modifierMask = if (pressedKeys.isEmpty() && !pressed) 0 else modifierMask,
            keyCodes = pressedKeys
        )
    }

    fun sendKeyTap(hidCode: Int, modifierMask: Int) {
        hidManager.sendKeyboardTap(hidCode, modifierMask)
    }

    fun resetGamepadInputs() {
        val empty = GamepadState()
        _physicalPressed.value = emptySet()
        _gamepadState.value = empty
        mouseButtonsMask = 0
        pressedKeys.clear()
        hidManager.sendGamepadReport(empty)
        hidManager.sendMouseReport(0, 0, 0, 0)
        hidManager.sendKeyboardState(0, emptyList())
    }

    // ==============================================
    // Controller Layout & Mapping Editor Actions
    // ==============================================

    fun toggleEditMode() {
        val entering = !_isEditMode.value
        _isEditMode.value = entering
        if (entering) {
            _controlMode.value = ControlMode.GAMEPAD
            resetGamepadInputs()
        } else {
            _showRemapDialog.value = false
        }
    }

    fun exitEditMode() {
        _isEditMode.value = false
        _showRemapDialog.value = false
    }

    fun selectEditElement(id: ControlElementId) {
        _selectedEditElement.value = id
    }

    fun moveElementBy(
        isLandscape: Boolean,
        id: ControlElementId,
        deltaXDp: Float,
        deltaYDp: Float
    ) {
        val profile = uiState.value.profile
        val currentMap = uiState.value.activeCustomization(isLandscape).placements.toMutableMap()
        val current = currentMap[id] ?: ElementPlacement()
        val next = current.copy(
            offsetX = (current.offsetX + deltaXDp).coerceIn(-220f, 220f),
            offsetY = (current.offsetY + deltaYDp).coerceIn(-180f, 180f)
        )
        currentMap[id] = next
        viewModelScope.launch {
            prefs.updatePlacements(profile, isLandscape, currentMap)
        }
    }

    fun setElementScale(isLandscape: Boolean, id: ControlElementId, scale: Float) {
        val profile = uiState.value.profile
        val currentMap = uiState.value.activeCustomization(isLandscape).placements.toMutableMap()
        val current = currentMap[id] ?: ElementPlacement()
        currentMap[id] = current.copy(scale = scale.coerceIn(0.65f, 1.45f))
        viewModelScope.launch {
            prefs.updatePlacements(profile, isLandscape, currentMap)
        }
    }

    fun setElementVisible(isLandscape: Boolean, id: ControlElementId, visible: Boolean) {
        val profile = uiState.value.profile
        val currentMap = uiState.value.activeCustomization(isLandscape).placements.toMutableMap()
        val current = currentMap[id] ?: ElementPlacement()
        currentMap[id] = current.copy(visible = visible)
        viewModelScope.launch {
            prefs.updatePlacements(profile, isLandscape, currentMap)
        }
    }

    fun setShowRemapDialog(show: Boolean) {
        _showRemapDialog.value = show
    }

    fun setButtonMapping(physical: GamepadButton, target: GamepadButton) {
        val profile = uiState.value.profile
        val currentMap = currentButtonMapping().toMutableMap()
        if (physical == target) {
            currentMap.remove(physical)
        } else {
            currentMap[physical] = target
        }
        viewModelScope.launch {
            prefs.updateButtonMapping(profile, currentMap)
        }
    }

    fun setStickTuning(tuning: StickTuning) {
        val profile = uiState.value.profile
        viewModelScope.launch {
            prefs.updateStickTuning(profile, tuning)
        }
    }

    fun resetCustomizations(isLandscape: Boolean) {
        val profile = uiState.value.profile
        viewModelScope.launch {
            prefs.resetAllCustomizations(profile, isLandscape)
        }
    }

    private fun currentStickTuning(): StickTuning {
        val state = uiState.value
        return (state.customizations[state.profile to true]
            ?: state.customizations[state.profile to false])?.stickTuning ?: StickTuning()
    }

    private fun currentButtonMapping(): Map<GamepadButton, GamepadButton> {
        val state = uiState.value
        return (state.customizations[state.profile to true]
            ?: state.customizations[state.profile to false])?.buttonMapping ?: emptyMap()
    }

    override fun onCleared() {
        super.onCleared()
        hidManager.release()
    }

    private data class Quint<A, B, C, D, E>(
        val a: A,
        val b: B,
        val c: C,
        val d: D,
        val e: E
    )

    companion object {
        fun applyStickTuning(
            rawX: Float,
            rawY: Float,
            tuning: StickTuning,
            isRightStick: Boolean
        ): Pair<Float, Float> {
            val mag = hypot(rawX, rawY)
            if (mag <= tuning.deadzone || mag < 0.0001f) {
                return 0f to 0f
            }
            val scaledMag = ((mag - tuning.deadzone) / (1f - tuning.deadzone).coerceAtLeast(0.05f)) *
                tuning.sensitivity
            val clampedMag = scaledMag.coerceIn(0f, 1f)
            val factor = clampedMag / mag
            val outX = (rawX * factor).coerceIn(-1f, 1f)
            val rawOutY = (rawY * factor).coerceIn(-1f, 1f)
            val outY = if (isRightStick && tuning.invertRightY) -rawOutY else rawOutY
            return outX to outY
        }
    }
}
