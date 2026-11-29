package com.focustodo.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focustodo.app.data.model.TaskCategory
import com.focustodo.app.data.model.TaskEntity
import com.focustodo.app.data.model.TaskPriority
import com.focustodo.app.ui.theme.*

@Composable
fun TaskCard(
    task: TaskEntity,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = task.isCompleted

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = CardWhite,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Görseldeki gibi sade kare onay kutusu (Square Checkbox)
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(
                        BorderStroke(
                            1.8.dp,
                            if (isCompleted) CompletedGreen else Color(0xFF546E7A)
                        ),
                        RoundedCornerShape(4.dp)
                    )
                    .background(if (isCompleted) CompletedGreen else Color.Transparent)
                    .clickable { onToggleComplete() },
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Tamamlandı",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Görev Bilgileri (Başlık, Tarih, Rozetler)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isCompleted) TextMuted else TextDark,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tarih ve Saat (Görseldeki "Yarın, 10:00" stili)
                    Text(
                        text = task.relativeDueDate,
                        fontSize = 13.sp,
                        color = if (isCompleted) TextMuted else DateBlue,
                        fontWeight = FontWeight.Normal
                    )

                    // Kategori rozeti (Kompakt ve zarif)
                    val (badgeText, badgeColor, badgeBg) = when (task.category) {
                        TaskCategory.WORK -> {
                            when (task.priority) {
                                TaskPriority.HIGH -> Triple("İş - Yüksek", HighPriorityRed, HighPriorityRedBg)
                                TaskPriority.MEDIUM -> Triple("İş - Orta", MediumPriorityAmber, MediumPriorityAmberBg)
                                TaskPriority.NORMAL -> Triple("İş", HeaderBlue, HeaderBlue.copy(alpha = 0.12f))
                            }
                        }
                        TaskCategory.FUN -> Triple("Eğlence", FunCategoryPurple, FunCategoryPurpleBg)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor
                        )
                    }

                    // Önceden bildirim bilgisi (1 saat önce)
                    Text(
                        text = "• ${task.formattedLeadTime} uyarır",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            // Silme ikonu
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Sil",
                    tint = TextMuted.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
