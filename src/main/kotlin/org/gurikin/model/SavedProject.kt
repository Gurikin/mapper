package org.gurikin.model

import java.io.Serializable

// Модель для сохранения проекта
data class SavedProject(
    val mappings: List<FieldMapping>,
    val packageName: String,
    val sourceDto: DtoModel,
    val targetDto: DtoModel
): Serializable