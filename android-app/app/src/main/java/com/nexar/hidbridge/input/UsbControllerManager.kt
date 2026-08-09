package com.nexar.hidbridge.input

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UsbControllerInfo(
    val name: String,
    val vendorId: Int,
    val productId: Int,
    val interfaces: Int,
    val permissionGranted: Boolean,
)

class UsbControllerManager(context: Context) {
    companion object {
        private const val ACTION_USB_PERMISSION = "com.nexar.hidbridge.USB_PERMISSION"
    }

    private val appContext = context.applicationContext
    private val usbManager = appContext.getSystemService(UsbManager::class.java)
    private val _controllers = MutableStateFlow(controllers())
    val controllerState: StateFlow<List<UsbControllerInfo>> = _controllers.asStateFlow()
    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED,
                UsbManager.ACTION_USB_DEVICE_DETACHED,
                -> _controllers.value = controllers()
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            appContext.registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            appContext.registerReceiver(usbReceiver, filter)
        }
    }

    fun devices(): List<UsbDevice> =
        usbManager?.deviceList?.values.orEmpty().filter(::looksLikeController)

    fun controllers(): List<UsbControllerInfo> =
        devices()
            .map { device ->
                UsbControllerInfo(
                    name = device.productName ?: device.deviceName,
                    vendorId = device.vendorId,
                    productId = device.productId,
                    interfaces = device.interfaceCount,
                    permissionGranted = usbManager?.hasPermission(device) == true,
                )
            }

    fun requestPermission(device: UsbDevice, onResult: (Boolean) -> Unit) {
        if (usbManager?.hasPermission(device) == true) {
            onResult(true)
            return
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action != ACTION_USB_PERMISSION) return
                context.unregisterReceiver(this)
                onResult(intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false))
            }
        }
        val filter = IntentFilter(ACTION_USB_PERMISSION)
        if (Build.VERSION.SDK_INT >= 33) {
            appContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            appContext.registerReceiver(receiver, filter)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        val permissionIntent = PendingIntent.getBroadcast(
            appContext,
            device.deviceId,
            Intent(ACTION_USB_PERMISSION).setPackage(appContext.packageName),
            flags,
        )
        usbManager?.requestPermission(device, permissionIntent)
    }

    fun close() {
        runCatching { appContext.unregisterReceiver(usbReceiver) }
    }

    private fun looksLikeController(device: UsbDevice) =
        (0 until device.interfaceCount).any { index ->
            val type = device.getInterface(index).interfaceClass
            type == 3 || type == 1
        }
}