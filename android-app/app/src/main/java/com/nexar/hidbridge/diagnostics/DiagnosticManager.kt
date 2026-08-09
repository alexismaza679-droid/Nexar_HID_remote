package com.nexar.hidbridge.diagnostics

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.input.InputManager
import android.hardware.usb.UsbManager
import android.os.Build

data class DiagnosticItem(val label: String, val value: String, val available: Boolean)

class DiagnosticManager(context: Context) {
    private val packageManager = context.packageManager
    private val bluetooth = context.getSystemService(BluetoothManager::class.java)?.adapter
    private val input = context.getSystemService(InputManager::class.java)
    private val usb = context.getSystemService(UsbManager::class.java)

    fun snapshot(): List<DiagnosticItem> = listOf(
        DiagnosticItem("Android Version", Build.VERSION.RELEASE, true),
        DiagnosticItem(
            "Bluetooth",
            if (bluetooth != null) "Disponible" else "No disponible",
            bluetooth != null,
        ),
        DiagnosticItem(
            "Bluetooth HID",
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && bluetooth != null) {
                "Requiere perfil compatible"
            } else {
                "No disponible"
            },
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && bluetooth != null,
        ),
        DiagnosticItem(
            "USB Host",
            if (packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST) && usb != null) {
                "Disponible"
            } else {
                "No disponible"
            },
            packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST) && usb != null,
        ),
        DiagnosticItem(
            "Gamepad API",
            if (input != null) "Disponible" else "No disponible",
            input != null,
        ),
    )
}