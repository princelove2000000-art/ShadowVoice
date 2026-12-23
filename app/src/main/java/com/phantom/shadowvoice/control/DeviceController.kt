package com.phantom.shadowvoice.control

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DeviceController {

    fun battery(ctx: Context): String {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        return "البطارية $level بالمئة"
    }

    fun time(): String {
        val fmt = SimpleDateFormat("h:mm a", Locale("ar", "EG"))
        return "الساعة ${fmt.format(Date())}"
    }

    fun screenshot(ctx: Context): String {
        val ok = AccessibilityAutomator.instance?.performGlobalAction(
            AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT
        ) ?: false
        return if (ok) "اتاخدت الصورة" else "الصورة محتاجة صلاحية الـ Accessibility"
    }
}
