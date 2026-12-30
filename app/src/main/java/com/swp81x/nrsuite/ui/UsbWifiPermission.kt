package com.swp81x.nrsuite.ui

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

private const val ACTION_USB_WIFI_PERMISSION =
    "com.swp81x.nrsuite.USB_WIFI_PERMISSION"

internal class UsbWifiPermission(
    private val context: Context,
    private val usbManager: UsbManager,
) {
    var revision by mutableIntStateOf(0)
        private set

    fun hasPermission(device: UsbDevice): Boolean {
        return usbManager.hasPermission(device)
    }

    fun requestPermission(device: UsbDevice) {
        if (usbManager.hasPermission(device)) {
            revision++
            return
        }

        val intent = Intent(ACTION_USB_WIFI_PERMISSION)
            .setPackage(context.packageName)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            device.deviceId + 10000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )

        usbManager.requestPermission(device, pendingIntent)
    }

    fun onPermissionResult(device: UsbDevice) {
        revision++
    }
}

@Composable
internal fun rememberUsbWifiPermission(
    context: Context,
    usbManager: UsbManager,
): UsbWifiPermission {
    val actions = remember(context, usbManager) {
        UsbWifiPermission(context, usbManager)
    }

    val receiver = remember(actions) {
        object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?,
            ) {
                if (intent?.action != ACTION_USB_WIFI_PERMISSION) return

                @Suppress("DEPRECATION")
                val device = intent.getParcelableExtra<UsbDevice>(
                    UsbManager.EXTRA_DEVICE
                )

                if (device != null) {
                    actions.onPermissionResult(device)
                }
            }
        }
    }

    DisposableEffect(context, receiver) {
        val filter = IntentFilter(ACTION_USB_WIFI_PERMISSION)

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        onDispose {
            runCatching {
                context.unregisterReceiver(receiver)
            }
        }
    }

    return actions
}
