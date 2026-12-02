package com.focustodo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focustodo.app.TodoApplication
import com.focustodo.app.alarm.AlarmScheduler
import com.focustodo.app.data.model.RoutineEntity
import com.focustodo.app.data.model.TaskCategory
import com.focustodo.app.data.model.TaskEntity
import com.focustodo.app.data.model.TaskPriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class TaskFilter(val title: String) {
    ALL("Tümü"),
    WORK_HIGH("İş (Yüksek)"),
    WORK_MEDIUM("İş (Orta)"),
    FUN("Eğlence")
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as TodoApplication).database
    private val taskDao = db.taskDao()
    private val routineDao = db.routineDao()

    val selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val allTasks = taskDao.getAllTasks()

    val filteredTasks: StateFlow<List<TaskEntity>> = combine(allTasks, selectedFilter) { tasks, filter ->
        when (filter) {
            TaskFilter.ALL -> tasks
            TaskFilter.WORK_HIGH -> tasks.filter { it.category == TaskCategory.WORK && it.priority == TaskPriority.HIGH }
            TaskFilter.WORK_MEDIUM -> tasks.filter { it.category == TaskCategory.WORK && it.priority == TaskPriority.MEDIUM }
            TaskFilter.FUN -> tasks.filter { it.category == TaskCategory.FUN }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineEntity>> = routineDao.getAllRoutines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Çakışma Kontrolü (Overlap Detection):
     * Verilen tarih/saatte herhangi bir Rutin veya başka bir Görev var mı kontrol eder.
     * Çakışma varsa kullanıcıya gösterilecek hata mesajını döner, yoksa null döner.
     */
    fun checkOverlap(dueDateTimeMillis: Long, taskDurationMinutes: Int = 30): String? {
        val targetCal = Calendar.getInstance().apply { timeInMillis = dueDateTimeMillis }
        val targetDayOfWeek = targetCal.get(Calendar.DAY_OF_WEEK)
        val targetHour = targetCal.get(Calendar.HOUR_OF_DAY)
        val targetMinute = targetCal.get(Calendar.MINUTE)

        // 1. Haftalık Rutinlerle Çakışma Kontrolü
        val currentRoutines = routines.value
        for (routine in currentRoutines) {
            if (routine.overlapsWith(targetDayOfWeek, targetHour, targetMinute, taskDurationMinutes)) {
                return "⚠️ Çakışma Hatası (Tasks are overlapping)!\n\nBu saatte zaten bir rutininiz var:\n'${routine.title}' (${routine.formattedTimeRange})\n\nLütfen farklı bir saat seçin."
            }
        }

        // 2. Diğer Tamamlanmamış Görevlerle Çakışma Kontrolü (±15 dakika aralığında)
        val currentTasks = filteredTasks.value.filter { !it.isCompleted }
        for (task in currentTasks) {
            val taskCal = Calendar.getInstance().apply { timeInMillis = task.dueDateTimeMillis }
            val sameDay = targetCal.get(Calendar.YEAR) == taskCal.get(Calendar.YEAR) &&
                    targetCal.get(Calendar.DAY_OF_YEAR) == taskCal.get(Calendar.DAY_OF_YEAR)

            if (sameDay) {
                val diffMinutes = Math.abs(dueDateTimeMillis - task.dueDateTimeMillis) / (60 * 1000)
                if (diffMinutes < 15) {
                    return "⚠️ Çakışma Hatası (Tasks are overlapping)!\n\nBu saatte '${task.title}' isimli başka bir göreviniz var.\n\nLütfen farklı bir saat seçin."
                }
            }
        }

        return null
    }

    fun addTask(
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateTimeMillis: Long,
        reminderLeadMinutes: Int
    ) {
        viewModelScope.launch {
            val task = TaskEntity(
                title = title.trim(),
                description = description.trim(),
                category = category,
                priority = priority,
                dueDateTimeMillis = dueDateTimeMillis,
                reminderLeadMinutes = reminderLeadMinutes,
                isCompleted = false
            )
            val generatedId = taskDao.insertTask(task)
            val savedTask = task.copy(id = generatedId)

            AlarmScheduler.scheduleTaskReminder(getApplication(), savedTask)
        }
    }

    fun addRoutine(
        title: String,
        description: String,
        category: TaskCategory,
        daysOfWeek: List<Int>,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            val routine = RoutineEntity(
                title = title.trim(),
                description = description.trim(),
                category = category,
                daysOfWeek = daysOfWeek.joinToString(","),
                startHour = startHour,
                startMinute = startMinute,
                durationMinutes = durationMinutes
            )
            routineDao.insertRoutine(routine)
        }
    }

    fun deleteRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            routineDao.deleteRoutine(routine)
        }
    }

    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch {
            val newCompleted = !task.isCompleted
            taskDao.setTaskCompleted(task.id, newCompleted)

            if (newCompleted) {
                AlarmScheduler.cancelTaskReminder(getApplication(), task.id)
            } else {
                AlarmScheduler.scheduleTaskReminder(getApplication(), task.copy(isCompleted = false))
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            AlarmScheduler.cancelTaskReminder(getApplication(), task.id)
            taskDao.deleteTask(task)
        }
    }

    fun setFilter(filter: TaskFilter) {
        selectedFilter.value = filter
    }
}
