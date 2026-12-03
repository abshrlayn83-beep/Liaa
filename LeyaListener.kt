package com.leya.app
import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/** يقرأ إشعارات التطبيقات المسموح بها فقط، ويصنّف المهم. */
class LeyaListener : NotificationListenerService() {
    private val hot = listOf("عاجل", "مهم", "ضروري", "اليوم", "الآن", "موعد", "اجتماع", "؟", "urgent", "asap")
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val store = Store(this)
        if (sbn.packageName !in store.allowed()) return
        val e = sbn.notification.extras
        val from = e.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = e.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        store.addInbox(sbn.packageName, from, text, hot.any { text.contains(it, true) })
    }
}
