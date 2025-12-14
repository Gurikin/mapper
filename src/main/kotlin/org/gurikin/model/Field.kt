package org.gurikin.model

data class Field(
    val name: String,
    val type: String,
    val complex: Boolean = false,
    val required: Boolean? = false,
    val nestedDto: DtoModel? = null,
)