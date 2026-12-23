package com.phantom.shadowvoice.control

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.provider.Settings

object SystemToggler {

    fun wifi(ctx: Context, on: Boolean): String {
        val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        @Suppress("DEPRECATION")
        if (on) wm.isWifiEnabled = true else wm.isWifiEnabled = false
        return if (on) "الواي فاي اتفتح" else "الواي فاي اتقفل"
    }

    fun bt(ctx: Context, on: Boolean): String {
        return if (on) "البلوتوث: افتحه من اللوحة (يتطلب صلاحية)" else "البلوتوث: اقفله من اللوحة"
    }

    fun volume(ctx: Context, up: Boolean): String {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
            if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI)
        return if (up) "الصوت اتعلى" else "الصوت اتوطى"
    }

    fun mute(ctx: Context): String {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
        return "الصوت اتكتم"
    }

    fun brightness(ctx: Context, up: Boolean): String {
        try {
            val cur = Settings.System.getInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            val delta = if (up) 40 else -40
            val next = (cur + delta).coerceIn(0, 255)
            Settings.System.putInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS, next)
            return "السطوع اتغير"
        } catch (e: Exception) { return "السطوع محتاج صلاحية WRITE_SETTINGS" }
    }

    fun openFlash(ctx: Context) {
        val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = cm.cameraIdList.firstOrNull { cam ->
            cm.getCameraCharacteristics(cam).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return
        try { cm.setTorchMode(id, true) } catch (_: Exception) {}
    }

    fun closeFlash(ctx: Context) {
        val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cm.cameraIdList.forEach { try { cm.setTorchMode(it, false) } catch (_: Exception) {} }
    }
}
