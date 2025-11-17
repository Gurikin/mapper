package org.gurikin.generator

import org.gurikin.model.Field
import org.gurikin.model.MappingProject
import java.io.File

class CodeGenerator {
    fun generateMappers(project: MappingProject) {
        // Генерируем главный маппер
        val mapperString = StringBuffer()
        mapperString.append(generateMainMapper(project))
        project.fieldMappings.forEach { mapping ->
            if (!mapping.sourceField.complex && !mapping.targetField.complex) {
                mapperString.append(generateFieldsMapping(mapping.sourceField, mapping.targetField))
            }
        }
        // // Генерируем вспомогательные мапперы для сложных полей
        // mapperString.append(generateNestedMappers(project))
        mapperString.append(generateFooter(project))

        val packageDir = File("generated/${project.packageName.replace('.', '/')}")
        packageDir.mkdirs()
        val className = "${project.targetDto.name}From${project.sourceDto.name}Mapper"
        File(packageDir, "$className.kt").writeText(mapperString.toString())


    }

    private fun generateMainMapper(project: MappingProject): String {
        val className = "${project.targetDto.name}From${project.sourceDto.name}Mapper"
        return """
            |package ${project.packageName}
            |
            |import org.mapstruct.Mapper
            |import org.mapstruct.Mapping
            |import org.springframework.stereotype.Component
            |
            |@Mapper(componentModel = "spring")
            |@Component
            |interface $className : ImmutableMapper<${project.sourceDto.name}, ${project.targetDto.name}> {
        """.trimMargin()
        // |
        // |    @Mapping(
        // |        target = "${project.targetDto.name}",
        // |        source = "${project.sourceDto.name}"
        // |    )
        // |    override fun map(source: ${project.sourceDto.name}?): ${project.targetDto.name}?
        // |}
        // |
    }

    private fun generateFooter(project: MappingProject): String {
        return """
            |    override fun map(source: ${project.sourceDto.name}?): ${project.targetDto.name}?
            |}
            |
        """.trimMargin()
    }

    private fun generateFieldsMapping(sourceField: Field, targetField: Field): String {
        return """
            |    @Mapping(target = "${targetField.name}", source = "${sourceField.name}")
        """.trimMargin()
    }

    private fun generateNestedMappers(project: MappingProject): String {
        val result = StringBuffer()
        project.fieldMappings.forEach { mapping ->
            if (mapping.sourceField.complex || mapping.targetField.complex) {
                val className = "${mapping.targetField.type}From${mapping.sourceField.type}Mapper"
                result.append(
                    """
                    |package ${project.packageName}
                    |
                    |import org.mapstruct.Mapper
                    |import org.mapstruct.Mapping
                    |import org.springframework.stereotype.Component
                    |
                    |@Mapper(componentModel = "spring")
                    |@Component
                    |interface $className : ImmutableMapper<${mapping.sourceField.type}, ${mapping.targetField.type}> {
                    |
                    |    ${if (mapping.mappingLogic.isNotEmpty()) "// ${mapping.mappingLogic}" else ""}
                    |    @Mapping(
                    |        target = "${mapping.targetField.name}",
                    |        source = "${mapping.sourceField.name}"
                    |    )
                    |    override fun map(source: ${mapping.sourceField.type}?): ${mapping.targetField.type}?
                    |}
                    |
                """.trimMargin()
                )
            } else {
                result.append(generateFieldsMapping(mapping.sourceField, mapping.targetField))
            }
        }
        return result.toString()
    }
}