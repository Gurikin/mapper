package org.gurikin.model

data class SavedField(
    val name: String = "",
    val type: String = "",
    val complex: Boolean = false,
    val nestedDto: SavedDtoModel? = null,
    val path: String = "",
    val required: Boolean? = false,
)

fun SavedField.toField(): Field =
    Field(
        name = this.name,
        type = this.type,
        complex = this.complex,
        nestedDto = this.nestedDto?.toDtoModel(),
        path = this.path,
        required = this.required,
    )

fun Field.toSavedField(): SavedField =
    SavedField(
        name = this.name,
        type = this.type,
        complex = this.complex,
        nestedDto = this.nestedDto?.toSavedDtoModel(),
        path = this.path,
        required = this.required,
    )