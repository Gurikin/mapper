package org.gurikin.model

data class Property(
    val type: String,
    val `$ref`: String? = null,
    val items: Property? = null
)

