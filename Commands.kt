package com.leya.app
import android.content.Context
import android.content.Intent
import android.net.Uri

/** يحوّل أمرك الصوتي إلى فعل. (محلي الآن؛ يمكن ربط نموذج ذكي لاحقاً) */
object Commands {
    fun run(c: Context, s: Store, raw: String): String {
        val t = raw.replace("ليا", "").trim()
        return when {
            t.startsWith("اتصل") -> {
                val n = t.filter { it.isDigit() }
                if (n.isEmpty()) "قل لي الرقم" else { c.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$n")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); "أتصل الآن" }
            }
            t.startsWith("ذكرني") || t.startsWith("تذكير") -> { s.addItem("تذكير", t); "سجلت التذكير" }
            t.startsWith("ملاحظة") || t.startsWith("سجل") || t.startsWith("ضيف") -> { s.addItem("ملاحظة", t); "تمت الإضافة" }
            t.startsWith("اقرا") || t.startsWith("اقرأ") -> s.inbox().firstOrNull()?.let { "من ${it.getString("from")}: ${it.getString("text")}" } ?: "لا توجد رسائل"
            else -> "لم أفهم، أعد الأمر"
        }
    }
}
