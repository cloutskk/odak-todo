package com.focustodo.app.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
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
            // Varsayılan olarak 2 saat sonrasına ayarla
            add(Calendar.HOUR_OF_DAY, 2)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TaskCategory.WORK) }
    var selectedPriority by remember { mutableStateOf(TaskPriority.HIGH) }

    // Kullanıcının özellikle istediği: "standart olarak 1 saat olsun" (60 dakika)
    var selectedLeadMinutes by remember { mutableIntStateOf(60) }
    var selectedDateTimeMillis by remember { mutableLongStateOf(calendar.timeInMillis) }

    var isTitleError by remember { mutableStateOf(false) }

    val leadOptions = listOf(
        0 to "Tam vaktinde",
        15 to "15 dakika önce",
        30 to "30 dakika önce",
        60 to "1 saat önce (Standart)",
        120 to "2 saat önce",
        1440 to "1 gün önce"
    )

    fun showDatePicker() {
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

    fun showTimePicker() {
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

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale("tr", "TR")) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale("tr", "TR")) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Yeni Görev Ekle",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Başlık
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("Görev Başlığı (Örn: Proje Toplantısı)") },
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) Text("Görev başlığı boş bırakılamaz")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Açıklama
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Açıklama / Notlar (İsteğe bağlı)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Kategori Seçimi (İş vs Eğlence)
                Text(
                    text = "Kategori",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedCategory == TaskCategory.WORK,
                        onClick = { selectedCategory = TaskCategory.WORK },
                        label = { Text("💼 İş") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedCategory == TaskCategory.FUN,
                        onClick = { selectedCategory = TaskCategory.FUN },
                        label = { Text("🎉 Eğlence") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Eğer İş kategorisi seçiliyse: Öncelik Derecesi
                if (selectedCategory == TaskCategory.WORK) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "İş Öncelik Derecesi",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                // Görev Zamanı (Tarih ve Saat)
                Text(
                    text = "Görev Başlama Zamanı",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedCard(
                        modifier = Modifier
                            .weight(1.2f)
                            .clickable { showDatePicker() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = dateFormatter.format(Date(selectedDateTimeMillis)),
                                fontSize = 14.sp
                            )
                        }
                    }
                    OutlinedCard(
                        modifier = Modifier
                            .weight(0.8f)
                            .clickable { showTimePicker() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = timeFormatter.format(Date(selectedDateTimeMillis)),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Önceden Uyarı / Hatırlatıcı Seçimi (Standart 1 saat önce)
                Text(
                    text = "Kalıcı Bildirim Ne Zaman Gelsin?",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Görev vaktinden önce ekrana düşer ve kaydırılarak silinemez.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    leadOptions.forEach { (minutes, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedLeadMinutes = minutes }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedLeadMinutes == minutes),
                                onClick = { selectedLeadMinutes = minutes }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = if (selectedLeadMinutes == minutes) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedLeadMinutes == minutes) PrimaryBlue else MaterialTheme.colorScheme.onSurface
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
                        Text("İptal")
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
                        }
                    ) {
                        Text("Görevi Kaydet")
                    }
                }
            }
        }
    }
}
