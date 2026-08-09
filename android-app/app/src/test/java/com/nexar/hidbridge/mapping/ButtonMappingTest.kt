package com.nexar.hidbridge.mapping

import com.nexar.hidbridge.input.ControllerInputState
import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonMappingTest {
    @Test
    fun defaultProfileMapsTriggersAndMenuButtons() {
        val output = MappingEngine().map(
            ControllerInputState(pressedButtons = setOf("LT", "RT", "View", "Menu")),
            ControllerProfile.default(),
        )

        assertEquals(setOf("ZL", "ZR", "-", "+"), output.pressedButtons)
    }
}