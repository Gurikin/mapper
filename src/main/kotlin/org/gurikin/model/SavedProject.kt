package org.gurikin.model

// Модель для сохранения проекта
data class SavedProject(
    val mappings: List<SavedMapping>,
    val packageName: String,
    val sourceDtoName: String,
    val targetDtoName: String
)