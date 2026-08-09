package com.nexar.hidbridge.mapping

import kotlinx.serialization.Serializable

@Serializable
data class ControllerProfile(
    val id: String,
    val name: String,
    val buttonMappings: Map<String, String>,
    val sensitivity: Float = 1f,
    val deadzone: Float = 0.08f,
    val invertX: Boolean = false,
    val invertY: Boolean = false,
    val triggerThreshold: Float = 0.05f,
    val leftCenterX: Float = 0f,
    val leftCenterY: Float = 0f,
    val rightCenterX: Float = 0f,
    val rightCenterY: Float = 0f,
    val maximum: Float = 1f,
    val leftTriggerMinimum: Float = 0f,
    val rightTriggerMinimum: Float = 0f,
) {
    companion object {
        fun default(): ControllerProfile = ControllerProfile(
            id = "switch-standard",
            name = "Nintendo Switch Standard",
            buttonMappings = linkedMapOf(
                "A" to "B",
                "B" to "A",
                "X" to "Y",
                "Y" to "X",
                "LB" to "L",
                "RB" to "R",
                "LT" to "ZL",
                "RT" to "ZR",
                "View" to "-",
                "Menu" to "+",
                "D-Pad" to "D-Pad",
                "LS" to "Left Stick",
                "RS" to "Right Stick",
            ),
        )
    }
}