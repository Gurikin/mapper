package org.gurikin.generator

import org.gurikin.model.MappingProject
import java.io.File

class CodeGenerator {
    fun generateMappers(project: MappingProject) {
        val packageDir = File("generated/${project.packageName.replace('.', '/')}")
        packageDir.mkdirs()

        // Генерируем главный маппер
        generateMainMapper(project, packageDir)

        // Генерируем вспомогательные мапперы для сложных полей
        generateNestedMappers(project, packageDir)
    }

    private fun generateMainMapper(project: MappingProject, outputDir: File) {
        val className = "${project.targetDto.name}From${project.sourceDto.name}Mapper"
        val fileContent = """
            |package ${project.packageName}
            |
            |import org.mapstruct.Mapper
            |import org.mapstruct.Mapping
            |import org.springframework.stereotype.Component
            |
            |@Mapper(componentModel = "spring")
            |@Component
            |interface $className : ImmutableMapper<${project.sourceDto.name}, ${project.targetDto.name}> {
            |
            |    @Mapping(
            |        target = "${project.targetDto.name}",
            |        source = "${project.sourceDto.name}"
            |    )
            |    override fun map(source: ${project.sourceDto.name}?): ${project.targetDto.name}?
            |}
            |
        """.trimMargin()

        File(outputDir, "$className.kt").writeText(fileContent)
    }

    private fun generateNestedMappers(project: MappingProject, outputDir: File) {
        project.fieldMappings.forEach { mapping ->
            if (mapping.sourceField.isComplex || mapping.targetField.isComplex) {
                val className = "${mapping.targetField.type}From${mapping.sourceField.type}Mapper"
                val fileContent = """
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

                File(outputDir, "$className.kt").writeText(fileContent)
            }
        }
    }
}