package com.nexar.hidbridge.hid

import com.nexar.hidbridge.switching.SwitchControllerState

data class HidReport(val payload: ByteArray) {
    override fun equals(other: Any?): Boolean =
        other is HidReport && payload.contentEquals(other.payload)

    override fun hashCode(): Int = payload.contentHashCode()

    companion object {
        fun from(state: SwitchControllerState): HidReport {
            fun axis(value: Float) = ((value.coerceIn(-1f, 1f) + 1f) * 127.5f).toInt().toByte()
            val buttons = state.pressedButtons.joinToString("|").hashCode().toByte()
            return HidReport(
                byteArrayOf(
                    buttons,
                    axis(state.leftX),
                    axis(state.leftY),
                    axis(state.rightX),
                    axis(state.rightY),
                    (state.zl * 255f).toInt().coerceIn(0, 255).toByte(),
                    (state.zr * 255f).toInt().coerceIn(0, 255).toByte(),
                ),
            )
        }
    }
}