package com.focustodo.app.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.focustodo.app.data.model.TaskCategory
import com.focustodo.app.data.model.TaskPriority
import com.focustodo.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

enum class AddMode {
    TASK,    // Normal Görev
    ROUTINE  // Haftalık Rutin (Örn: Her Pzt & Per 19:00 Bisiklet Antrenmanı)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onCheckOverlap: (dueDateTimeMillis: Long) -> String?,
    onSaveTask: (
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateTimeMillis: Long,
        reminderLeadMinutes: Int
    ) -> Unit,
    onSaveRoutine: (
        title: String,
        description: String,
        category: TaskCategory,
        daysOfWeek: List<Int>,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int
    ) -> Unit
) {
    val context = LocalContext.current
    var addMode by remember { mutableStateOf(AddMode.TASK) }

    // Ortak Alanlar
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TaskCategory.WORK) }
    var isTitleError by remember { mutableStateOf(false) }
    var overlapErrorMessage by remember { mutableStateOf<String?>(null) }

    // --- GÖREV ALANLARI ---
    var selectedPriority by remember { mutableStateOf(TaskPriority.HIGH) }
    var selectedLeadMinutes by remember { mutableIntStateOf(60) } // Standart 1 saat önce

    val initialCalendar = remember {
        Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
    }
    var selectedDateTimeMillis by remember { mutableLongStateOf(initialCalendar.timeInMillis) }

    // --- RUTİN ALANLARI ---
    // Varsayılan: Pazartesi ve Perşembe
    var selectedDays by remember { mutableStateOf(setOf(Calendar.MONDAY, Calendar.THURSDAY)) }
    var routineStartHour by remember { mutableIntStateOf(19) }
    var routineStartMinute by remember { mutableIntStateOf(0) }
    var routineDurationMinutes by remember { mutableIntStateOf(60) } // 1 saat

    val leadOptions = listOf(
        15 to "15 dk önce",
        30 to "30 dk önce",
        60 to "1 saat önce (Standart)",
        120 to "2 saat önce",
        0 to "Tam vaktinde"
    )

    val weekDays = listOf(
        Calendar.MONDAY to "Pzt",
        Calendar.TUESDAY to "Sal",
        Calendar.WEDNESDAY to "Çar",
        Calendar.THURSDAY to "Per",
        Calendar.FRIDAY to "Cum",
        Calendar.SATURDAY to "Cmt",
        Calendar.SUNDAY to "Paz"
    )

    fun pickTaskDate() {
        val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = selectedDateTimeMillis
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                selectedDateTimeMillis = newCal.timeInMillis
                overlapErrorMessage = null
            },
            currentCal.get(Calendar.YEAR),
            currentCal.get(Calendar.MONTH),
            currentCal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun pickTaskTime() {
        val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = selectedDateTimeMillis
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                }
                selectedDateTimeMillis = newCal.timeInMillis
                overlapErrorMessage = null
            },
            currentCal.get(Calendar.HOUR_OF_DAY),
            currentCal.get(Calendar.MINUTE),
            true
        ).show()
    }

    fun pickRoutineTime() {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                routineStartHour = hourOfDay
                routineStartMinute = minute
            },
            routineStartHour,
            routineStartMinute,
            true
        ).show()
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMMM yyyy, EEEE", Locale("tr", "TR")) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale("tr", "TR")) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Üst Başlık ve Mod Değiştirici (Görev vs Rutin)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BackgroundLightBlue)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabButton(
                        title = "📌 Görev Ekle",
                        isSelected = addMode == AddMode.TASK,
                        modifier = Modifier.weight(1f)
                    ) {
                        addMode = AddMode.TASK
                        overlapErrorMessage = null
                    }
                    TabButton(
                        title = "🔄 Haftalık Rutin",
                        isSelected = addMode == AddMode.ROUTINE,
                        modifier = Modifier.weight(1f)
                    ) {
                        addMode = AddMode.ROUTINE
                        selectedCategory = TaskCategory.FUN
                        overlapErrorMessage = null
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Çakışma Uyarısı Bildirimi (Tasks are overlapping error)
                if (overlapErrorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = HighPriorityRedBg
                        ),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HighPriorityRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Hata",
                                tint = HighPriorityRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = overlapErrorMessage ?: "",
                                fontSize = 12.sp,
                                color = HighPriorityRed,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Başlık Girişi
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    placeholder = {
                        Text(
                            if (addMode == AddMode.TASK) "Görev Adı (Örn: Çamaşır makinesi)"
                            else "Rutin Adı (Örn: Bisiklet takımı ile antrenman)"
                        )
                    },
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) Text("Başlık boş bırakılamaz", color = HighPriorityRed)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HeaderBlue,
                        unfocusedBorderColor = Color(0xFFCFD8DC)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Kategori Seçimi (İş vs Eğlence)
                Text(
                    text = "Tür / Kategori",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == TaskCategory.WORK,
                        onClick = { selectedCategory = TaskCategory.WORK },
                        label = { Text("💼 İş") },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HeaderBlue.copy(alpha = 0.15f),
                            selectedLabelColor = HeaderBlue
                        )
                    )
                    FilterChip(
                        selected = selectedCategory == TaskCategory.FUN,
                        onClick = { selectedCategory = TaskCategory.FUN },
                        label = { Text("🎉 Eğlence / Spor") },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FunCategoryPurpleBg,
                            selectedLabelColor = FunCategoryPurple
                        )
                    )
                }

                // ==================== 1. MOD: NORMAL GÖREV ====================
                if (addMode == AddMode.TASK) {
                    if (selectedCategory == TaskCategory.WORK) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedPriority == TaskPriority.HIGH,
                                onClick = { selectedPriority = TaskPriority.HIGH },
                                label = { Text("🔴 Yüksek Öncelik") },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HighPriorityRedBg,
                                    selectedLabelColor = HighPriorityRed
                                )
                            )
                            FilterChip(
                                selected = selectedPriority == TaskPriority.MEDIUM,
                                onClick = { selectedPriority = TaskPriority.MEDIUM },
                                label = { Text("🟡 Orta Öncelik") },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MediumPriorityAmberBg,
                                    selectedLabelColor = MediumPriorityAmber
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Görev Tarihi ve Saati",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply {
                                    val current = Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
                                    set(Calendar.HOUR_OF_DAY, current.get(Calendar.HOUR_OF_DAY))
                                    set(Calendar.MINUTE, current.get(Calendar.MINUTE))
                                }
                                selectedDateTimeMillis = cal.timeInMillis
                                overlapErrorMessage = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("Bugün", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply {
                                    add(Calendar.DAY_OF_YEAR, 1)
                                    val current = Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
                                    set(Calendar.HOUR_OF_DAY, current.get(Calendar.HOUR_OF_DAY))
                                    set(Calendar.MINUTE, current.get(Calendar.MINUTE))
                                }
                                selectedDateTimeMillis = cal.timeInMillis
                                overlapErrorMessage = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("Yarın", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { pickTaskDate() },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.3f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tarih Seç", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Tarih & Saat Seçimi Kartı
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BackgroundLightBlue)
                            .clickable { pickTaskTime() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = HeaderBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dateFormatter.format(Date(selectedDateTimeMillis)), fontSize = 12.sp, color = TextDark)
                            Text(
                                "Saat: ${timeFormatter.format(Date(selectedDateTimeMillis))} (Değiştirmek için dokunun)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = HeaderBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kalıcı Bildirim Önceden Uyarı Zamanı
                    Text(
                        text = "Kalıcı Bildirim Ne Zaman Gelsin?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    Text(
                        text = "Görev saatinden önce ekrana düşer ve kaydırılarak silinemez.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        leadOptions.forEach { (minutes, label) ->
                            val isSelected = selectedLeadMinutes == minutes
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedLeadMinutes = minutes }
                                    .background(if (isSelected) HeaderBlue.copy(alpha = 0.08f) else Color.Transparent)
                                    .padding(vertical = 3.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedLeadMinutes = minutes },
                                    colors = RadioButtonDefaults.colors(selectedColor = HeaderBlue)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) HeaderBlue else TextDark
                                )
                            }
                        }
                    }
                }

                // ==================== 2. MOD: HAFTALIK RUTİN ====================
                if (addMode == AddMode.ROUTINE) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Hangi Günlerde Tekrarlansın?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Haftanın Günleri (Pzt, Sal, Çar, Per, Cum, Cmt, Paz)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEach { (calDay, dayName) ->
                            val isSelected = selectedDays.contains(calDay)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) HeaderBlue else Color(0xFFECEFF1))
                                    .clickable {
                                        selectedDays = if (isSelected) {
                                            if (selectedDays.size > 1) selectedDays - calDay else selectedDays
                                        } else {
                                            selectedDays + calDay
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Başlangıç Saati
                    Text(
                        text = "Başlangıç Saati ve Süre",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BackgroundLightBlue)
                            .clickable { pickRoutineTime() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = HeaderBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Başlangıç Saati (Dokunarak Değiştir)", fontSize = 11.sp, color = TextMuted)
                            Text(
                                String.format("%02d:%02d", routineStartHour, routineStartMinute),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HeaderBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Süre Seçenekleri (30 dk, 60 dk, 90 dk, 120 dk)
                    Text(
                        text = "Antrenman / Rutin Süresi",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(45 to "45 dk", 60 to "60 dk", 90 to "90 dk", 120 to "2 saat").forEach { (duration, label) ->
                            FilterChip(
                                selected = routineDurationMinutes == duration,
                                onClick = { routineDurationMinutes = duration },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HeaderBlue.copy(alpha = 0.15f),
                                    selectedLabelColor = HeaderBlue
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Butonlar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("İptal", color = TextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                isTitleError = true
                                return@Button
                            }

                            if (addMode == AddMode.TASK) {
                                // ÇAKIŞMA KONTROLÜ (OVERLAP CHECK)
                                val overlapError = onCheckOverlap(selectedDateTimeMillis)
                                if (overlapError != null) {
                                    // Tasks are overlapping! Kaydetmeyi durdur ve ekranda kırmızı uyarı göster!
                                    overlapErrorMessage = overlapError
                                    return@Button
                                }

                                onSaveTask(
                                    title,
                                    description,
                                    selectedCategory,
                                    if (selectedCategory == TaskCategory.WORK) selectedPriority else TaskPriority.NORMAL,
                                    selectedDateTimeMillis,
                                    selectedLeadMinutes
                                )
                                onDismiss()
                            } else {
                                onSaveRoutine(
                                    title,
                                    description,
                                    selectedCategory,
                                    selectedDays.toList(),
                                    routineStartHour,
                                    routineStartMinute,
                                    routineDurationMinutes
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            if (addMode == AddMode.TASK) "Görevi Kaydet" else "Rutini Kaydet",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(
    title: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CardWhite else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) HeaderBlue else TextMuted
        )
    }
}
