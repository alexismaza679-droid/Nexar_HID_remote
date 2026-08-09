package com.nexar.hidbridge.input

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build
import android.view.InputDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ControllerManager(context: Context) : InputManager.InputDeviceListener {
    private val inputManager = context.getSystemService(InputManager::class.java)
    private val _controllers = MutableStateFlow<List<ControllerInfo>>(emptyList())
    val controllers: StateFlow<List<ControllerInfo>> = _controllers.asStateFlow()

    init {
        inputManager?.registerInputDeviceListener(this, null)
        refresh()
    }

    fun refresh() {
        val ids = inputManager?.inputDeviceIds.orEmpty()
        _controllers.value = ids.mapNotNull { id ->
            inputManager?.getInputDevice(id)?.takeIf(::isGameController)?.let(::toInfo)
        }
    }

    fun close() {
        inputManager?.unregisterInputDeviceListener(this)
    }

    override fun onInputDeviceAdded(deviceId: Int) = refresh()
    override fun onInputDeviceRemoved(deviceId: Int) = refresh()
    override fun onInputDeviceChanged(deviceId: Int) = refresh()

    private fun isGameController(device: InputDevice): Boolean {
        val sources = device.sources
        return sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD ||
            sources and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK ||
            sources and InputDevice.SOURCE_DPAD == InputDevice.SOURCE_DPAD
    }

    private fun toInfo(device: InputDevice): ControllerInfo {
        val external = Build.VERSION.SDK_INT >= 29 && device.isExternal
        val connection = when {
            external && device.name.contains("bluetooth", ignoreCase = true) -> ConnectionType.BLUETOOTH
            device.name.contains("bluetooth", ignoreCase = true) -> ConnectionType.BLUETOOTH
            external -> ConnectionType.USB
            else -> ConnectionType.BUILT_IN
        }
        val axes = device.motionRanges.count { range ->
            range.source and (InputDevice.SOURCE_JOYSTICK or InputDevice.SOURCE_GAMEPAD) != 0
        }
        val buttons = listOf(
            android.view.KeyEvent.KEYCODE_BUTTON_A,
            android.view.KeyEvent.KEYCODE_BUTTON_B,
            android.view.KeyEvent.KEYCODE_BUTTON_X,
            android.view.KeyEvent.KEYCODE_BUTTON_Y,
            android.view.KeyEvent.KEYCODE_BUTTON_L1,
            android.view.KeyEvent.KEYCODE_BUTTON_R1,
            android.view.KeyEvent.KEYCODE_BUTTON_L2,
            android.view.KeyEvent.KEYCODE_BUTTON_R2,
            android.view.KeyEvent.KEYCODE_BUTTON_THUMBL,
            android.view.KeyEvent.KEYCODE_BUTTON_THUMBR,
            android.view.KeyEvent.KEYCODE_DPAD_UP,
            android.view.KeyEvent.KEYCODE_DPAD_DOWN,
            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
            android.view.KeyEvent.KEYCODE_BUTTON_SELECT,
            android.view.KeyEvent.KEYCODE_BUTTON_START,
        ).count { device.hasKeys(it).firstOrNull() == true }
        return ControllerInfo(
            id = device.id,
            name = device.name,
            manufacturer = device.descriptor.ifBlank { "No disponible" },
            descriptor = device.descriptor,
            vendorId = if (Build.VERSION.SDK_INT >= 29) device.vendorId else 0,
            productId = if (Build.VERSION.SDK_INT >= 29) device.productId else 0,
            connection = connection,
            buttonCount = buttons,
            axisCount = axes,
            sources = device.sources,
        )
    }
}