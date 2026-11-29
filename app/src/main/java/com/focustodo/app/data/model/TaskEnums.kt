package com.focustodo.app.data.model

enum class TaskCategory(val displayName: String) {
    WORK("İş"),
    FUN("Eğlence")
}

enum class TaskPriority(val displayName: String) {
    HIGH("Yüksek"),
    MEDIUM("Orta"),
    NORMAL("Normal")
}
