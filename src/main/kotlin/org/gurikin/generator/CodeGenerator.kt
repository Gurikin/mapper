package org.gurikin.generator

import org.gurikin.model.MappingProject
import java.io.File

class CodeGenerator {

    fun generateMappers(project: MappingProject) {
        val packageDir = File("generated/${project.packageName.replace('.', '/')}")
        packageDir.mkdirs()

        // 1. Собираем уникальные мапперы для сложных типов
        val complexMappers = mutableSetOf<Pair<String, String>>()
        val usedComplexMappers = mutableSetOf<String>()

        project.fieldMappings.forEach { mapping ->
            // Если sourceField является сложным типом и не является встроенным типом
            if (mapping.sourceField.complex && !isBuiltInType(mapping.sourceField.type)) {
                val sourceType = extractTypeName(mapping.sourceField.type)
                val targetType = extractTypeName(mapping.targetField.type)

                // Не генерируем маппер для одинаковых типов
                if (sourceType != targetType) {
                    complexMappers.add(Pair(sourceType, targetType))
                }

                // Добавляем в uses, если это сложный тип
                if (!isBuiltInType(sourceType) && !isBuiltInType(targetType)) {
                    val mapperName = "${targetType}From${sourceType}Mapper"
                    usedComplexMappers.add(mapperName)
                }
            }

            // Если targetField является сложным типом и не является встроенным типом
            if (mapping.targetField.complex && !isBuiltInType(mapping.targetField.type)) {
                val sourceType = extractTypeName(mapping.sourceField.type)
                val targetType = extractTypeName(mapping.targetField.type)

                if (sourceType != targetType) {
                    complexMappers.add(Pair(sourceType, targetType))
                }

                if (!isBuiltInType(sourceType) && !isBuiltInType(targetType)) {
                    val mapperName = "${targetType}From${sourceType}Mapper"
                    usedComplexMappers.add(mapperName)
                }
            }
        }

        // 2. Генерируем мапперы для сложных типов
        complexMappers.forEach { (sourceType, targetType) ->
            // Пропускаем встроенные типы и одинаковые типы
            if (!isBuiltInType(sourceType) && !isBuiltInType(targetType) && sourceType != targetType) {
                generateComplexMapper(sourceType, targetType, project.packageName, packageDir)
            }
        }

        // 3. Генерируем основной маппер
        generateMainMapper(project, packageDir, usedComplexMappers)
    }

    private fun generateMainMapper(project: MappingProject, outputDir: File, usedComplexMappers: Set<String>) {
        val className = "${project.targetDto?.name}From${project.sourceDto?.name}Mapper"

        val stringBuilder = StringBuilder()

        // Заголовок
        stringBuilder.append(
            """
            |package ${project.packageName}
            |
            |import org.mapstruct.Mapper
            |import org.mapstruct.Mapping
            |import org.springframework.stereotype.Component
            |
            """.trimMargin()
        )

        // Импорты для uses
        if (usedComplexMappers.isNotEmpty()) {
            val imports = usedComplexMappers.joinToString(",\n    ") { it }
            stringBuilder.append(
                """
                |@Mapper(
                |    componentModel = "spring",
                |    uses = [
                |        $imports
                |    ]
                |)
                |
                """.trimMargin()
            )
        } else {
            stringBuilder.append(
                """
                |@Mapper(componentModel = "spring")
                |
                """.trimMargin()
            )
        }

        stringBuilder.append(
            """
            |@Component
            |interface $className : ImmutableMapper<${project.sourceDto?.name}, ${project.targetDto?.name}> {
            |
            """.trimMargin()
        )

        // Аннотации @Mapping для всех полей
        val processedMappings = mutableSetOf<String>()
        project.fieldMappings.forEach { mapping ->
            val mappingKey = "${mapping.targetField.getFullPath()}_${mapping.sourceField.getFullPath()}"
            if (!processedMappings.contains(mappingKey)) {
                // Добавляем комментарий с логикой маппинга
                if (mapping.mappingLogic.isNotEmpty()) {
                    stringBuilder.append(
                        """
                        |    // ${mapping.mappingLogic}
                        |
                        """.trimMargin()
                    )
                }

                // Для составных путей используем полный путь
                val targetPath = mapping.targetField.getFullPath()
                val sourcePath = mapping.sourceField.getFullPath()

                stringBuilder.append(
                    """
                    |    @Mapping(target = "$targetPath", source = "$sourcePath")
                    |
                    """.trimMargin()
                )

                processedMappings.add(mappingKey)
            }
        }

        // Метод map
        stringBuilder.append(
            """
            |    override fun map(source: ${project.sourceDto?.name}?): ${project.targetDto?.name}?
            |}
            |
            """.trimMargin()
        )

        File(outputDir, "$className.kt").writeText(stringBuilder.toString())
    }

    private fun generateComplexMapper(sourceType: String, targetType: String, packageName: String, outputDir: File) {
        val className = "${targetType}From${sourceType}Mapper"

        // Проверяем, не существует ли уже такой файл (чтобы не перезаписывать пользовательские мапперы)
        val file = File(outputDir, "$className.kt")
        if (file.exists()) {
            return
        }

        val fileContent = """
            |package $packageName
            |
            |import org.mapstruct.Mapper
            |import org.mapstruct.Mapping
            |import org.springframework.stereotype.Component
            |
            |@Mapper(componentModel = "spring")
            |@Component
            |interface $className : ImmutableMapper<$sourceType, $targetType> {
            |
            |    override fun map(source: $sourceType?): $targetType?
            |}
            |
            """.trimMargin()

        file.writeText(fileContent)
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
}