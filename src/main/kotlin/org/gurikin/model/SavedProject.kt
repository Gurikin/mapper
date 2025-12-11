package org.gurikin.model

// Модель для сохранения проекта
data class SavedProject(
    val mappings: List<FieldMapping>,
    val packageName: String,
    val sourceDto: DtoModel,
    val targetDto: DtoModel
)