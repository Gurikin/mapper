package org.gurikin.model

data class SavedMapping(
    val targetField: String,
    val sourceField: String,
    val mappingLogic: String
)