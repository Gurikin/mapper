package org.gurikin.model

// Модель для DTO
data class DtoModel(
    val name: String,
    val fields: List<Field>,
    val packageName: String = ""
)