package com.nexar.hidbridge.mapping

import com.nexar.hidbridge.input.ControllerInputState
import com.nexar.hidbridge.switching.SwitchControllerState

class MappingEngine {
    fun map(input: ControllerInputState, profile: ControllerProfile): SwitchControllerState {
        val mapped = profile.buttonMappings
            .filterKeys { it in input.pressedButtons }
            .values
            .toSet()
        return SwitchControllerState(
            pressedButtons = mapped,
            leftX = convertAxis(input.leftX, profile.leftCenterX, profile.invertX, profile),
            leftY = convertAxis(input.leftY, profile.leftCenterY, profile.invertY, profile),
            rightX = convertAxis(input.rightX, profile.rightCenterX, profile.invertX, profile),
            rightY = convertAxis(input.rightY, profile.rightCenterY, profile.invertY, profile),
            zl = convertTrigger(input.leftTrigger, profile.leftTriggerMinimum),
            zr = convertTrigger(input.rightTrigger, profile.rightTriggerMinimum),
        )
    }

    private fun convertAxis(
        value: Float,
        center: Float,
        inverted: Boolean,
        profile: ControllerProfile,
    ): Float {
        val normalized = ((value - center) / profile.maximum.coerceAtLeast(0.01f)).coerceIn(-1f, 1f)
        val adjusted = if (kotlin.math.abs(normalized) < profile.deadzone) 0f else normalized
        return ((if (inverted) -adjusted else adjusted) * profile.sensitivity).coerceIn(-1f, 1f)
    }

    private fun convertTrigger(value: Float, minimum: Float): Float {
        val range = (1f - minimum).coerceAtLeast(0.01f)
        return ((value - minimum) / range).coerceIn(0f, 1f)
    }
}