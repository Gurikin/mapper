package org.gurikin.model

import com.sun.javafx.collections.ObservableListWrapper
import javafx.beans.property.SimpleListProperty
import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.collections.ObservableList
import tornadofx.getValue
import tornadofx.setValue

class MappingProject {
    val sourceDtoProperty = SimpleObjectProperty<DtoModel?>()
    var sourceDto by sourceDtoProperty

    val targetDtoProperty = SimpleObjectProperty<DtoModel?>()
    var targetDto by targetDtoProperty

    val fieldMappingsProperty = SimpleListProperty<FieldMapping>()
    var fieldMappings: ObservableList<FieldMapping> by fieldMappingsProperty

    val packageNameProperty = SimpleStringProperty("generated.mappers")
    var packageName: String by packageNameProperty

    val projectNameProperty = SimpleStringProperty("MappingProject")
    var projectName: String by projectNameProperty

    val xlsFileNameProperty = SimpleStringProperty("MappingProject")
    var xlsFileName: String? by xlsFileNameProperty

    constructor(
        sourceDto: DtoModel? = null,
        targetDto: DtoModel? = null,
        fieldMappings: List<FieldMapping> = emptyList(),
        packageName: String = "generated.mappers",
        projectName: String = "MappingProject",
        xlsFileName: String? = null,
    ) {
        this.sourceDto = sourceDto?.let { DtoModel(it) }
        this.targetDto = targetDto?.let { DtoModel(it) }
        this.fieldMappings = ObservableListWrapper<FieldMapping>(fieldMappings.map { FieldMapping(it) }.toMutableList())
        this.packageName = packageName
        this.projectName = projectName
        this.xlsFileName = xlsFileName
    }

    constructor(project: MappingProject) : this(
        sourceDto = project.sourceDto,
        targetDto = project.targetDto,
        fieldMappings = project.fieldMappings,
        packageName = project.packageName,
        projectName = project.projectName,
        xlsFileName = project.xlsFileName
    )

    // Метод для поиска всех вложенных DTO
    fun findAllNestedDtos(): List<DtoModel> {
        val nestedDtos = mutableListOf<DtoModel>()

        fun collectDtos(dto: DtoModel?) {
            dto?.fields?.forEach { field ->
                if (field.complex && field.nestedDto != null) {
                    nestedDtos.add(field.nestedDto!!)
                    collectDtos(field.nestedDto)
                }
            }
        }

        collectDtos(sourceDto)
        collectDtos(targetDto)

        return nestedDtos
    }
}