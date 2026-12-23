package com.phantom.shadowvoice.control

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract

object CommController {

    fun resolveContact(ctx: Context, name: String): String? {
        val uri = Uri.withAppendedPath(ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI, Uri.encode(name))
        val cursor = ctx.contentResolver.query(uri, arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null)
        cursor?.use { c ->
            if (c.moveToFirst()) return c.getString(0)
        }
        return null
    }

    fun call(ctx: Context, name: String): Boolean {
        val number = if (name.matches(Regex("[+0-9]+"))) name else resolveContact(ctx, name) ?: return false
        val i = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        return true
    }

    fun sendSms(ctx: Context, name: String, body: String): Boolean {
        val number = if (name.matches(Regex("[+0-9]+"))) name else resolveContact(ctx, name) ?: return false
        val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).apply {
            putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(i)
        return true
    }
}
