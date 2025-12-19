package org.gurikin.ui

import javafx.scene.control.TreeItem
import org.gurikin.model.Field

class FieldTreeItem(
    val field: Field,
    val isRoot: Boolean = false,
    displayText: String = ""
) : TreeItem<String>(displayText) {

    private var childrenLoaded = false

    init {
        // Устанавливаем отображаемый текст
        value = if (isRoot) field.name else "${field.name}: ${field.type}"

        // Если поле сложное (имеет вложенный DTO), добавляем заглушку для отображения значка раскрытия
        if (field.complex && field.nestedDto != null) {
            children.add(createLoadingItem())
        }
    }

    override fun isLeaf(): Boolean {
        // Если это корневой элемент, он не лист
        if (isRoot) return false
        // Если поле простое (не complex) или не имеет вложенного DTO, то это лист
        return !field.complex || field.nestedDto == null
    }

    fun loadChildren() {
        if (!childrenLoaded && field.complex && field.nestedDto != null) {
            children.clear()

            // Добавляем все поля из вложенного DTO
            field.nestedDto?.fields?.forEach { nestedField ->
                val nestedItem = FieldTreeItem(nestedField)
                children.add(nestedItem)
            }

            childrenLoaded = true
        }
    }

    private fun createLoadingItem(): TreeItem<String> {
        return TreeItem("Загрузка...")
    }

    // Метод для получения полного пути до поля
    fun getFieldPath(): String {
        val parentPath = (parent as? FieldTreeItem)?.getFieldPath()
        return if (parentPath != null && parentPath.isNotEmpty()) {
            "$parentPath.${field.name}"
        } else {
            field.name
        }
    }
}