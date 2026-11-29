package com.focustodo.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.WORK,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDateTimeMillis: Long,
    val reminderLeadMinutes: Int = 60, // Varsayılan 60 dakika (1 saat) önce
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Kalıcı bildirimin tetikleneceği zaman (Görev saatinden X dakika önce)
     */
    val reminderTriggerMillis: Long
        get() = dueDateTimeMillis - (reminderLeadMinutes * 60 * 1000L)

    val formattedDueDate: String
        get() {
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr", "TR"))
            return sdf.format(Date(dueDateTimeMillis))
        }

    val relativeDueDate: String
        get() {
            val taskCal = Calendar.getInstance().apply { timeInMillis = dueDateTimeMillis }
            val nowCal = Calendar.getInstance()
            val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

            val isToday = taskCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                    taskCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)

            val isTomorrow = taskCal.get(Calendar.YEAR) == tomorrowCal.get(Calendar.YEAR) &&
                    taskCal.get(Calendar.DAY_OF_YEAR) == tomorrowCal.get(Calendar.DAY_OF_YEAR)

            val timeFormat = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date(dueDateTimeMillis))

            return when {
                isToday -> "Bugün, $timeFormat"
                isTomorrow -> "Yarın, $timeFormat"
                else -> {
                    val dateFormat = SimpleDateFormat("d MMM, HH:mm", Locale("tr", "TR"))
                    dateFormat.format(Date(dueDateTimeMillis))
                }
            }
        }

    val formattedLeadTime: String
        get() = when (reminderLeadMinutes) {
            0 -> "Tam vaktinde"
            15 -> "15 dk önce"
            30 -> "30 dk önce"
            60 -> "1 saat önce"
            120 -> "2 saat önce"
            1440 -> "1 gün önce"
            else -> "$reminderLeadMinutes dk önce"
        }
}
