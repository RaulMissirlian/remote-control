package com.example.model

enum class ControllerProfile {
    PLAYSTATION,
    XBOX,
    KEYBOARD_MOUSE
}

enum class ControlMode {
    GAMEPAD,
    TV_REMOTE
}

enum class AppScreen {
    CONNECTION,
    CONTROLLER
}

enum class DpadDirection(val hatValue: Int) {
    CENTER(8),
    UP(0),
    UP_RIGHT(1),
    RIGHT(2),
    DOWN_RIGHT(3),
    DOWN(4),
    DOWN_LEFT(5),
    LEFT(6),
    UP_LEFT(7)
}

enum class GamepadButton(val bitIndex: Int) {
    SOUTH(0),   // PlayStation Cross (✕) / Xbox A
    EAST(1),    // PlayStation Circle (○) / Xbox B
    WEST(3),    // PlayStation Square (□) / Xbox X
    NORTH(4),   // PlayStation Triangle (△) / Xbox Y
    L1(6),      // PlayStation L1 / Xbox LB
    R1(7),      // PlayStation R1 / Xbox RB
    L2(8),      // PlayStation L2 / Xbox LT
    R2(9),      // PlayStation R2 / Xbox RT
    SELECT(10), // PlayStation Create / Xbox View
    START(11),  // PlayStation Options / Xbox Menu
    HOME(12),   // PlayStation PS / Xbox Nexus
    L3(13),     // Left Stick Click
    R3(14),     // Right Stick Click
    TOUCHPAD(15);

    fun displayName(profile: ControllerProfile): String = when (this) {
        SOUTH -> if (profile == ControllerProfile.PLAYSTATION) "Cruz (✕)" else "Botón A"
        EAST -> if (profile == ControllerProfile.PLAYSTATION) "Círculo (○)" else "Botón B"
        WEST -> if (profile == ControllerProfile.PLAYSTATION) "Cuadrado (□)" else "Botón X"
        NORTH -> if (profile == ControllerProfile.PLAYSTATION) "Triángulo (△)" else "Botón Y"
        L1 -> if (profile == ControllerProfile.PLAYSTATION) "L1" else "LB"
        R1 -> if (profile == ControllerProfile.PLAYSTATION) "R1" else "RB"
        L2 -> if (profile == ControllerProfile.PLAYSTATION) "L2" else "LT"
        R2 -> if (profile == ControllerProfile.PLAYSTATION) "R2" else "RT"
        SELECT -> if (profile == ControllerProfile.PLAYSTATION) "Share / Create" else "View"
        START -> if (profile == ControllerProfile.PLAYSTATION) "Options" else "Menu"
        HOME -> if (profile == ControllerProfile.PLAYSTATION) "Botón PS" else "Botón Xbox"
        L3 -> "L3 (Click Izq)"
        R3 -> "R3 (Click Der)"
        TOUCHPAD -> "Touchpad"
    }
}

enum class ControlElementId(val labelEs: String) {
    LEFT_STICK("Stick Izquierdo"),
    RIGHT_STICK("Stick Derecho"),
    DPAD("Cruceta (D-Pad)"),
    FACE_BUTTONS("Botones de Acción"),
    LEFT_SHOULDERS("Gatillos Izq."),
    RIGHT_SHOULDERS("Gatillos Der."),
    CENTER_BUTTONS("Botones Centrales"),
    TV_MINI_BAR("Barra Rápida TV")
}

data class ElementPlacement(
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 1f,
    val visible: Boolean = true
)

data class StickTuning(
    val deadzone: Float = 0.08f,
    val sensitivity: Float = 1.0f,
    val invertRightY: Boolean = false
)

data class ControllerCustomization(
    val placements: Map<ControlElementId, ElementPlacement> = emptyMap(),
    val buttonMapping: Map<GamepadButton, GamepadButton> = emptyMap(),
    val stickTuning: StickTuning = StickTuning()
) {
    fun placementFor(id: ControlElementId): ElementPlacement = placements[id] ?: ElementPlacement()

    fun resolveButton(physical: GamepadButton): GamepadButton = buttonMapping[physical] ?: physical

    fun hasAnyCustomizations(): Boolean =
        placements.isNotEmpty() ||
            buttonMapping.isNotEmpty() ||
            stickTuning != StickTuning()
}

enum class TvRemoteAction {
    POWER,
    HOME,
    BACK,
    MENU,
    VOL_UP,
    VOL_DOWN,
    MUTE,
    CH_UP,
    CH_DOWN,
    PLAY_PAUSE,
    PREV,
    NEXT,
    DPAD_UP,
    DPAD_DOWN,
    DPAD_LEFT,
    DPAD_RIGHT,
    DPAD_OK
}

data class GamepadState(
    val leftX: Float = 0f,
    val leftY: Float = 0f,
    val rightX: Float = 0f,
    val rightY: Float = 0f,
    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f,
    val dpad: DpadDirection = DpadDirection.CENTER,
    val pressedButtons: Set<GamepadButton> = emptySet()
)

enum class DeviceCategory {
    TV,
    AUDIO_VIDEO,
    COMPUTER,
    OTHER
}

data class TvBluetoothDevice(
    val name: String,
    val address: String,
    val isBonded: Boolean,
    val category: DeviceCategory,
    val rssi: Int? = null
)

sealed interface TvConnectionState {
    data object Disconnected : TvConnectionState
    data class Connecting(val device: TvBluetoothDevice) : TvConnectionState
    data class Connected(val device: TvBluetoothDevice) : TvConnectionState
    data class Error(val message: String) : TvConnectionState
}
