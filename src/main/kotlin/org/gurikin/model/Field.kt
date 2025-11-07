package org.gurikin.model

data class Field(
    val name: String,
    val type: String,
    val isComplex: Boolean = false,
    val nestedDto: DtoModel? = null
)