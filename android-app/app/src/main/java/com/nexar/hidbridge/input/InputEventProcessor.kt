package com.nexar.hidbridge.input

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent

class InputEventProcessor(
    private val onInput: (ControllerInputState, String?) -> Unit,
) {
    private var current = ControllerInputState()

    fun processKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN && event.action != KeyEvent.ACTION_UP) return false
        if (!isControllerEvent(event)) return false
        val name = keyName(event.keyCode)
        val pressed = current.pressedButtons.toMutableSet()
        if (event.action == KeyEvent.ACTION_DOWN) pressed += name else pressed -= name
        current = current.copy(pressedButtons = pressed)
        onInput(current, if (event.action == KeyEvent.ACTION_DOWN) "$name pressed" else "$name released")
        return true
    }

    fun processMotionEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_MOVE) return false
        if (event.source and (InputDevice.SOURCE_JOYSTICK or InputDevice.SOURCE_GAMEPAD) == 0) return false
        current = current.copy(
            leftX = axis(event, MotionEvent.AXIS_X),
            leftY = axis(event, MotionEvent.AXIS_Y),
            rightX = axis(event, MotionEvent.AXIS_Z, MotionEvent.AXIS_RX),
            rightY = axis(event, MotionEvent.AXIS_RZ, MotionEvent.AXIS_RY),
            leftTrigger = axis(event, MotionEvent.AXIS_LTRIGGER, MotionEvent.AXIS_BRAKE).coerceIn(0f, 1f),
            rightTrigger = axis(event, MotionEvent.AXIS_RTRIGGER, MotionEvent.AXIS_GAS).coerceIn(0f, 1f),
            dpadX = axis(event, MotionEvent.AXIS_HAT_X),
            dpadY = axis(event, MotionEvent.AXIS_HAT_Y),
        )
        onInput(current, null)
        return true
    }

    private fun axis(event: MotionEvent, primary: Int, fallback: Int? = null): Float {
        val value = event.getAxisValue(primary)
        return if (value == 0f && fallback != null) event.getAxisValue(fallback) else value
    }

    private fun isControllerEvent(event: KeyEvent) =
        event.source and (InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_JOYSTICK or InputDevice.SOURCE_DPAD) != 0

    private fun keyName(keyCode: Int): String = when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_A -> "A"
        KeyEvent.KEYCODE_BUTTON_B -> "B"
        KeyEvent.KEYCODE_BUTTON_X -> "X"
        KeyEvent.KEYCODE_BUTTON_Y -> "Y"
        KeyEvent.KEYCODE_BUTTON_L1 -> "LB"
        KeyEvent.KEYCODE_BUTTON_R1 -> "RB"
        KeyEvent.KEYCODE_BUTTON_L2 -> "LT"
        KeyEvent.KEYCODE_BUTTON_R2 -> "RT"
        KeyEvent.KEYCODE_BUTTON_THUMBL -> "LS"
        KeyEvent.KEYCODE_BUTTON_THUMBR -> "RS"
        KeyEvent.KEYCODE_BUTTON_SELECT -> "View"
        KeyEvent.KEYCODE_BUTTON_START -> "Menu"
        KeyEvent.KEYCODE_DPAD_UP -> "D-Pad Up"
        KeyEvent.KEYCODE_DPAD_DOWN -> "D-Pad Down"
        KeyEvent.KEYCODE_DPAD_LEFT -> "D-Pad Left"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "D-Pad Right"
        else -> "Key $keyCode"
    }
}