package com.example

import com.example.bluetooth.HidReportDescriptor
import com.example.model.DpadDirection
import com.example.model.GamepadButton
import com.example.model.GamepadState
import com.example.model.TvRemoteAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HidReportDescriptorTest {

    @Test
    fun descriptor_isNonEmpty_andEndsWithEndCollection() {
        val desc = HidReportDescriptor.DESCRIPTOR
        assertTrue(desc.size > 80)
        assertEquals(0xC0.toByte(), desc.last())
    }

    @Test
    fun encodeGamepadReport_neutralState_centersAxesAndReleasesDpad() {
        val report = HidReportDescriptor.encodeGamepadReport(GamepadState())
        assertEquals(9, report.size)
        assertEquals(0.toByte(), report[0])
        assertEquals(0.toByte(), report[1])
        assertEquals(8.toByte(), report[2]) // Center / Null hat switch
        assertEquals(128.toByte(), report[3]) // Left X center
        assertEquals(128.toByte(), report[4]) // Left Y center
        assertEquals(128.toByte(), report[5]) // Right X center
        assertEquals(128.toByte(), report[6]) // Right Y center
        assertEquals(0.toByte(), report[7]) // L2 resting
        assertEquals(0.toByte(), report[8]) // R2 resting
    }

    @Test
    fun encodeGamepadReport_buttonsAndAxes_encodeCorrectBytes() {
        val state = GamepadState(
            leftX = -1f,
            leftY = 1f,
            rightX = 1f,
            rightY = -1f,
            leftTrigger = 1f,
            rightTrigger = 0.5f,
            dpad = DpadDirection.RIGHT,
            pressedButtons = setOf(GamepadButton.SOUTH, GamepadButton.L1, GamepadButton.START)
        )
        val report = HidReportDescriptor.encodeGamepadReport(state)
        // SOUTH = bit 0 (1), L1 = bit 6 (64) -> low byte = 65
        assertEquals(65.toByte(), report[0])
        // START = bit 11 -> bit 3 of high byte = 8
        assertEquals(8.toByte(), report[1])
        assertEquals(2.toByte(), report[2]) // RIGHT = 2
        assertEquals(0.toByte(), report[3]) // -1f -> 0
        assertEquals(255.toByte(), report[4]) // 1f -> 255
        assertEquals(255.toByte(), report[5]) // 1f -> 255
        assertEquals(0.toByte(), report[6]) // -1f -> 0
        assertEquals(255.toByte(), report[7]) // L2 = 255
        assertEquals(128.toByte(), report[8]) // R2 = 128
    }

    @Test
    fun encodeConsumerAndKeyboardReports_haveExpectedLengthsAndPayloads() {
        val volUpUsage = HidReportDescriptor.consumerUsageFor(TvRemoteAction.VOL_UP)!!
        val consumerBytes = HidReportDescriptor.encodeConsumerReport(volUpUsage)
        assertEquals(2, consumerBytes.size)
        assertEquals(0xE9.toByte(), consumerBytes[0])
        assertEquals(0x00.toByte(), consumerBytes[1])

        val okKey = HidReportDescriptor.keyboardUsageFor(TvRemoteAction.DPAD_OK)!!
        val kbBytes = HidReportDescriptor.encodeKeyboardReport(okKey)
        assertEquals(8, kbBytes.size)
        assertEquals(0x28.toByte(), kbBytes[2])
    }

    @Test
    fun encodeMouseReport_clampsDeltasAndEncodesButtonsAndWheel() {
        val report = HidReportDescriptor.encodeMouseReport(
            buttonsMask = HidReportDescriptor.MOUSE_LEFT or HidReportDescriptor.MOUSE_RIGHT,
            dx = 200,
            dy = -200,
            wheel = -3
        )
        assertEquals(4, report.size)
        assertEquals(0x03.toByte(), report[0])
        assertEquals(127.toByte(), report[1])
        assertEquals((-127).toByte(), report[2])
        assertEquals((-3).toByte(), report[3])
    }

    @Test
    fun encodeKeyboardStateReport_encodesModifiersAndSimultaneousKeys() {
        val report = HidReportDescriptor.encodeKeyboardStateReport(
            modifierMask = HidReportDescriptor.MOD_LEFT_CTRL or HidReportDescriptor.MOD_LEFT_SHIFT,
            keyCodes = listOf(0x04, 0x1A)
        )
        assertEquals(8, report.size)
        assertEquals(0x03.toByte(), report[0])
        assertEquals(0x04.toByte(), report[2])
        assertEquals(0x1A.toByte(), report[3])
    }
}
