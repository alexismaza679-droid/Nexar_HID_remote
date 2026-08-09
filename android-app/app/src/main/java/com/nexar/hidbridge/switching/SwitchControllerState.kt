package com.nexar.hidbridge.switching

data class SwitchControllerState(
    val pressedButtons: Set<String> = emptySet(),
    val leftX: Float = 0f,
    val leftY: Float = 0f,
    val rightX: Float = 0f,
    val rightY: Float = 0f,
    val zl: Float = 0f,
    val zr: Float = 0f,
)