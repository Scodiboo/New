package com.swp81x.nrsuite.core.usb

import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager

data class UsbWifiAdapterInfo(
    val device: UsbDevice,
    val vendorId: Int,
    val productId: Int,
    val name: String,
    val chipset: String,
    val hasPermission: Boolean,
)

object UsbWifiAdapterDetector {

    fun scan(usbManager: UsbManager): List<UsbWifiAdapterInfo> {
        return usbManager.deviceList.values
            .filter { device ->
                isPotentialWifiAdapter(device)
            }
            .map { device ->
                val vendor = device.vendorId
                val product = device.productId

                UsbWifiAdapterInfo(
                    device = device,
                    vendorId = vendor,
                    productId = product,
                    name = device.productName
                        ?: device.deviceName,
                    chipset = identifyChipset(vendor, product),
                    hasPermission = usbManager.hasPermission(device),
                )
            }
    }

    private fun isPotentialWifiAdapter(device: UsbDevice): Boolean {
        return identifyChipset(device.vendorId, device.productId) !=
            "Unknown USB device"
    }

    private fun identifyChipset(vendorId: Int, productId: Int): String {
        return when {
            vendorId == 0x0BDA &&
                productId == 0x8179 ->
                "Realtek RTL8188EUS / RTL8188EU family"

            vendorId == 0x0BDA &&
                productId == 0x8176 ->
                "Realtek RTL8188CUS family"

            vendorId == 0x0BDA &&
                productId == 0x8178 ->
                "Realtek RTL8192CU family"

            vendorId == 0x0CF3 &&
                productId == 0x9271 ->
                "Qualcomm Atheros AR9271 family"

            else -> "Unknown USB device"
        }
    }
}
