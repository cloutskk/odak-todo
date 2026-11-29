package com.focustodo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focustodo.app.TodoApplication
import com.focustodo.app.alarm.AlarmScheduler
import com.focustodo.app.data.model.TaskCategory
import com.focustodo.app.data.model.TaskEntity
import com.focustodo.app.data.model.TaskPriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter(val title: String) {
    ALL("Tümü"),
    WORK_HIGH("İş (Yüksek)"),
    WORK_MEDIUM("İş (Orta)"),
    FUN("Eğlence")
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val taskDao = (application as TodoApplication).database.taskDao()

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

            // Hatırlatıcı alarmını ve kalıcı bildirimini kur
            AlarmScheduler.scheduleTaskReminder(getApplication(), savedTask)
        }
    }

    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch {
            val newCompleted = !task.isCompleted
            taskDao.setTaskCompleted(task.id, newCompleted)

            if (newCompleted) {
                // Görev tamamlandıysa alarmı ve ekrandaki kalıcı bildirimi kaldır
                AlarmScheduler.cancelTaskReminder(getApplication(), task.id)
            } else {
                // Görev yeniden aktifleştirildiyse alarmı tekrar kur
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
