package com.nexar.hidbridge.hid

import com.nexar.hidbridge.switching.SwitchControllerState
import org.junit.Assert.assertEquals
import org.junit.Test

class HidReportTest {
    @Test
    fun reportContainsButtonsAxesAndTriggers() {
        val report = HidReport.from(
            SwitchControllerState(
                pressedButtons = setOf("B"),
                leftX = 0.45f,
                leftY = -0.20f,
                zl = 1f,
                zr = 0.5f,
            ),
        )

        assertEquals(7, report.payload.size)
        assertEquals(184, report.payload[1].toInt())
        assertEquals(0xFF.toByte(), report.payload[5])
        assertEquals(127, report.payload[6].toInt())
    }
}