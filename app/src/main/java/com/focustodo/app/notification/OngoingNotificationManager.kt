package com.focustodo.app.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.focustodo.app.MainActivity
import com.focustodo.app.R
import com.focustodo.app.data.model.TaskCategory
import com.focustodo.app.data.model.TaskEntity
import com.focustodo.app.data.model.TaskPriority
import com.focustodo.app.receiver.NotificationActionReceiver

object OngoingNotificationManager {
    const val CHANNEL_ID = "ongoing_focus_tasks"
    const val ACTION_COMPLETE_TASK = "com.focustodo.app.ACTION_COMPLETE_TASK"
    const val EXTRA_TASK_ID = "extra_task_id"

    fun showOngoingNotification(context: Context, task: TaskEntity) {
        val notificationId = task.id.toInt()

        // Uygulamayı açma intent'i
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TASK_ID, task.id)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Doğrudan bildirimden "Tamamla" aksiyonu
        val completeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_COMPLETE_TASK
            putExtra(EXTRA_TASK_ID, task.id)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val categoryTag = when (task.category) {
            TaskCategory.WORK -> {
                when (task.priority) {
                    TaskPriority.HIGH -> "🔴 [İŞ - YÜKSEK ÖNCELİK]"
                    TaskPriority.MEDIUM -> "🟡 [İŞ - ORTA ÖNCELİK]"
                    TaskPriority.NORMAL -> "💼 [İŞ]"
                }
            }
            TaskCategory.FUN -> "🎉 [EĞLENCE]"
        }

        val leadInfo = if (task.reminderLeadMinutes > 0) {
            "${task.formattedLeadTime} uyarısı"
        } else {
            "Zamanı geldi"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$categoryTag ${task.title}")
            .setContentText("Görev Zamanı: ${task.formattedDueDate} ($leadInfo)")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "${task.title}\n" +
                        "⏰ Görev Zamanı: ${task.formattedDueDate}\n" +
                        "📌 Kategori: ${task.category.displayName}" +
                        (if (task.category == TaskCategory.WORK) " (${task.priority.displayName})" else "") +
                        if (task.description.isNotBlank()) "\n📝 Açıklama: ${task.description}" else ""
                    )
            )
            // EN KRİTİK KISIM: Bildirim kaydırılarak silinemez!
            .setOngoing(true)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.checkbox_on_background,
                "✓ Görevi Tamamla",
                completePendingIntent
            )

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // Android 13+ bildirim izni verilmemişse
            e.printStackTrace()
        }
    }

    fun cancelNotification(context: Context, taskId: Long) {
        val notificationId = taskId.toInt()
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}
