package com.focustodo.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focustodo.app.data.local.AppDatabase
import com.focustodo.app.notification.OngoingNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == OngoingNotificationManager.ACTION_COMPLETE_TASK) {
            val taskId = intent.getLongExtra(OngoingNotificationManager.EXTRA_TASK_ID, -1L)
            if (taskId == -1L) return

            // Önce hemen bildirimi ekrandan kaldır
            OngoingNotificationManager.cancelNotification(context, taskId)

            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    db.taskDao().setTaskCompleted(taskId, true)
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
