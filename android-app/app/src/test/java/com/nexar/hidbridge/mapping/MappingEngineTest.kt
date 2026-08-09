package com.nexar.hidbridge.mapping

import com.nexar.hidbridge.input.ControllerInputState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MappingEngineTest {
    private val engine = MappingEngine()

    @Test
    fun defaultProfileSwapsXboxFaceButtons() {
        val output = engine.map(
            ControllerInputState(pressedButtons = setOf("A", "X")),
            ControllerProfile.default(),
        )

        assertEquals(setOf("B", "Y"), output.pressedButtons)
    }

    @Test
    fun deadzoneZeroesSmallAxisValues() {
        val output = engine.map(
            ControllerInputState(leftX = 0.04f, leftY = -0.5f),
            ControllerProfile.default().copy(deadzone = 0.08f),
        )

        assertEquals(0f, output.leftX, 0.001f)
        assertTrue(output.leftY < -0.4f)
    }

    @Test
    fun inversionAndSensitivityAreApplied() {
        val output = engine.map(
            ControllerInputState(rightX = 0.4f),
            ControllerProfile.default().copy(invertX = true, sensitivity = 1.5f, deadzone = 0f),
        )

        assertEquals(-0.6f, output.rightX, 0.001f)
    }
}