package org.gurikin.model

import com.sun.javafx.collections.ObservableListWrapper

data class SavedDtoModel(
    val name: String = "",
    val fields: List<SavedField> = emptyList(),
    val packageName: String = "",
    val isTopLevel: Boolean = true,
    val parentField: SavedField? = null,
)

fun SavedDtoModel.toDtoModel() =
    DtoModel(
        name = this.name,
        packageName = this.packageName,
        isTopLevel = this.isTopLevel,
        parentField = this.parentField?.toField(),
        fields = ObservableListWrapper(this.fields.map { it.toField() }),
    )

fun DtoModel.toSavedDtoModel() =
    SavedDtoModel(
        name = this.name,
        packageName = this.packageName,
        isTopLevel = this.isTopLevel,
        parentField = this.parentField?.toSavedField(),
        fields = ObservableListWrapper(this.fields.map { it.toSavedField() }),
    )