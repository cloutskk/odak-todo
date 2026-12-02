package com.focustodo.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.FUN,
    val daysOfWeek: String, // Virgülle ayrılmış Calendar günleri, örn: "2,5" (Pzt=2, Per=5)
    val startHour: Int,     // Örn: 19
    val startMinute: Int,   // Örn: 0
    val durationMinutes: Int = 60, // Süre (dakika), örn: 60 dk (19:00 - 20:00)
    val createdAt: Long = System.currentTimeMillis()
) {
    val dayList: List<Int>
        get() = if (daysOfWeek.isBlank()) emptyList() else daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }

    val formattedDays: String
        get() {
            val names = dayList.sorted().map { day ->
                when (day) {
                    Calendar.MONDAY -> "Pzt"
                    Calendar.TUESDAY -> "Sal"
                    Calendar.WEDNESDAY -> "Çar"
                    Calendar.THURSDAY -> "Per"
                    Calendar.FRIDAY -> "Cum"
                    Calendar.SATURDAY -> "Cmt"
                    Calendar.SUNDAY -> "Paz"
                    else -> ""
                }
            }
            return names.joinToString(", ")
        }

    val formattedTimeRange: String
        get() {
            val endTotalMinutes = (startHour * 60 + startMinute) + durationMinutes
            val endHour = (endTotalMinutes / 60) % 24
            val endMinute = endTotalMinutes % 60
            val startStr = String.format("%02d:%02d", startHour, startMinute)
            val endStr = String.format("%02d:%02d", endHour, endMinute)
            return "$startStr - $endStr"
        }

    fun occursOn(dayOfWeek: Int): Boolean {
        return dayList.contains(dayOfWeek)
    }

    /**
     * Verilen gün ve saat aralığı bu rutinle çakışıyor mu?
     */
    fun overlapsWith(dayOfWeek: Int, targetHour: Int, targetMinute: Int, targetDurationMinutes: Int = 30): Boolean {
        if (!occursOn(dayOfWeek)) return false

        val routineStart = startHour * 60 + startMinute
        val routineEnd = routineStart + durationMinutes

        val targetStart = targetHour * 60 + targetMinute
        val targetEnd = targetStart + targetDurationMinutes

        // İki zaman aralığı çakışıyor mu: [routineStart, routineEnd) ile [targetStart, targetEnd)
        return maxOf(routineStart, targetStart) < minOf(routineEnd, targetEnd)
    }
}
