package com.phantom.shadowvoice

data class Command(
    val action: String,
    val target: String? = null,
    val extra: String? = null,
    val raw: String
)

object EgyptianParser {

    private fun normalize(s: String): String =
        s.trim()
            .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
            .replace("ى", "ي").replace("ة", "ه")
            .replace("ؤ", "و").replace("ئ", "ي")
            .replace("ـ", "")
            .replace(Regex("\\s+"), " ")

    fun parse(raw: String): Command? {
        val n = normalize(raw)

        Regex("^(?:افتح|شغل|هات|شغلي)\\s+(.+)$").find(n)?.let {
            return Command("OPEN_APP", it.groupValues[1], raw = raw)
        }
        Regex("^(?:اقفل|قفل|سكر|اقفلي)\\s+(.+)$").find(n)?.let {
            return Command("KILL_APP", it.groupValues[1], raw = raw)
        }
        Regex("^(?:اتصل|كلم|اتصلي)\\s+(?:ب|بـ)?(.+)$").find(n)?.let {
            return Command("CALL", it.groupValues[1], raw = raw)
        }
        Regex("^(?:ابعت|ارسل)\\s+رساله\\s+(?:ل|لـ)?(.+?)\\s+(?:يقول|نصها|بتقول|مكتوب فيها)?\\s*(.*)$").find(n)?.let {
            return Command("SEND_SMS", it.groupValues[1], it.groupValues[2], raw)
        }
        if (Regex("(ولع|شغل|افتح).*(واي فاي|wifi|الوايفاي)").containsMatchIn(n)) return Command("WIFI_ON", raw = raw)
        if (Regex("(طفي|اقفل|قفل).*(واي فاي|wifi|الوايفاي)").containsMatchIn(n)) return Command("WIFI_OFF", raw = raw)
        if (Regex("(ولع|شغل).*(بلوتوث|bluetooth)").containsMatchIn(n)) return Command("BT_ON", raw = raw)
        if (Regex("(طفي|اقفل).*(بلوتوث|bluetooth)").containsMatchIn(n)) return Command("BT_OFF", raw = raw)
        if (Regex("(علي|ارفع).*(الصوت|صوت)").containsMatchIn(n)) return Command("VOL_UP", raw = raw)
        if (Regex("(وطي|اخفض|خفض).*(الصوت|صوت)").containsMatchIn(n)) return Command("VOL_DOWN", raw = raw)
        if (Regex("(اكتم|صامت|اسكت)").containsMatchIn(n)) return Command("MUTE", raw = raw)
        if (Regex("(صور|سكرين شوت|screenshot|خد صوره)").containsMatchIn(n)) return Command("SCREENSHOT", raw = raw)
        if (Regex("^(ارجع|رجوع|back)$").containsMatchIn(n)) return Command("BACK", raw = raw)
        if (Regex("^(الرئيسيه|هوم|home)$").containsMatchIn(n)) return Command("HOME", raw = raw)
        if (Regex("(اقفل الشاشه|قفل الشاشه|اقفل الموبايل)").containsMatchIn(n)) return Command("LOCK", raw = raw)
        if (Regex("^(اضغط|دوس)( في النص| بالنص)?$").containsMatchIn(n)) return Command("TAP_CENTER", raw = raw)
        Regex("^(?:اكتب|اكتبلي)\\s+(.+)$").find(n)?.let {
            return Command("TYPE_TEXT", it.groupValues[1], raw = raw)
        }
        if (Regex("(الساعه كام|الوقت كام|كام الساعه)").containsMatchIn(n)) return Command("TIME", raw = raw)
        if (Regex("(البطاريه|الشحن|شحن كام)").containsMatchIn(n)) return Command("BATTERY", raw = raw)
        if (Regex("(ولع|شغل).*(كشاف|فلاش|flash)").containsMatchIn(n)) return Command("FLASH_ON", raw = raw)
        if (Regex("(طفي|اقفل).*(كشاف|فلاش|flash)").containsMatchIn(n)) return Command("FLASH_OFF", raw = raw)
        if (Regex("(علي|ارفع).*(الاضاءه|السطوع|البرايت)").containsMatchIn(n)) return Command("BRIGHT_UP", raw = raw)
        if (Regex("(وطي|اخفض).*(الاضاءه|السطوع|البرايت)").containsMatchIn(n)) return Command("BRIGHT_DOWN", raw = raw)

        return null
    }
}
