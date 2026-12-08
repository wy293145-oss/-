package com.diplay.toolbox

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.flyfishxu.kadb.usb.KadbUsb
import java.util.concurrent.Executors

object UsbAdbBridge {
    interface Callback { fun onResult(result: String) }
    private val io = Executors.newSingleThreadExecutor()

    @JvmStatic
    fun findDevices(context: Context): List<UsbDevice> {
        val manager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        return KadbUsb.devices(manager)
    }

    @JvmStatic
    fun probe(context: Context, device: UsbDevice, callback: Callback) {
        io.execute {
            val result = try {
                KadbUsb.create(context, device).use { adb ->
                    val response = adb.shell("getprop ro.product.model")
                    if (response.exitCode == 0) {
                        "ADB 已连接：${response.output.trim().ifBlank { "车机设备" }}"
                    } else {
                        "设备已识别，但 ADB 命令失败：${response.output}"
                    }
                }
            } catch (e: Exception) {
                "ADB 连接失败：${e.message ?: e.javaClass.simpleName}"
            }
            callback.onResult(result)
        }
    }
}
