package org.gurikin.util

object FieldPathHelper {

    // Создание пути для поля
    fun createFieldPath(parentPath: String?, fieldName: String): String {
        return if (parentPath.isNullOrEmpty()) {
            fieldName
        } else {
            "$parentPath.$fieldName"
        }
    }

    // Разбор пути на компоненты
    fun parsePath(path: String): List<String> {
        return path.split(".").filter { it.isNotEmpty() }
    }

    // Получение имени поля из пути
    fun getFieldNameFromPath(path: String): String {
        return parsePath(path).lastOrNull() ?: ""
    }

    // Получение родительского пути
    fun getParentPath(path: String): String? {
        val parts = parsePath(path)
        return if (parts.size > 1) {
            parts.dropLast(1).joinToString(".")
        } else {
            null
        }
    }

    // Проверка, является ли путь вложенным
    fun isNestedPath(path: String): Boolean {
        return parsePath(path).size > 1
    }
}