package org.gurikin.model

data class SavedFieldMapping(
    val sourceField: SavedField,
    val targetField: SavedField,
    val mappingLogic: String = "",
    val sourcePath: String,
    val targetPath: String,
)

fun SavedFieldMapping.toFieldMapping() =
    FieldMapping(
        sourceField = this.sourceField.toField(),
        targetField = this.targetField.toField(),
        mappingLogic = this.mappingLogic,
        sourcePath = this.sourcePath,
        targetPath = this.targetPath,
    )

fun FieldMapping.toSavedFieldMapping() =
    SavedFieldMapping(
        sourceField = this.sourceField.toSavedField(),
        targetField = this.targetField.toSavedField(),
        mappingLogic = this.mappingLogic,
        sourcePath = this.sourcePath,
        targetPath = this.targetPath,
    )