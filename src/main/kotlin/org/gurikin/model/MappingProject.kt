package org.gurikin.model

data class MappingProject(
    val sourceDto: DtoModel,
    val targetDto: DtoModel,
    val fieldMappings: List<FieldMapping> = emptyList(),
    val packageName: String = "generated.mappers",
    val projectName: String = "MappingProject"
)