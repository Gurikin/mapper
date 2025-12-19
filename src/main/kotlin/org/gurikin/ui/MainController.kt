package org.gurikin.ui

import io.swagger.v3.oas.models.OpenAPI
import javafx.beans.property.SimpleStringProperty
import javafx.collections.FXCollections
import javafx.collections.ObservableList
import javafx.scene.control.ChoiceDialog
import org.gurikin.generator.CodeGenerator
import org.gurikin.generator.ExcelGenerator
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import org.gurikin.model.MappingProject
import org.gurikin.parser.OpenApiParser
import tornadofx.Controller
import tornadofx.error
import tornadofx.getValue
import tornadofx.information
import tornadofx.setValue
import java.io.File

class MainController : Controller() {
    private val openApiParser = OpenApiParser()
    private val codeGenerator = CodeGenerator()
    private val excelGenerator = ExcelGenerator()
    private val projectManager = ProjectManager()

    var sourceDto: DtoModel? = null
    var targetDto: DtoModel? = null
    val currentMappings: ObservableList<FieldMapping> = FXCollections.observableArrayList()
    val currentMappingModels: ObservableList<FieldMapping> = FXCollections.observableArrayList()

    val packageNameProperty = SimpleStringProperty("generated.mappers")
    var packageName: String by packageNameProperty

    fun loadSourceDto(file: File) {
        try {
            val spec = openApiParser.parseSpec(file)
            // Запрашиваем у пользователя имя DTO
            val dtoName = requestDtoName(spec)
            sourceDto = openApiParser.convertToDtoModel(spec, dtoName)
        } catch (e: Exception) {
            error("Ошибка загрузки исходного DTO", e.message ?: "Неизвестная ошибка")
        }
    }

    fun loadTargetDto(file: File) {
        try {
            val spec = openApiParser.parseSpec(file)
            val dtoName = requestDtoName(spec)
            targetDto = openApiParser.convertToDtoModel(spec, dtoName)
        } catch (e: Exception) {
            error("Ошибка загрузки целевого DTO", e.message ?: "Неизвестная ошибка")
        }
    }

    private fun requestDtoName(spec: OpenAPI): String {
        val availableDtos = spec.components.schemas.keys.toList()

        if (availableDtos.isEmpty()) {
            throw IllegalArgumentException("В файле не найдено ни одного DTO")
        }

        return if (availableDtos.size == 1) {
            availableDtos.first()
        } else {
            // Используем простой диалог для выбора
            val dialog = ChoiceDialog(availableDtos.first(), availableDtos)
            dialog.title = "Выберите DTO"
            dialog.headerText = "В файле найдено несколько DTO. Выберите нужное:"
            dialog.contentText = "Доступные DTO:"

            val result = dialog.showAndWait()
            result.orElseThrow { IllegalArgumentException("DTO не выбрано") }
        }
    }

    fun addMapping(sourceField: Field, targetField: Field, mappingLogic: String, packageName: String) {
        this.packageName = packageName

        // Создаем FieldMapping с учетом путей
        val mapping = FieldMapping(
            sourceField = sourceField,
            targetField = targetField,
            mappingLogic = mappingLogic,
            sourcePath = sourceField.getFullPath(),
            targetPath = targetField.getFullPath()
        )

        // Проверяем, нет ли уже такого маппинга
        val exists = currentMappings.any {
            it.sourcePath == mapping.sourcePath && it.targetPath == mapping.targetPath
        }

        if (!exists) {
            currentMappings.add(mapping)
            currentMappingModels.add(mapping)
        } else {
            information(
                "Маппинг уже существует",
                "Маппинг для ${sourceField.getFullPath()} → ${targetField.getFullPath()} уже существует"
            )
        }
    }

    fun updateMappingLogic(mapping: FieldMapping) {
        // Находим и обновляем маппинг в списке
        val index = currentMappings.indexOfFirst {
            it.sourceField.getFullPath() == mapping.sourceField.getFullPath() &&
                    it.targetField.getFullPath() == mapping.targetField.getFullPath()
        }

        if (index != -1) {
            currentMappings[index].mappingLogic = mapping.mappingLogic
            currentMappingModels[index].mappingLogic = mapping.mappingLogic
        }
    }

    fun removeMapping(mapping: FieldMapping) {
        currentMappings.remove(mapping)
        currentMappingModels.remove(mapping)
    }

    fun generateMappers(xlsFileName: String? = null) {
        if (sourceDto == null || targetDto == null) {
            error("Ошибка", "Загрузите оба DTO перед генерацией")
            return
        }

        // Создаем проект с учетом packageName
        val project = MappingProject(
            sourceDto = this.sourceDto!!,
            targetDto = this.targetDto!!,
            fieldMappings = currentMappings.toList(),
            packageName = packageName,
            xlsFileName = xlsFileName,
        )

        try {
            // Генерируем Kotlin мапперы
            codeGenerator.generateMappers(project)

            // Генерируем Excel файл
            excelGenerator.generateExcel(project)

            information("Успех", "Мапперы успешно сгенерированы в папке 'generated'")
        } catch (e: Exception) {
            error("Ошибка генерации", e.message ?: "Неизвестная ошибка")
        }
    }

    fun saveProject() {
        if (sourceDto == null || targetDto == null) {
            error("Ошибка", "Нет данных для сохранения")
            return
        }

        projectManager.saveProject(
            sourceDto = sourceDto!!,
            targetDto = targetDto!!,
            mappings = currentMappings.toList(),
            packageName = packageName
        )
    }

    fun loadProject() {
        val project = projectManager.loadProject()
        if (project != null) {
            sourceDto = project.sourceDto
            targetDto = project.targetDto
            currentMappings.setAll(project.fieldMappings)
            packageName = project.packageName

            // Обновляем отображение таблицы
            currentMappingModels.setAll(project.fieldMappings)
        }
    }
}