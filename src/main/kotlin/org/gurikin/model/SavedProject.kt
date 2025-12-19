package org.gurikin.model

// Модель для сохранения проекта
data class SavedProject(
    val mappings: List<SavedFieldMapping>,
    val packageName: String,
    val sourceDto: SavedDtoModel,
    val targetDto: SavedDtoModel
)