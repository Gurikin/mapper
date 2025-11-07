package org.gurikin.parser

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import org.gurikin.model.OpenApiSpec
import org.gurikin.model.Property
import java.io.File

class OpenApiParser {
    private val jsonMapper = ObjectMapper().registerKotlinModule()
    private val yamlMapper = ObjectMapper(YAMLFactory()).registerKotlinModule()

    fun parseSpec(file: File): OpenApiSpec {
        return try {
            if (file.extension.lowercase() == "json") {
                jsonMapper.readValue(file, OpenApiSpec::class.java)
            } else {
                yamlMapper.readValue(file, OpenApiSpec::class.java)
            }
        } catch (e: Exception) {
            throw RuntimeException("Ошибка парсинга файла ${file.name}: ${e.message}")
        }
    }

    fun convertToDtoModel(spec: OpenApiSpec, dtoName: String): DtoModel {
        val schema = spec.components.schemas[dtoName]
            ?: throw IllegalArgumentException("DTO $dtoName не найден в спецификации")

        val fields = schema.properties.map { (fieldName, property) ->
            val (type, isComplex) = resolveType(property)
            Field(
                name = fieldName,
                type = type,
                isComplex = isComplex
            )
        }

        return DtoModel(name = dtoName, fields = fields)
    }

    private fun resolveType(property: Property): Pair<String, Boolean> {
        return when {
            property.`$ref` != null -> {
                val typeName = property.`$ref`.split("/").last()
                typeName to true
            }

            property.type == "array" && property.items?.`$ref` != null -> {
                val itemType = property.items.`$ref`.split("/").last()
                "List<$itemType>" to true
            }

            property.type == "array" -> "List<${property.items?.type ?: "Any"}>" to false
            else -> property.type to false
        }
    }
}