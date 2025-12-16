package org.gurikin.parser

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.parser.OpenAPIV3Parser
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import java.io.File
import javafx.*

class OpenApiParser {
    // Вспомогательный класс для информации о типе
    private data class TypeInfo(
        val typeName: String,
        val isComplex: Boolean,
        val schema: Schema<*>? = null,
        val schemaName: String? = null
    )

    fun parseSpec(file: File): OpenAPI {
        return try {
            OpenAPIV3Parser().readLocation(file.toURI().toString(), null, null).openAPI
        } catch (e: Exception) {
            throw RuntimeException("Ошибка парсинга файла ${file.name}: ${e.message}")
        }
    }

    fun convertToDtoModel(spec: OpenAPI, dtoName: String): DtoModel {
        val schema = spec.components.schemas[dtoName]
            ?: throw IllegalArgumentException("DTO $dtoName не найден в спецификации")

        val cache = mutableMapOf<String, DtoModel>()
        val inProgress = mutableSetOf<String>()

        val dtoModel = convertSchemaToDtoModel(schema, dtoName, spec, cache, inProgress)
        dtoModel.isTopLevel = true
        return dtoModel
    }

    private fun convertSchemaToDtoModel(
        schema: Schema<Any>,
        schemaName: String?,
        spec: OpenAPI,
        cache: MutableMap<String, DtoModel>,
        inProgress: MutableSet<String>
    ): DtoModel {
        // Если схема имеет имя и уже в кэше, возвращаем из кэша
        if (schemaName != null && cache.containsKey(schemaName)) {
            return cache[schemaName]!!
        }

        // Защита от циклических ссылок
        if (schemaName != null && inProgress.contains(schemaName)) {
            // Возвращаем пустой DTO для циклической ссылки
            return DtoModel(
                name = schemaName,
                fields = emptyList(),
                isTopLevel = false
            )
        }

        // Добавляем в набор обрабатываемых схем (если есть имя)
        if (schemaName != null) {
            inProgress.add(schemaName)
        }

        // Создаем новый DTO
        val dtoModel = DtoModel(
            name = schemaName ?: "Anonymous",
            fields = mutableListOf(),
            isTopLevel = false
        )

        // Сохраняем в кэш (если есть имя)
        if (schemaName != null) {
            cache[schemaName] = dtoModel
        }

        // Обрабатываем свойства схемы
        schema.properties?.forEach { (fieldName, property) ->
            val typeInfo = resolveType(property)

            // Определяем, нужно ли создавать вложенный DTO
            val nestedDto: DtoModel? = if (typeInfo.isComplex) {
                val nestedSchema = when {
                    // Ссылка на именованную схему
                    typeInfo.schemaName != null -> spec.components.schemas[typeInfo.schemaName]
                    // Inline схема (объект или массив объектов)
                    typeInfo.schema != null -> typeInfo.schema
                    else -> null
                } as Schema<Any>?

                if (nestedSchema != null) {
                    // Рекурсивно парсим вложенную схему
                    // Для массива объектов парсим схему элемента
                    convertSchemaToDtoModel(
                        nestedSchema,
                        typeInfo.schemaName,
                        spec,
                        cache,
                        inProgress.toMutableSet() // Передаем копию для вложенных вызовов
                    )
                } else {
                    null
                }
            } else {
                null
            }

            val field = Field(
                name = fieldName,
                type = typeInfo.typeName,
                complex = typeInfo.isComplex,
                nestedDto = nestedDto,
                required = resolveRequired(schema, fieldName)
            )

            dtoModel.fields.add(field)
        }

        // Удаляем из набора обрабатываемых схем (если есть имя)
        if (schemaName != null) {
            inProgress.remove(schemaName)
        }

        return dtoModel
    }

    private fun resolveType(property: Schema<Any>): TypeInfo {
        return when {
            // Ссылка на другую схему
            property.`$ref` != null -> {
                val schemaName = property.`$ref`.split("/").last()
                TypeInfo(
                    typeName = schemaName,
                    isComplex = true,
                    schema = null,
                    schemaName = schemaName
                )
            }

            // Inline объект
            property.type == "object" -> {
                TypeInfo(
                    typeName = "Any", // Для inline объектов используем "Any"
                    isComplex = true,
                    schema = property, // Сохраняем inline схему
                    schemaName = null
                )
            }

            // Массив
            property.type == "array" -> {
                val items = property.items
                when {
                    // Массив объектов по ссылке
                    items?.`$ref` != null -> {
                        val itemType = items.`$ref`.split("/").last()
                        TypeInfo(
                            typeName = "List<$itemType>",
                            isComplex = true,
                            schema = items,
                            schemaName = itemType
                        )
                    }
                    // Массив inline объектов
                    items?.type == "object" -> {
                        TypeInfo(
                            typeName = "List<Any>",
                            isComplex = true,
                            schema = items,
                            schemaName = null
                        )
                    }
                    // Массив примитивов
                    else -> {
                        val itemType = items?.type ?: "Any"
                        TypeInfo(
                            typeName = "List<$itemType>",
                            isComplex = false,
                            schema = null,
                            schemaName = null
                        )
                    }
                }
            }

            // Примитивные типы
            else -> {
                TypeInfo(
                    typeName = property.type ?: "Any",
                    isComplex = false,
                    schema = null,
                    schemaName = null
                )
            }
        }
    }

    private fun resolveRequired(schema: Schema<Any>, fieldName: String): Boolean? {
        if (schema.required.isNullOrEmpty()) {
            return null
        }
        return schema.required.contains(fieldName)
    }
}