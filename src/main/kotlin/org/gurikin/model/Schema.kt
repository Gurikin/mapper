package org.gurikin.model

data class Schema(
    val type: String,
    val properties: Map<String, Property>,
    val required: List<String> = emptyList()
)