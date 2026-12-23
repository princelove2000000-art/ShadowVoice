package com.phantom.shadowvoice.control

import android.content.Context
import android.content.Intent

object AppLauncher {

    private val aliases = mapOf(
        "واتساب" to "com.whatsapp",
        "whatsapp" to "com.whatsapp",
        "فيسبوك" to "com.facebook.katana",
        "facebook" to "com.facebook.katana",
        "انستجرام" to "com.instagram.android",
        "انستقرام" to "com.instagram.android",
        "تليجرام" to "org.telegram.messenger",
        "يوتيوب" to "com.google.android.youtube",
        "كروم" to "com.android.chrome",
        "جيميل" to "com.google.android.gm",
        "خرايط" to "com.google.android.apps.maps",
        "خرائط" to "com.google.android.apps.maps",
        "كاميرا" to "com.android.camera2",
        "اعدادات" to "com.android.settings",
        "الساعه" to "com.google.android.deskclock",
        "الاله" to "com.google.android.calculator",
        "الملاحظات" to "com.google.android.keep"
    )

    fun launch(ctx: Context, name: String): Boolean {
        val pkg = aliases[name] ?: findPackage(ctx, name)
        if (pkg == null) return false
        val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        return true
    }

    private fun findPackage(ctx: Context, name: String): String? {
        val pm = ctx.packageManager
        val q = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER), 0
        )
        return q.firstOrNull {
            it.loadLabel(pm).toString().lowercase().contains(name.lowercase())
        }?.activityInfo?.packageName
    }
}
