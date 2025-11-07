package org.gurikin.model

// Модель для маппинга
data class FieldMapping(
    val sourceField: Field,
    val targetField: Field,
    val mappingLogic: String = ""
)