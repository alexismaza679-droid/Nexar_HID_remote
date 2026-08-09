package com.nexar.hidbridge.mapping

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileRepositoryTest {
    @Test
    fun profilePayloadRoundTripsAllCalibrationSettings() {
        val profile = ControllerProfile.default().copy(
            name = "Prueba",
            deadzone = 0.12f,
            sensitivity = 1.35f,
            invertX = true,
            rightCenterY = -0.03f,
            leftTriggerMinimum = 0.08f,
        )
        val encoded = Json.encodeToString(profile)
        val restored = Json.decodeFromString<ControllerProfile>(encoded)

        assertEquals(profile, restored)
    }
}