package com.nexar.hidbridge.mapping

import com.nexar.hidbridge.input.ControllerInputState
import org.junit.Assert.assertEquals
import org.junit.Test

class AxisConversionTest {
    @Test
    fun centerAndDeadzoneAreAppliedBeforeSensitivity() {
        val profile = ControllerProfile.default().copy(
            deadzone = 0.1f,
            sensitivity = 1.5f,
            leftCenterX = 0.05f,
        )
        val nearCenter = MappingEngine().map(
            ControllerInputState(leftX = 0.12f),
            profile,
        )
        val active = MappingEngine().map(
            ControllerInputState(leftX = 0.45f),
            profile,
        )

        assertEquals(0f, nearCenter.leftX, 0.001f)
        assertEquals(0.6f, active.leftX, 0.001f)
    }
}