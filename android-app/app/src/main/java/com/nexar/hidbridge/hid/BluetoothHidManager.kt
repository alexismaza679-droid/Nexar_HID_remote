package com.nexar.hidbridge.hid

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Build

class BluetoothHidManager(context: Context) {
    private val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter

    val isAvailable: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            runCatching { adapter?.isEnabled == true }.getOrDefault(false)

    val statusMessage: String
        get() = if (isAvailable) {
            "Bluetooth está disponible; Bluetooth HID Device requiere un perfil compatible del fabricante."
        } else {
            "Bluetooth HID Device no disponible en este dispositivo Android."
        }

    fun registerApp(): Result<Unit> = Result.failure(UnsupportedOperationException(statusMessage))
    fun connect(): Result<Unit> = Result.failure(UnsupportedOperationException(statusMessage))
    fun sendReport(report: HidReport): Result<Unit> =
        Result.failure(UnsupportedOperationException("No se envió ningún reporte HID: el perfil no está conectado."))
    fun disconnect() = Unit
    fun release() = Unit
}