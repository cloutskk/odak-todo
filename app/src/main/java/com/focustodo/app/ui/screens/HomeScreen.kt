package com.focustodo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focustodo.app.ui.components.AddTaskDialog
import com.focustodo.app.ui.components.RoutineCard
import com.focustodo.app.ui.components.TaskCard
import com.focustodo.app.ui.theme.*
import com.focustodo.app.viewmodel.TaskViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.filteredTasks.collectAsState()
    val routines by viewModel.routines.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val todayCalendar = remember { Calendar.getInstance() }
    val todayDayOfWeek = todayCalendar.get(Calendar.DAY_OF_WEEK)

    val tomorrowCalendar = remember {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    }
    val tomorrowDayOfWeek = tomorrowCalendar.get(Calendar.DAY_OF_WEEK)

    // Görevleri günlere göre filtreleme
    val todayTasks = remember(tasks) {
        tasks.filter { !it.isCompleted && isToday(it.dueDateTimeMillis) }
    }
    val tomorrowTasks = remember(tasks) {
        tasks.filter { !it.isCompleted && isTomorrow(it.dueDateTimeMillis) }
    }
    val otherTasks = remember(tasks) {
        tasks.filter { !it.isCompleted && !isToday(it.dueDateTimeMillis) && !isTomorrow(it.dueDateTimeMillis) }
    }
    val completedTasks = remember(tasks) {
        tasks.filter { it.isCompleted }
    }

    // Bugün ve Yarın gerçekleşecek rutinler
    val todayRoutines = remember(routines) {
        routines.filter { it.occursOn(todayDayOfWeek) }
    }
    val tomorrowRoutines = remember(routines) {
        routines.filter { it.occursOn(tomorrowDayOfWeek) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Görevler & Rutinler",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Tüm Listeler",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menü",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Ara",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeaderBlue
                )
            )
        },
        floatingActionButton = {
            // Tek ekleme butonu (Görev veya Rutin ekleme)
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = HeaderBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .size(64.dp)
                    .padding(4.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ekle",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BackgroundLightBlue)
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 90.dp)
            ) {
                // 1. BÖLÜM: BUGÜN (Görevler + Bugünün Rutinleri)
                item {
                    SectionHeader(title = "Bugün")
                }
                if (todayTasks.isEmpty() && todayRoutines.isEmpty()) {
                    item {
                        EmptySectionCard(message = "Yapacak bir şey yok")
                    }
                } else {
                    // Bugünün Rutinleri
                    items(todayRoutines, key = { "routine_today_${it.id}" }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onDelete = { viewModel.deleteRoutine(routine) }
                        )
                    }
                    // Bugünün Görevleri
                    items(todayTasks, key = { "task_${it.id}" }) { task ->
                        TaskCard(
                            task = task,
                            onToggleComplete = { viewModel.toggleTaskComplete(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }

                // 2. BÖLÜM: YARIN (Görevler + Yarının Rutinleri)
                if (tomorrowTasks.isNotEmpty() || tomorrowRoutines.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        SectionHeader(title = "Yarın")
                    }
                    items(tomorrowRoutines, key = { "routine_tomorrow_${it.id}" }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onDelete = { viewModel.deleteRoutine(routine) }
                        )
                    }
                    items(tomorrowTasks, key = { "task_${it.id}" }) { task ->
                        TaskCard(
                            task = task,
                            onToggleComplete = { viewModel.toggleTaskComplete(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }

                // 3. BÖLÜM: DİĞER / GELECEK GÖREVLER
                if (otherTasks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        SectionHeader(title = "Diğer Tarihler")
                    }
                    items(otherTasks, key = { "task_${it.id}" }) { task ->
                        TaskCard(
                            task = task,
                            onToggleComplete = { viewModel.toggleTaskComplete(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }

                // 4. BÖLÜM: HAFTALIK SABİT RUTİNLER LİSTESİ (Tabloda Gör)
                if (routines.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        SectionHeader(title = "Haftalık Sabit Rutinler (${routines.size})")
                    }
                    items(routines, key = { "all_routine_${it.id}" }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onDelete = { viewModel.deleteRoutine(routine) }
                        )
                    }
                }

                // 5. BÖLÜM: TAMAMLANANLAR
                if (completedTasks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        SectionHeader(title = "Tamamlananlar (${completedTasks.size})")
                    }
                    items(completedTasks, key = { "completed_${it.id}" }) { task ->
                        TaskCard(
                            task = task,
                            onToggleComplete = { viewModel.toggleTaskComplete(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }

    // Tekli Ekleme Sekmesi (Görev veya Rutin Ekleme + Çakışma Kontrolü)
    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onCheckOverlap = { dueMillis ->
                viewModel.checkOverlap(dueMillis)
            },
            onSaveTask = { title, description, category, priority, dueDateTime, leadMinutes ->
                viewModel.addTask(title, description, category, priority, dueDateTime, leadMinutes)
            },
            onSaveRoutine = { title, description, category, days, startH, startM, duration ->
                viewModel.addRoutine(title, description, category, days, startH, startM, duration)
            }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = SectionHeaderBlue,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}

@Composable
fun EmptySectionCard(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = CardWhite.copy(alpha = 0.85f),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                fontSize = 14.sp,
                color = TextMuted,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = TextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun isToday(dueMillis: Long): Boolean {
    val taskCal = Calendar.getInstance().apply { timeInMillis = dueMillis }
    val nowCal = Calendar.getInstance()
    return taskCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            taskCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
}

private fun isTomorrow(dueMillis: Long): Boolean {
    val taskCal = Calendar.getInstance().apply { timeInMillis = dueMillis }
    val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    return taskCal.get(Calendar.YEAR) == tomorrowCal.get(Calendar.YEAR) &&
            taskCal.get(Calendar.DAY_OF_YEAR) == tomorrowCal.get(Calendar.DAY_OF_YEAR)
}
