package org.gurikin.parser

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.parser.OpenAPIV3Parser
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import java.io.File
import kotlin.collections.component1


class OpenApiParser {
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

        val fields = schema.properties.map { (fieldName, property) ->
            val (type, isComplex) = resolveType(property)
            Field(
                name = fieldName,
                type = type,
                complex = isComplex,
                required = resolveRequired(schema, fieldName)
            )
        }

        return DtoModel(name = dtoName, fields = fields)
    }

    private fun resolveType(property: Schema<Any>): Pair<String, Boolean> {
        return when {
            property.`$ref` != null -> {
                val typeName = property.`$ref`.split("/").last()
                typeName to true
            }

            property.type == "object" -> {
                // Для inline объекта не можем дать конкретное имя, поэтому возвращаем "Any"
                "Any" to true
            }

            property.type == "array" -> {
                val items = property.items
                when {
                    items?.`$ref` != null -> {
                        val itemType = items.`$ref`.split("/").last()
                        "List<$itemType>" to true
                    }

                    items?.type == "object" -> {
                        // Массив inline объектов
                        "List<Any>" to true
                    }

                    else -> {
                        val itemType = items?.type ?: "Any"
                        "List<$itemType>" to false
                    }
                }
            }

            else -> (property.type ?: "Any") to false
        }
    }

    private fun resolveRequired(schema: Schema<Any>, fieldName: String): Boolean? {
        if (schema.required.isNullOrEmpty()) {
            return null
        }
        return schema.required.contains(fieldName)
    }
}