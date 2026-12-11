package app.tischuhr.platform

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Zählt die Benachrichtigungen anderer Apps, damit die Uhr einen dezenten Punkt zeigen kann.
 * Liest keine Inhalte; nur die Anzahl wird verwendet.
 */
class TischuhrNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() = recount()
    override fun onNotificationPosted(sbn: StatusBarNotification?) = recount()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = recount()
    override fun onListenerDisconnected() {
        mutableCount.value = 0
    }

    private fun recount() {
        val all = runCatching { activeNotifications }.getOrNull() ?: return
        mutableCount.value = all.count { it.isClearable && !it.isOngoing && it.packageName != packageName }
    }

    companion object {
        private val mutableCount = MutableStateFlow(0)
        val count: StateFlow<Int> get() = mutableCount
    }
}
