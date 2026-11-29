package com.focustodo.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focustodo.app.alarm.AlarmScheduler
import com.focustodo.app.data.local.AppDatabase
import com.focustodo.app.notification.OngoingNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val task = db.taskDao().getTaskById(taskId)

                if (task != null && !task.isCompleted) {
                    OngoingNotificationManager.showOngoingNotification(context, task)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
