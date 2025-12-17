package org.gurikin.generator

import org.gurikin.model.FieldMapping
import org.gurikin.model.MappingProject
import java.io.File

class CodeGenerator {

    fun generateMappers(project: MappingProject) {
        val packageDir = File("generated/${project.packageName.replace('.', '/')}")
        packageDir.mkdirs()

        // 1. Собираем все complex-маппинги (вложенные DTO)
        val complexMappings = mutableListOf<ComplexMappingInfo>()
        val processedComplexTypes = mutableSetOf<String>()

        // 2. Собираем маппинги с кастомной логикой
        val customLogicMappings = mutableListOf<FieldMapping>()

        // 3. Простые маппинги (без complex и без кастомной логики)
        val simpleMappings = mutableListOf<FieldMapping>()

        // 4. Группируем маппинги по категориям
        project.fieldMappings.forEach { mapping ->
            // Проверяем, является ли это complex-маппингом (вложенное DTO)
            if (mapping.sourceField.complex && mapping.targetField.complex &&
                !isBuiltInType(mapping.sourceField.type) && !isBuiltInType(mapping.targetField.type)) {

                val key = "${mapping.targetField.type}_${mapping.sourceField.type}"
                if (!processedComplexTypes.contains(key)) {
                    // Собираем все вложенные маппинги для этого complex-типа
                    val nestedMappings = project.fieldMappings.filter { nestedMapping ->
                        // Проверяем, что маппинг относится к вложенным полям этого complex-типа
                        (nestedMapping.sourcePath.startsWith(mapping.sourcePath + ".") &&
                                nestedMapping.targetPath.startsWith(mapping.targetPath + ".")) ||
                                // Или это сам complex-маппинг
                                (nestedMapping.sourcePath == mapping.sourcePath &&
                                        nestedMapping.targetPath == mapping.targetPath)
                    }.distinctBy { it.targetPath }.toList()

                    complexMappings.add(
                        ComplexMappingInfo(
                            sourceField = mapping.sourceField,
                            targetField = mapping.targetField,
                            sourcePath = mapping.sourcePath,
                            targetPath = mapping.targetPath,
                            nestedMappings = nestedMappings,
                            mappingLogic = mapping.mappingLogic
                        )
                    )
                    processedComplexTypes.add(key)
                }
            }
            // Проверяем на кастомную логику
            else if (mapping.mappingLogic.isNotEmpty()) {
                customLogicMappings.add(mapping)
            }
        }

        // 5. Собираем простые маппинги (те, которые не входят в complex-маппинги и не имеют кастомной логики)
        project.fieldMappings.forEach { mapping ->
            // Проверяем, не является ли маппинг вложенным полем complex-типа
            val isNestedInComplex = complexMappings.any { complex ->
                mapping.sourcePath.startsWith(complex.sourcePath + ".") ||
                        mapping.targetPath.startsWith(complex.targetPath + ".")
            }

            // Проверяем, не является ли это complex-маппингом
            val isComplexMapping = mapping.sourceField.complex && mapping.targetField.complex &&
                    !isBuiltInType(mapping.sourceField.type) && !isBuiltInType(mapping.targetField.type)

            // Если это простой маппинг, не вложенный в complex и без кастомной логики
            if (!isNestedInComplex && !isComplexMapping && mapping.mappingLogic.isEmpty()) {
                simpleMappings.add(mapping)
            }
        }

        // 6. Генерируем основной маппер
        generateMainMapper(project, packageDir, complexMappings, customLogicMappings, simpleMappings)
    }

    private fun generateMainMapper(
        project: MappingProject,
        outputDir: File,
        complexMappings: List<ComplexMappingInfo>,
        customLogicMappings: List<FieldMapping>,
        simpleMappings: List<FieldMapping>
    ) {
        val className = "${project.targetDto?.name}From${project.sourceDto?.name}Mapper"
        val stringBuilder = StringBuilder()

        // Заголовок
        stringBuilder.append(
            """
            |package ${project.packageName}
            |
            |import org.mapstruct.Mapper
            |import org.mapstruct.Mapping
            |import org.mapstruct.Named
            |import org.springframework.stereotype.Component
            |
            """.trimMargin()
        )

        // Используем uses только если есть внешние мапперы (в нашем случае все методы в одном классе)
        stringBuilder.append(
            """
            |@Mapper(componentModel = "spring")
            |@Component
            |interface $className : ImmutableMapper<${project.sourceDto?.name}, ${project.targetDto?.name}> {
            |
            """.trimMargin()
        )

        // Основной метод map() с аннотациями @Mapping
        stringBuilder.append("    ")

        // Добавляем все простые маппинги
        val mappings = mutableListOf<String>()

        // ID игнорирование для корневого DTO
        mappings.add("@Mapping(target = \"${project.targetDto?.name?.replaceFirstChar { it.lowercaseChar() }}Id\", ignore = true)")

        // Добавляем простые маппинги
        simpleMappings.forEach { mapping ->
            mappings.add("@Mapping(target = \"${mapping.targetPath}\", source = \"${mapping.sourcePath}\")")
        }

        // Добавляем complex-маппинги (только сами complex-поля, без их вложенных полей)
        complexMappings.forEach { complexMapping ->
            mappings.add("@Mapping(target = \"${complexMapping.targetPath}\", source = \"${complexMapping.sourcePath}\")")
        }

        // Добавляем маппинги с кастомной логикой через qualifiedByName
        customLogicMappings.forEach { mapping ->
            // Проверяем, не является ли это вложенным полем complex-типа
            val isNestedInComplex = complexMappings.any { complex ->
                mapping.sourcePath.startsWith(complex.sourcePath + ".") ||
                        mapping.targetPath.startsWith(complex.targetPath + ".")
            }

            // Если это не вложенное поле complex-типа, добавляем в корневой метод
            if (!isNestedInComplex) {
                val methodName = generateMethodName(mapping.targetField, mapping.sourceField)
                mappings.add("@Mapping(target = \"${mapping.targetPath}\", source = \"${mapping.sourcePath}\", qualifiedByName = \"$methodName\")")
            }
        }

        // Объединяем все аннотации в одну строку, каждая на новой строке
        stringBuilder.append(mappings.joinToString("\n    "))

        stringBuilder.append(
            """
            |
            |    override fun map(source: ${project.sourceDto?.name}?): ${project.targetDto?.name}?
            |
            """.trimMargin()
        )

        // Генерируем методы для complex-маппингов
        complexMappings.forEach { complexMapping ->
            val methodName = "${complexMapping.targetField.name}From${complexMapping.sourceField.name}"

            // Извлекаем типы из complex-полей
            val sourceType = extractTypeName(complexMapping.sourceField.type)
            val targetType = extractTypeName(complexMapping.targetField.type)

            // Собираем аннотации для метода complex-маппинга
            val methodMappings = mutableListOf<String>()

            // ID игнорирование для вложенного DTO
            methodMappings.add("@Mapping(target = \"${targetType.replaceFirstChar { it.lowercaseChar() }}Id\", ignore = true)")

            // Добавляем маппинги для вложенных полей
            complexMapping.nestedMappings.forEach { nestedMapping ->
                // Пропускаем сам complex-маппинг (он уже обработан в корневом методе)
                if (nestedMapping.sourcePath != complexMapping.sourcePath ||
                    nestedMapping.targetPath != complexMapping.targetPath) {

                    // Извлекаем только имя поля (без родительского пути)
                    val targetFieldName = nestedMapping.targetPath.substringAfterLast(".")
                    val sourceFieldName = nestedMapping.sourcePath.substringAfterLast(".")

                    // Если есть кастомная логика, используем qualifiedByName
                    if (nestedMapping.mappingLogic.isNotEmpty()) {
                        val nestedMethodName = generateMethodName(nestedMapping.targetField, nestedMapping.sourceField)
                        methodMappings.add("@Mapping(target = \"$targetFieldName\", source = \"$sourceFieldName\", qualifiedByName = \"$nestedMethodName\")")
                    } else {
                        methodMappings.add("@Mapping(target = \"$targetFieldName\", source = \"$sourceFieldName\")")
                    }
                }
            }

            // Добавляем метод с аннотациями
            stringBuilder.append("    ")
            stringBuilder.append(methodMappings.joinToString("\n    "))
            stringBuilder.append("\n")
            stringBuilder.append("    fun $methodName(source: $sourceType?): $targetType?\n\n")
        }

        // Генерируем методы для кастомной логики.
        // Собираем все кастомные методы (включая те, что внутри complex-типов)
        val allCustomMappings = customLogicMappings.toMutableList()
        complexMappings.forEach { complex ->
            allCustomMappings.addAll(complex.nestedMappings.filter { it.mappingLogic.isNotEmpty() })
        }

        // Убираем дубликаты по пути
        allCustomMappings.distinctBy { "${it.targetPath}_${it.sourcePath}" }.forEach { mapping ->
            val methodName = generateMethodName(mapping.targetField, mapping.sourceField)
            val sourceType = extractTypeName(mapping.sourceField.type)
            val targetType = extractTypeName(mapping.targetField.type)

            stringBuilder.append(
                """
                |    @Named("$methodName")
                |    fun $methodName(source: $sourceType?): $targetType? {
                |        // ${mapping.mappingLogic}
                |        return null // TODO: Реализуйте кастомную логику
                |    }
                |
                """.trimMargin()
            )
        }

        // Закрываем интерфейс
        stringBuilder.append("}\n")

        File(outputDir, "$className.kt").writeText(stringBuilder.toString())
    }

    private fun generateMethodName(targetField: org.gurikin.model.Field, sourceField: org.gurikin.model.Field): String {
        // Генерируем имя метода для кастомной логики.
        // Используем пути, чтобы имена были уникальными для вложенных полей
        val targetPath = targetField.getFullPath()
        val sourcePath = sourceField.getFullPath()

        // Создаем имя метода из пути, заменяя точки на заглавные буквы
        val targetName = targetPath.split(".").joinToString("") { it.replaceFirstChar { c -> c.uppercaseChar() } }
        val sourceName = sourcePath.split(".").joinToString("") { it.replaceFirstChar { c -> c.uppercaseChar() } }

        return "${targetName}From${sourceName}"
    }

    private fun isBuiltInType(typeName: String): Boolean {
        val builtInTypes = listOf(
            "String", "Int", "Integer", "Long", "Short", "Byte", "Boolean",
            "Double", "Float", "Char", "Any", "Object", "List", "Set", "Map",
            "BigDecimal", "BigInteger", "LocalDate", "LocalDateTime", "ZonedDateTime"
        )

        return builtInTypes.any {
            typeName == it || typeName.startsWith("$it<") || typeName.startsWith("$it?")
        }
    }

    private fun extractTypeName(fullType: String): String {
        // Очищаем тип от дженериков и nullable
        return fullType
            .removeSuffix("?")
            .substringBefore("<")
            .trim()
    }

    // Вспомогательный класс для хранения информации о complex-маппингах
    private data class ComplexMappingInfo(
        val sourceField: org.gurikin.model.Field,
        val targetField: org.gurikin.model.Field,
        val sourcePath: String,
        val targetPath: String,
        val nestedMappings: List<FieldMapping>,
        val mappingLogic: String
    )
}