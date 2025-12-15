package org.gurikin.generator

import org.gurikin.model.Field
import org.gurikin.model.MappingProject
import java.io.File

class CodeGenerator {
    fun generateMappers(project: MappingProject) {
        // Создаем директорию для package
        val packageDir = File("generated/${project.packageName.replace('.', '/')}")
        packageDir.mkdirs()

        // Генерируем основной маппер
        val className = "${project.targetDto?.name}From${project.sourceDto?.name}Mapper"
        val mainMapperContent = generateMainMapper(project)
        File(packageDir, "$className.kt").writeText(mainMapperContent)

        // Генерируем отдельные мапперы для сложных полей
        generateComplexFieldMappers(project, packageDir)
    }

    private fun generateMainMapper(project: MappingProject): String {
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
            |@Mapper(componentModel = "spring")
            |@Component
            |interface $className : ImmutableMapper<${project.sourceDto?.name}, ${project.targetDto?.name}> {
            |
            """.trimMargin()
        )

        // Аннотации @Mapping для ВСЕХ полей (без дублирования)
        val processedMappings = mutableSetOf<String>()
        project.fieldMappings.forEach { mapping ->
            val mappingKey = "${mapping.targetField?.name}_${mapping.sourceField?.name}"
            if (!processedMappings.contains(mappingKey)) {
                // Добавляем аннотацию @Mapping для этого поля
                if (mapping.mappingLogic.isNotEmpty()) {
                    stringBuilder.append(
                        """
                        |    // ${mapping.mappingLogic}
                        |
                        """.trimMargin()
                    )
                }
                stringBuilder.append(
                    """
                    |    @Mapping(target = "${mapping.targetField?.name}", source = "${mapping.sourceField?.name}")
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

        return stringBuilder.toString()
    }

    private fun generateComplexFieldMappers(project: MappingProject, packageDir: File) {
        // Определяем, какие поля являются сложными (хотя бы одно из полей complex=true)
        val complexMappings = project.fieldMappings.filter {
            it.sourceField?.complex!! || it.targetField?.complex!!
        }

        complexMappings.forEach { mapping ->
            // Генерируем отдельный маппер для каждой сложной пары
            val className = "${mapping.targetField?.type}From${mapping.sourceField?.type}Mapper"
            val mapperContent = generateComplexFieldMapper(mapping, project.packageName)
            File(packageDir, "$className.kt").writeText(mapperContent)
        }
    }

    private fun generateComplexFieldMapper(mapping: org.gurikin.model.FieldMapping, packageName: String): String {
        return """
            |package $packageName
            |
            |import org.mapstruct.Mapper
            |import org.mapstruct.Mapping
            |import org.springframework.stereotype.Component
            |
            |@Mapper(componentModel = "spring")
            |@Component
            |interface ${mapping.targetField?.type}From${mapping.sourceField?.type}Mapper : 
            |    ImmutableMapper<${mapping.sourceField?.type}, ${mapping.targetField?.type}> {
            |
            |    ${if (mapping.mappingLogic.isNotEmpty()) "// ${mapping.mappingLogic}" else ""}
            |    @Mapping(target = "${mapping.targetField?.name}", source = "${mapping.sourceField?.name}")
            |    override fun map(source: ${mapping.sourceField?.type}?): ${mapping.targetField?.type}?
            |}
            |
            """.trimMargin()
    }
}