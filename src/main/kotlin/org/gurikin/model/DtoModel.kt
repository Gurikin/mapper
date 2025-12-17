package org.gurikin.model

import com.sun.javafx.collections.ObservableListWrapper
import javafx.beans.property.SimpleBooleanProperty
import javafx.beans.property.SimpleListProperty
import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.collections.ObservableList
import tornadofx.*

class DtoModel {
    val nameProperty = SimpleStringProperty()
    var name: String by nameProperty

    val fieldsProperty = SimpleListProperty<Field>()
    var fields: ObservableList<Field> by fieldsProperty

    val packageNameProperty = SimpleStringProperty("")
    var packageName: String by packageNameProperty

    // Новое поле: флаг, указывающий, является ли DTO корневым
    val isTopLevelProperty = SimpleBooleanProperty(true)
    var isTopLevel: Boolean by isTopLevelProperty

    // Новое поле: ссылка на родительское поле (для вложенных DTO)
    val parentFieldProperty = SimpleObjectProperty<Field?>()
    var parentField: Field? by parentFieldProperty

    constructor(
        name: String = "",
        fields: List<Field> = emptyList(),
        packageName: String = "",
        isTopLevel: Boolean = true,
        parentField: Field? = null
    ) {
        this.name = name
        this.fields = ObservableListWrapper(fields.toMutableList())
        this.packageName = packageName
        this.isTopLevel = isTopLevel
        this.parentField = parentField
    }

    constructor(dtoModel: DtoModel) : this(
        name = dtoModel.name,
        fields = dtoModel.fields.map { it.copy() },
        packageName = dtoModel.packageName,
        isTopLevel = dtoModel.isTopLevel,
        parentField = dtoModel.parentField?.copy()
    )

    // Метод для рекурсивного получения всех полей (включая вложенные)
    fun getAllFields(): List<Field> {
        val allFields = mutableListOf<Field>()
        fields.forEach { field ->
            allFields.add(field)
            if (field.complex && field.nestedDto != null) {
                allFields.addAll(field.nestedDto!!.getAllFields().map { nestedField ->
                    nestedField.withParentPath(field.path)
                })
            }
        }
        return allFields
    }

    // Метод для создания копии с обновленными путями
    fun withParentPath(parentPath: String): DtoModel {
        val newFields = fields.map { field ->
            field.withParentPath(parentPath)
        }
        return DtoModel(
            name = name,
            fields = newFields,
            packageName = packageName,
            isTopLevel = isTopLevel,
            parentField = parentField
        )
    }

    // Метод для поиска поля по пути
    fun findFieldByPath(path: String): Field? {
        return getAllFields().find { it.getFullPath() == path }
    }
}