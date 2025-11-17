package org.gurikin.ui

import io.swagger.v3.oas.models.OpenAPI
import org.gurikin.generator.CodeGenerator
import org.gurikin.generator.ExcelGenerator
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import org.gurikin.model.MappingProject
import org.gurikin.model.OpenApiSpec
import org.gurikin.parser.OpenApiParser
import tornadofx.Controller
import tornadofx.information
import tornadofx.observableListOf
import java.io.File
import javafx.scene.control.ChoiceDialog

class MainController : Controller() {
    private val openApiParser = OpenApiParser()
    private val codeGenerator = CodeGenerator()
    private val excelGenerator = ExcelGenerator()
    private val projectManager = ProjectManager()

    var sourceDto: DtoModel? = null
    var targetDto: DtoModel? = null
    val currentMappings = observableListOf<FieldMapping>()

    fun loadSourceDto(file: File) {
        try {
            val spec = openApiParser.parseSpec(file)
            // Запрашиваем у пользователя имя DTO
            val dtoName = requestDtoName(spec)
            sourceDto = openApiParser.convertToDtoModel(spec, dtoName)
        } catch (e: Exception) {
            error("Ошибка загрузки исходного DTO" + (e.message ?: "Неизвестная ошибка"))
        }
    }

    fun loadTargetDto(file: File) {
        try {
            val spec = openApiParser.parseSpec(file)
            val dtoName = requestDtoName(spec)
            targetDto = openApiParser.convertToDtoModel(spec, dtoName)
        } catch (e: Exception) {
            error("Ошибка загрузки целевого DTO" + (e.message ?: "Неизвестная ошибка"))
        }
    }

    // Тогда метод requestDtoName будет выглядеть так:
    private fun requestDtoName(spec: OpenAPI): String {
        val availableDtos = spec.components.schemas.keys.toList()
        return choose("Выберите DTO", "Доступные DTO", availableDtos)
            ?: throw IllegalArgumentException("DTO не выбрано")
    }

    // Добавляем в утилитные функции
    private fun <T> choose(title: String, header: String? = null, items: List<T>): T? {
        val dialog = ChoiceDialog(items.firstOrNull(), items)
        dialog.title = title
        dialog.headerText = header
        return dialog.showAndWait().orElse(null)
    }

    fun addMapping(sourceField: Field, targetField: Field, mappingLogic: String) {
        val mapping = FieldMapping(sourceField, targetField, mappingLogic)
        currentMappings.add(mapping)
    }

    fun removeMapping(mapping: FieldMapping) {
        currentMappings.remove(mapping)
    }

    fun generateMappers() {
        if (sourceDto == null || targetDto == null) {
            error("Ошибка. Загрузите оба DTO перед генерацией")
        }

        val project = MappingProject(
            sourceDto = sourceDto!!,
            targetDto = targetDto!!,
            fieldMappings = currentMappings.toList()
        )

        try {
            // Генерируем Kotlin мапперы
            codeGenerator.generateMappers(project)

            // Генерируем Excel файл
            excelGenerator.generateExcel(project)

            information("Успех", "Мапперы успешно сгенерированы")
        } catch (e: Exception) {
            error("Ошибка генерации" + (e.message ?: "Неизвестная ошибка"))
        }
    }

    fun saveProject() {
        if (sourceDto == null || targetDto == null) {
            error("Ошибка. Нет данных для сохранения")
        }

        projectManager.saveProject(
            sourceDto!!,
            targetDto!!,
            currentMappings.toList()
        )
    }

    fun loadProject() {
        projectManager.loadProject()?.let { project ->
            this.sourceDto = project.sourceDto
            this.targetDto = project.targetDto
            this.currentMappings.setAll(project.fieldMappings)
        }
    }
}