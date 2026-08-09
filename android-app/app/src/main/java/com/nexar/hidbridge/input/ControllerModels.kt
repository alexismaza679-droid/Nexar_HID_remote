package com.nexar.hidbridge.input

data class ControllerInfo(
    val id: Int,
    val name: String,
    val manufacturer: String,
    val descriptor: String,
    val vendorId: Int,
    val productId: Int,
    val connection: ConnectionType,
    val buttonCount: Int,
    val axisCount: Int,
    val sources: Int,
)

enum class ConnectionType(val label: String) {
    BLUETOOTH("Bluetooth"),
    USB("USB OTG"),
    BUILT_IN("Android"),
    UNKNOWN("Desconocido"),
}

data class ControllerInputState(
    val pressedButtons: Set<String> = emptySet(),
    val leftX: Float = 0f,
    val leftY: Float = 0f,
    val rightX: Float = 0f,
    val rightY: Float = 0f,
    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f,
    val dpadX: Float = 0f,
    val dpadY: Float = 0f,
)