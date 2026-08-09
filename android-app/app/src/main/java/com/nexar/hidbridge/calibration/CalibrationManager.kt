package com.nexar.hidbridge.calibration

import com.nexar.hidbridge.input.ControllerInputState
import kotlin.math.abs

data class CalibrationSettings(
    val leftCenterX: Float = 0f,
    val leftCenterY: Float = 0f,
    val rightCenterX: Float = 0f,
    val rightCenterY: Float = 0f,
    val deadzone: Float = 0.08f,
    val maximum: Float = 1f,
    val sensitivity: Float = 1f,
    val invertX: Boolean = false,
    val invertY: Boolean = false,
    val leftTriggerMinimum: Float = 0f,
    val rightTriggerMinimum: Float = 0f,
)

class CalibrationManager {
    fun automaticallyCalibrate(input: ControllerInputState, current: CalibrationSettings) =
        current.copy(
            leftCenterX = input.leftX,
            leftCenterY = input.leftY,
            rightCenterX = input.rightX,
            rightCenterY = input.rightY,
            leftTriggerMinimum = input.leftTrigger,
            rightTriggerMinimum = input.rightTrigger,
        )

    fun applyAxis(value: Float, center: Float, settings: CalibrationSettings): Float {
        val corrected = (value - center) / settings.maximum
        if (abs(corrected) <= settings.deadzone) return 0f
        return (corrected * settings.sensitivity).coerceIn(-1f, 1f) *
            if (settings.invertX) -1f else 1f
    }
}