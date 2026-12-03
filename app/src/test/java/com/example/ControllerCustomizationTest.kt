package com.example

import com.example.model.ControlElementId
import com.example.model.ControllerCustomization
import com.example.model.ElementPlacement
import com.example.model.GamepadButton
import com.example.model.StickTuning
import com.example.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class ControllerCustomizationTest {

    @Test
    fun resolveButton_usesCustomMappingWhenPresent() {
        val cust = ControllerCustomization(
            buttonMapping = mapOf(
                GamepadButton.SOUTH to GamepadButton.EAST,
                GamepadButton.L1 to GamepadButton.L2
            )
        )
        assertEquals(GamepadButton.EAST, cust.resolveButton(GamepadButton.SOUTH))
        assertEquals(GamepadButton.L2, cust.resolveButton(GamepadButton.L1))
        assertEquals(GamepadButton.NORTH, cust.resolveButton(GamepadButton.NORTH))
    }

    @Test
    fun placementFor_returnsDefaultsWhenUnset() {
        val cust = ControllerCustomization(
            placements = mapOf(
                ControlElementId.FACE_BUTTONS to ElementPlacement(offsetX = 12f, offsetY = -8f, scale = 1.2f, visible = false)
            )
        )
        val custom = cust.placementFor(ControlElementId.FACE_BUTTONS)
        assertEquals(12f, custom.offsetX, 0.001f)
        assertEquals(-8f, custom.offsetY, 0.001f)
        assertEquals(1.2f, custom.scale, 0.001f)
        assertEquals(false, custom.visible)

        val def = cust.placementFor(ControlElementId.DPAD)
        assertEquals(0f, def.offsetX, 0.001f)
        assertEquals(1f, def.scale, 0.001f)
        assertEquals(true, def.visible)
    }

    @Test
    fun applyStickTuning_respectsDeadzoneSensitivityAndInvertY() {
        val tuning = StickTuning(deadzone = 0.15f, sensitivity = 1.2f, invertRightY = true)

        // Inside deadzone -> zeroed
        val (dx0, dy0) = MainViewModel.applyStickTuning(0.08f, -0.05f, tuning, isRightStick = true)
        assertEquals(0f, dx0, 0.001f)
        assertEquals(0f, dy0, 0.001f)

        // Outside deadzone on right stick -> inverted Y and scaled
        val (dx1, dy1) = MainViewModel.applyStickTuning(0f, 0.8f, tuning, isRightStick = true)
        assertEquals(0f, dx1, 0.001f)
        assertEquals(-0.9176f, dy1, 0.01f)
    }
}
