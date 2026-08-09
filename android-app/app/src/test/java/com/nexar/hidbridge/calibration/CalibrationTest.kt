package com.nexar.hidbridge.calibration

import com.nexar.hidbridge.input.ControllerInputState
import org.junit.Assert.assertEquals
import org.junit.Test

class CalibrationTest {
    @Test
    fun automaticCalibrationUsesCurrentRealInputAsCenter() {
        val manager = CalibrationManager()
        val settings = manager.automaticallyCalibrate(
            ControllerInputState(leftX = 0.03f, leftY = -0.02f, rightX = 0.01f, rightY = 0.04f),
            CalibrationSettings(),
        )

        assertEquals(0.03f, settings.leftCenterX, 0.001f)
        assertEquals(-0.02f, settings.leftCenterY, 0.001f)
        assertEquals(0.01f, settings.rightCenterX, 0.001f)
    }
}