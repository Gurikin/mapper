package org.gurikin.model

import javafx.beans.property.SimpleBooleanProperty
import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import tornadofx.*

class Field {
    val nameProperty = SimpleStringProperty()
    var name: String by nameProperty

    val typeProperty = SimpleStringProperty()
    var type: String by typeProperty

    val complexProperty = SimpleBooleanProperty(false)
    var complex: Boolean by complexProperty

    // Новое поле: вложенный DTO для сложных типов
    val nestedDtoProperty = SimpleObjectProperty<DtoModel?>()
    var nestedDto: DtoModel? by nestedDtoProperty

    // Новое поле: путь до поля (например, "user.address.city")
    val pathProperty = SimpleStringProperty()
    var path: String by pathProperty

    val requiredProperty = SimpleBooleanProperty(false)
    var required: Boolean? by requiredProperty

    constructor(
        name: String = "",
        type: String = "",
        path: String = "",
        complex: Boolean = false,
        nestedDto: DtoModel? = null,
        required: Boolean? = false,
    ) {
        this.name = name
        this.type = type
        this.complex = complex
        this.nestedDto = nestedDto
        this.path = path.ifEmpty { name }
        this.required = required
    }

    // Метод для получения полного пути (включая родительские пути)
    fun getFullPath(): String {
        return if (path.contains(".")) {
            path
        } else {
            name
        }
    }

    // Метод для создания копии с обновленным путем
    fun withParentPath(parentPath: String): Field {
        val newPath = if (parentPath.isEmpty()) name else "$parentPath.$name"
        return Field(
            name = name,
            type = type,
            complex = complex,
            nestedDto = nestedDto?.withParentPath(newPath),
            path = newPath
        )
    }
}

fun Field.copy(): Field {
    return Field(
        name = this.name,
        type = this.type,
        path = this.path,
        complex = this.complex,
        nestedDto = this.nestedDto,
        required = this.required
    )
}