package com.phantom.shadowvoice

import android.content.Context
import com.phantom.shadowvoice.control.*

class CommandRouter(private val ctx: Context, private val tts: TtsManager) {

    fun dispatch(raw: String) {
        val cmd = EgyptianParser.parse(raw)
        if (cmd == null) {
            tts.speak("مش فاهم الأمر، جرب تقول افتح واتساب أو اتصل بمحمد")
            return
        }
        val reply = execute(cmd)
        tts.speak(reply)
    }

    private fun execute(c: Command): String = when (c.action) {
        "OPEN_APP" -> if (AppLauncher.launch(ctx, c.target!!)) "فتحت ${c.target}" else "مش لاقي تطبيق ${c.target}"
        "KILL_APP" -> "إغلاق ${c.target} يحتاج روت أو شيزوكو"
        "CALL" -> if (CommController.call(ctx, c.target!!)) "بتصل بـ ${c.target}" else "مش لاقي ${c.target} في جهات الاتصال"
        "SEND_SMS" -> if (CommController.sendSms(ctx, c.target!!, c.extra ?: "")) "هبعت رسالة لـ ${c.target}" else "مش لاقي ${c.target}"
        "WIFI_ON" -> SystemToggler.wifi(ctx, true)
        "WIFI_OFF" -> SystemToggler.wifi(ctx, false)
        "BT_ON" -> SystemToggler.bt(ctx, true)
        "BT_OFF" -> SystemToggler.bt(ctx, false)
        "VOL_UP" -> SystemToggler.volume(ctx, true)
        "VOL_DOWN" -> SystemToggler.volume(ctx, false)
        "MUTE" -> SystemToggler.mute(ctx)
        "BRIGHT_UP" -> SystemToggler.brightness(ctx, true)
        "BRIGHT_DOWN" -> SystemToggler.brightness(ctx, false)
        "FLASH_ON" -> { SystemToggler.openFlash(ctx); "الكشاف اتفتح" }
        "FLASH_OFF" -> { SystemToggler.closeFlash(ctx); "الكشاف اتقفل" }
        "SCREENSHOT" -> DeviceController.screenshot(ctx)
        "TIME" -> DeviceController.time()
        "BATTERY" -> DeviceController.battery(ctx)
        "BACK" -> { AccessibilityAutomator.instance?.goBack(); "رجعت" }
        "HOME" -> { AccessibilityAutomator.instance?.goHome(); "روحت للرئيسية" }
        "LOCK" -> { AccessibilityAutomator.instance?.lockScreen(); "الشاشة اتقفلت" }
        "TAP_CENTER" -> { AccessibilityAutomator.instance?.tapCenter(); "دوست في النص" }
        "TYPE_TEXT" -> {
            val ok = AccessibilityAutomator.instance?.typeText(c.target ?: "") ?: false
            if (ok) "كتبت" else "مفيش حقل نشط للكتابة"
        }
        else -> "أمر غير معروف"
    }
}
