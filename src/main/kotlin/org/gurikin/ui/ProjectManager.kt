package org.gurikin.ui

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import javafx.stage.FileChooser
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import org.gurikin.model.MappingProject
import org.gurikin.model.SavedProject
import tornadofx.Controller
import tornadofx.FileChooserMode
import tornadofx.chooseFile
import tornadofx.error
import tornadofx.information
import java.io.File
import java.io.FileNotFoundException

class ProjectManager : Controller() {
    private val objectMapper = ObjectMapper().registerKotlinModule()

    fun saveProject(
        sourceDto: DtoModel,
        targetDto: DtoModel,
        mappings: List<FieldMapping>,
        packageName: String
    ) {
        val savedProject = SavedProject(
            sourceDto = sourceDto,
            targetDto = targetDto,
            packageName = packageName,
            mappings = mappings.map {
                FieldMapping(
                    targetField = Field(
                        name = it.targetField.name,
                        type = it.targetField.type,
                        complex = it.targetField.complex,
                        required = it.targetField.required,
                        nestedDto = it.targetField.nestedDto
                    ),
                    sourceField = Field(
                        name = it.sourceField.name,
                        type = it.sourceField.type,
                        complex = it.sourceField.complex,
                        required = it.sourceField.required,
                        nestedDto = it.sourceField.nestedDto
                    ),
                    mappingLogic = it.mappingLogic
                )
            }
        )
        val initDir = File(INIT_DIR)
        if (!initDir.exists()) {
            initDir.mkdir()
        }

        chooseFile(
            title = "Сохранить проект",
            filters = arrayOf(FileChooser.ExtensionFilter("JSON files", "*.json")),
            initialDirectory = initDir,
            mode = FileChooserMode.Save
        ).firstOrNull()?.let { file ->
            try {
                val projectString = objectMapper.writeValueAsString(savedProject)
                file.printWriter(Charsets.UTF_8).use { out ->
                    out.write(projectString)
                }
                information("Проект сохранен", "Проект успешно сохранен в ${file.name}")
            } catch (e: JsonProcessingException) {
                System.err.println(e.message)
                throw e
            }
        }
    }


    fun loadProject(): MappingProject? {
        val initDir = File(INIT_DIR)
        if (!initDir.exists()) {
            throw FileNotFoundException("Путь для загрузки файла не корректный")
        }
        return chooseFile(
            title = "Загрузить проект",
            filters = arrayOf(FileChooser.ExtensionFilter("JSON files", "*.json")),
            initialDirectory = initDir,
            mode = FileChooserMode.Single
        ).firstOrNull()?.let { file ->
            try {
                val savedProject = objectMapper.readValue<SavedProject>(file)
                println("File $file loaded successful")
                val mappingProject = MappingProject(
                    sourceDto = savedProject.sourceDto,
                    targetDto = savedProject.targetDto,
                    fieldMappings = savedProject.mappings,
                    packageName = savedProject.packageName,
                    projectName = file.nameWithoutExtension
                )
                mappingProject
            } catch (e: Exception) {
                error("Ошибка загрузки", "Не удалось загрузить проект: ${e.message}")
                null
            }
        }
    }

    companion object {
        const val INIT_DIR = "./saved"
    }
}