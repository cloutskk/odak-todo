package com.focustodo.app.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateTimeMillis: Long,
        reminderLeadMinutes: Int
    ) -> Unit
) {
    val context = LocalContext.current
    val calendar = remember {
        Calendar.getInstance().apply {
            // Varsayılan olarak bugünün bir sonraki saatine ayarla
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TaskCategory.WORK) }
    var selectedPriority by remember { mutableStateOf(TaskPriority.HIGH) }

    // Kullanıcının belirttiği: standart 1 saat önce (60 dakika)
    var selectedLeadMinutes by remember { mutableIntStateOf(60) }
    var selectedDateTimeMillis by remember { mutableLongStateOf(calendar.timeInMillis) }
    var isTitleError by remember { mutableStateOf(false) }

    val leadOptions = listOf(
        15 to "15 dk önce",
        30 to "30 dk önce",
        60 to "1 saat önce (Standart)",
        120 to "2 saat önce",
        0 to "Tam vaktinde"
    )

    fun pickDate() {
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
            },
            currentCal.get(Calendar.YEAR),
            currentCal.get(Calendar.MONTH),
            currentCal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun pickTime() {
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
            },
            currentCal.get(Calendar.HOUR_OF_DAY),
            currentCal.get(Calendar.MINUTE),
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
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Başlık
                Text(
                    text = "Yeni Görev Ekle",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeaderBlue
                )
                Text(
                    text = "Görevin türünü, saatini ve bildirim süresini belirleyin",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Görev Adı Girişi
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    placeholder = { Text("Ne yapacaksınız? (Örn: Çamaşır makinesi)") },
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) Text("Görev adı boş bırakılamaz", color = HighPriorityRed)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HeaderBlue,
                        unfocusedBorderColor = Color(0xFFCFD8DC)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 1. Görevin Türü (Kategori)
                Text(
                    text = "Görevin Türü",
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
                        label = { Text("🎉 Eğlence") },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FunCategoryPurpleBg,
                            selectedLabelColor = FunCategoryPurple
                        )
                    )
                }

                // İş seçiliyse Öncelik Seviyesi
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

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Görevin Tarihi ve Saati
                Text(
                    text = "Görev Tarihi ve Saati",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Hızlı Gün Seçimi (Bugün, Yarın, Özel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Bugün butonu
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                val currentHours = Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
                                set(Calendar.HOUR_OF_DAY, currentHours.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, currentHours.get(Calendar.MINUTE))
                            }
                            selectedDateTimeMillis = cal.timeInMillis
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text("Bugün", fontSize = 12.sp)
                    }

                    // Yarın butonu
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                add(Calendar.DAY_OF_YEAR, 1)
                                val currentHours = Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
                                set(Calendar.HOUR_OF_DAY, currentHours.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, currentHours.get(Calendar.MINUTE))
                            }
                            selectedDateTimeMillis = cal.timeInMillis
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text("Yarın", fontSize = 12.sp)
                    }

                    // Tarih Seç Butonu
                    OutlinedButton(
                        onClick = { pickDate() },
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

                // Seçilen Tarih & Saat Kartı
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BackgroundLightBlue)
                        .clickable { pickTime() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = HeaderBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateFormatter.format(Date(selectedDateTimeMillis)),
                            fontSize = 12.sp,
                            color = TextDark
                        )
                        Text(
                            text = "Saat: ${timeFormatter.format(Date(selectedDateTimeMillis))} (Değiştirmek için dokunun)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeaderBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Önceden Uyarı / Bildirim Zamanı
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

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    leadOptions.forEach { (minutes, label) ->
                        val isSelected = selectedLeadMinutes == minutes
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedLeadMinutes = minutes }
                                .background(if (isSelected) HeaderBlue.copy(alpha = 0.08f) else Color.Transparent)
                                .padding(vertical = 4.dp, horizontal = 6.dp),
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
                            } else {
                                onSave(
                                    title,
                                    description,
                                    selectedCategory,
                                    if (selectedCategory == TaskCategory.WORK) selectedPriority else TaskPriority.NORMAL,
                                    selectedDateTimeMillis,
                                    selectedLeadMinutes
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Görevi Kaydet", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
