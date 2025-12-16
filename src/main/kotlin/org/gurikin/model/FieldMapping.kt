package org.gurikin.model

import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import tornadofx.getValue
import tornadofx.setValue

class FieldMapping {
    val sourceFieldProperty = SimpleObjectProperty<Field>()
    var sourceField: Field by sourceFieldProperty

    val targetFieldProperty = SimpleObjectProperty<Field>()
    var targetField: Field by targetFieldProperty

    val mappingLogicProperty = SimpleStringProperty("")
    var mappingLogic: String by mappingLogicProperty

    // Новое поле: путь исходного поля (для вложенных структур)
    val sourcePathProperty = SimpleStringProperty("")
    var sourcePath: String by sourcePathProperty

    // Новое поле: путь целевого поля (для вложенных структур)
    val targetPathProperty = SimpleStringProperty("")
    var targetPath: String by targetPathProperty

    constructor(
        sourceField: Field,
        targetField: Field,
        mappingLogic: String = "",
        sourcePath: String = "",
        targetPath: String = ""
    ) {
        this.sourceField = sourceField
        this.targetField = targetField
        this.mappingLogic = mappingLogic
        this.sourcePath = sourcePath
        this.targetPath = targetPath
    }

    constructor(mapping: FieldMapping) : this(
        sourceField = Field(mapping.sourceField),
        targetField = Field(mapping.targetField),
        mappingLogic = mapping.mappingLogic,
        sourcePath = mapping.sourcePath,
        targetPath = mapping.targetPath
    )

    // Метод для валидации маппинга
    fun isValid(): Boolean {
        return sourcePath.isNotEmpty() && targetPath.isNotEmpty()
    }

    // Метод для получения отображаемого имени исходного поля
    fun getSourceDisplayName(): String {
        return sourceField.let { "${it.getFullPath()}: ${it.type}" }
    }

    // Метод для получения отображаемого имени целевого поля
    fun getTargetDisplayName(): String {
        return targetField.let { "${it.getFullPath()}: ${it.type}" }
    }
}