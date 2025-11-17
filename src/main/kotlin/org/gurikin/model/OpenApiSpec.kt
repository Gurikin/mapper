package org.gurikin.model

// Модель для хранения спецификации OpenAPI
data class OpenApiSpec(
    val openapi: String?,
    val info: Map<String, Any>?,
    val paths: Map<String, Any>?,
    val components: Components
)