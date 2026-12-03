package com.example.bluetooth

import com.example.model.GamepadState
import com.example.model.TvRemoteAction
import kotlin.math.roundToInt

/**
 * Composite Bluetooth HID Report Descriptor supporting:
 * - Report ID 1: Standard Console Gamepad (16 buttons, 8-way Hat D-Pad, Left X/Y, Right Z/Rz, L2/R2 Triggers)
 * - Report ID 2: Smart TV Consumer Control (Power, Volume, Mute, Home, Back, Media, Channel)
 * - Report ID 3: Android TV / Smart TV Navigation Keyboard (Arrow keys, Enter, Escape)
 */
object HidReportDescriptor {

    const val REPORT_ID_GAMEPAD: Int = 0x01
    const val REPORT_ID_CONSUMER: Int = 0x02
    const val REPORT_ID_KEYBOARD: Int = 0x03

    val DESCRIPTOR: ByteArray = intArrayOf(
        // ==========================================
        // Report ID 1: Gamepad
        // ==========================================
        0x05, 0x01,       // Usage Page (Generic Desktop Controls)
        0x09, 0x05,       // Usage (Game Pad)
        0xA1, 0x01,       // Collection (Application)
        0x85, REPORT_ID_GAMEPAD, // Report ID (1)

        // 16 Buttons (2 bytes)
        0x05, 0x09,       //   Usage Page (Button)
        0x19, 0x01,       //   Usage Minimum (Button 1)
        0x29, 0x10,       //   Usage Maximum (Button 16)
        0x15, 0x00,       //   Logical Minimum (0)
        0x25, 0x01,       //   Logical Maximum (1)
        0x95, 0x10,       //   Report Count (16)
        0x75, 0x01,       //   Report Size (1)
        0x81, 0x02,       //   Input (Data, Var, Abs)

        // 8-way D-Pad Hat Switch (4 bits) + 4 bits padding (1 byte total)
        0x05, 0x01,       //   Usage Page (Generic Desktop)
        0x09, 0x39,       //   Usage (Hat switch)
        0x15, 0x00,       //   Logical Minimum (0)
        0x25, 0x07,       //   Logical Maximum (7)
        0x35, 0x00,       //   Physical Minimum (0)
        0x46, 0x3B, 0x01, //   Physical Maximum (315)
        0x65, 0x14,       //   Unit (Eng Rot: Degree)
        0x75, 0x04,       //   Report Size (4)
        0x95, 0x01,       //   Report Count (1)
        0x81, 0x42,       //   Input (Data, Var, Abs, Null State)
        0x65, 0x00,       //   Unit (None)
        0x75, 0x04,       //   Report Size (4)
        0x95, 0x01,       //   Report Count (1)
        0x81, 0x03,       //   Input (Const, Var, Abs) - Padding

        // 4 Analog Stick Axes: X, Y (Left), Z, Rz (Right) (4 bytes, 0..255)
        0x05, 0x01,       //   Usage Page (Generic Desktop)
        0x09, 0x30,       //   Usage (X)
        0x09, 0x31,       //   Usage (Y)
        0x09, 0x32,       //   Usage (Z)
        0x09, 0x35,       //   Usage (Rz)
        0x15, 0x00,       //   Logical Minimum (0)
        0x26, 0xFF, 0x00, //   Logical Maximum (255)
        0x75, 0x08,       //   Report Size (8)
        0x95, 0x04,       //   Report Count (4)
        0x81, 0x02,       //   Input (Data, Var, Abs)

        // 2 Analog Trigger Axes: Rx (L2/LT), Ry (R2/RT) (2 bytes, 0..255)
        0x09, 0x33,       //   Usage (Rx)
        0x09, 0x34,       //   Usage (Ry)
        0x15, 0x00,       //   Logical Minimum (0)
        0x26, 0xFF, 0x00, //   Logical Maximum (255)
        0x75, 0x08,       //   Report Size (8)
        0x95, 0x02,       //   Report Count (2)
        0x81, 0x02,       //   Input (Data, Var, Abs)
        0xC0,             // End Collection

        // ==========================================
        // Report ID 2: Consumer Control (Smart TV Remote)
        // ==========================================
        0x05, 0x0C,       // Usage Page (Consumer)
        0x09, 0x01,       // Usage (Consumer Control)
        0xA1, 0x01,       // Collection (Application)
        0x85, REPORT_ID_CONSUMER, // Report ID (2)
        0x15, 0x00,       //   Logical Minimum (0)
        0x26, 0xFF, 0x03, //   Logical Maximum (1023)
        0x19, 0x00,       //   Usage Minimum (0)
        0x2A, 0xFF, 0x03, //   Usage Maximum (1023)
        0x75, 0x10,       //   Report Size (16)
        0x95, 0x01,       //   Report Count (1)
        0x81, 0x00,       //   Input (Data, Array, Abs)
        0xC0,             // End Collection

        // ==========================================
        // Report ID 3: Keyboard (TV Navigation Arrows / Enter / Back)
        // ==========================================
        0x05, 0x01,       // Usage Page (Generic Desktop)
        0x09, 0x06,       // Usage (Keyboard)
        0xA1, 0x01,       // Collection (Application)
        0x85, REPORT_ID_KEYBOARD, // Report ID (3)
        0x05, 0x07,       //   Usage Page (Key Codes)
        0x19, 0xE0,       //   Usage Minimum (224)
        0x29, 0xE7,       //   Usage Maximum (231)
        0x15, 0x00,       //   Logical Minimum (0)
        0x25, 0x01,       //   Logical Maximum (1)
        0x75, 0x01,       //   Report Size (1)
        0x95, 0x08,       //   Report Count (8)
        0x81, 0x02,       //   Input (Data, Var, Abs) - Modifier byte
        0x95, 0x01,       //   Report Count (1)
        0x75, 0x08,       //   Report Size (8)
        0x81, 0x01,       //   Input (Const) - Reserved
        0x95, 0x06,       //   Report Count (6)
        0x75, 0x08,       //   Report Size (8)
        0x15, 0x00,       //   Logical Minimum (0)
        0x25, 0x65,       //   Logical Maximum (101)
        0x05, 0x07,       //   Usage Page (Key Codes)
        0x19, 0x00,       //   Usage Minimum (0)
        0x29, 0x65,       //   Usage Maximum (101)
        0x81, 0x00,       //   Input (Data, Array)
        0xC0              // End Collection
    ).map { it.toByte() }.toByteArray()

    fun encodeGamepadReport(state: GamepadState): ByteArray {
        var buttonsMask = 0
        for (button in state.pressedButtons) {
            buttonsMask = buttonsMask or (1 shl button.bitIndex)
        }
        val btnLow = (buttonsMask and 0xFF).toByte()
        val btnHigh = ((buttonsMask ushr 8) and 0xFF).toByte()
        val hatByte = (state.dpad.hatValue and 0x0F).toByte()

        return byteArrayOf(
            btnLow,
            btnHigh,
            hatByte,
            floatAxisToByte(state.leftX),
            floatAxisToByte(state.leftY),
            floatAxisToByte(state.rightX),
            floatAxisToByte(state.rightY),
            triggerToByte(state.leftTrigger),
            triggerToByte(state.rightTrigger)
        )
    }

    fun encodeConsumerReport(usageCode: Int): ByteArray {
        val low = (usageCode and 0xFF).toByte()
        val high = ((usageCode ushr 8) and 0xFF).toByte()
        return byteArrayOf(low, high)
    }

    fun encodeKeyboardReport(hidKeyCode: Int): ByteArray {
        return byteArrayOf(
            0x00, // modifier
            0x00, // reserved
            hidKeyCode.toByte(),
            0x00,
            0x00,
            0x00,
            0x00,
            0x00
        )
    }

    fun consumerUsageFor(action: TvRemoteAction): Int? = when (action) {
        TvRemoteAction.POWER -> 0x0030
        TvRemoteAction.HOME -> 0x0223
        TvRemoteAction.BACK -> 0x0224
        TvRemoteAction.MENU -> 0x0040
        TvRemoteAction.VOL_UP -> 0x00E9
        TvRemoteAction.VOL_DOWN -> 0x00EA
        TvRemoteAction.MUTE -> 0x00E2
        TvRemoteAction.CH_UP -> 0x009C
        TvRemoteAction.CH_DOWN -> 0x009D
        TvRemoteAction.PLAY_PAUSE -> 0x00CD
        TvRemoteAction.PREV -> 0x00B6
        TvRemoteAction.NEXT -> 0x00B5
        else -> null
    }

    fun keyboardUsageFor(action: TvRemoteAction): Int? = when (action) {
        TvRemoteAction.DPAD_UP -> 0x52
        TvRemoteAction.DPAD_DOWN -> 0x51
        TvRemoteAction.DPAD_LEFT -> 0x50
        TvRemoteAction.DPAD_RIGHT -> 0x4F
        TvRemoteAction.DPAD_OK -> 0x28 // Enter
        else -> null
    }

    private fun floatAxisToByte(value: Float): Byte {
        val clamped = value.coerceIn(-1f, 1f)
        val mapped = ((clamped + 1f) * 127.5f).roundToInt().coerceIn(0, 255)
        return mapped.toByte()
    }

    private fun triggerToByte(value: Float): Byte {
        val clamped = value.coerceIn(0f, 1f)
        return (clamped * 255f).roundToInt().coerceIn(0, 255).toByte()
    }
}
