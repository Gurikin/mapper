package org.gurikin.ui

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import javafx.stage.FileChooser
import org.gurikin.model.DtoModel
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import org.gurikin.model.MappingProject
import org.gurikin.model.SavedProject
import tornadofx.*
import java.io.File
import java.io.FileNotFoundException

class ProjectManager : Controller() {
    private val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())

    fun saveProject(sourceDto: DtoModel, targetDto: DtoModel, mappings: List<FieldMapping>) {
        val savedProject = SavedProject(
            sourceDto = sourceDto,
            targetDto = targetDto,
            packageName = sourceDto.packageName,
            mappings = mappings.map {
                FieldMapping(
                    targetField = Field(
                        name = it.targetField.name,
                        type = it.targetField.type,
                        complex = false,
                        nestedDto = null
                    ),
                    sourceField = Field(
                        name = it.sourceField.name,
                        type = it.sourceField.type,
                        complex = false,
                        nestedDto = null
                    ),
                    mappingLogic = it.mappingLogic
                )
            }
        )
        val initDir: File = File(INIT_DIR)
        if (!initDir.exists()) {
            initDir.mkdir()
        }

        chooseFile(
            title = "Сохранить проект",
            filters = arrayOf(FileChooser.ExtensionFilter("JSON files", "*.json")),
            initialDirectory = initDir,
            mode = FileChooserMode.Save
        ).firstOrNull()?.let { file ->
            objectMapper.writeValue(file, savedProject)
            information("Проект сохранен", "Проект успешно сохранен в ${file.name}")
        }
    }


    fun loadProject(): MappingProject? {
        val initDir: File = File(INIT_DIR)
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
                    packageName = "org.gurikin",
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