package org.gurikin.ui

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import javafx.stage.FileChooser
import org.gurikin.model.DtoModel
import org.gurikin.model.FieldMapping
import org.gurikin.model.MappingProject
import org.gurikin.model.SavedMapping
import org.gurikin.model.SavedProject
import tornadofx.*
import java.io.File
import java.io.FileNotFoundException

class ProjectManager : Controller() {
    private val yamlMapper = ObjectMapper(YAMLFactory()).registerKotlinModule()

    fun saveProject(sourceDto: DtoModel, targetDto: DtoModel, mappings: List<FieldMapping>) {
        val savedProject = SavedProject(
            sourceDtoName = sourceDto.name,
            targetDtoName = targetDto.name,
            packageName = sourceDto.packageName,
            mappings = mappings.map {
                SavedMapping(
                    targetField = "${it.targetField.name}:${it.targetField.type}",
                    sourceField = "${it.sourceField.name}:${it.sourceField.type}",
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
            filters = arrayOf(FileChooser.ExtensionFilter("YAML files", "*.yaml")),
            initialDirectory = initDir,
            mode = FileChooserMode.Save
        )?.firstOrNull()?.let { file ->
            yamlMapper.writeValue(file, savedProject)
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
            filters = arrayOf(FileChooser.ExtensionFilter("YAML files", "*.yaml")),
            initialDirectory = initDir,
            mode = FileChooserMode.Single
        )?.firstOrNull()?.let { file ->
            try {
                val savedProject = yamlMapper.readValue(file, SavedProject::class.java)
                println("File $file loaded successful")
                // Конвертируем обратно в MappingProject
                // (здесь нужна дополнительная логика для восстановления полных DtoModel)
                null // временно возвращаем null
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