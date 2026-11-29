package com.focustodo.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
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
