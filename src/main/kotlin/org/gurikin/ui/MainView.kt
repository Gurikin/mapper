package org.gurikin.ui

import javafx.scene.control.TableView
import javafx.scene.control.TextArea
import javafx.scene.control.TreeItem
import javafx.scene.control.TreeView
import javafx.stage.FileChooser
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import tornadofx.View
import tornadofx.action
import tornadofx.borderpane
import tornadofx.button
import tornadofx.cellFormat
import tornadofx.chooseFile
import tornadofx.information
import tornadofx.item
import tornadofx.label
import tornadofx.menu
import tornadofx.menubar
import tornadofx.readonlyColumn
import tornadofx.splitpane
import tornadofx.tableview
import tornadofx.textarea
import tornadofx.treeview
import tornadofx.vbox

class MainView : View("Генератор мапперов DTO") {
    private val controller: MainController by inject()

    private lateinit var sourceTree: TreeView<String>
    private lateinit var targetTree: TreeView<String>
    private lateinit var mappingLogicText: TextArea
    private lateinit var mappingsTable: TableView<FieldMapping>

    override val root = borderpane {
        top = menubar {
            menu("Файл") {
                item("Загрузить исходное DTO") {
                    action { loadSourceDto() }
                }
                item("Загрузить целевое DTO") {
                    action { loadTargetDto() }
                }
                item("Сохранить проект") {
                    action { controller.saveProject() }
                }
                item("Загрузить проект") {
                    action { loadProject() }
                }
                item("Выход") { action { close() } }
            }
            menu("Генерация") {
                item("Сформировать мапперы") {
                    action { generateMappers() }
                }
            }
        }

        center = splitpane {
            // Левая панель - целевое DTO
            vbox {
                label("Целевое DTO (куда маппить)")
                targetTree = treeview {
                    root = TreeItem("Целевое DTO")
                    cellFormat { text = it }
                }
            }

            // Центральная панель - управление маппингом
            vbox {
                label("Логика маппинга")
                mappingLogicText = textarea {
                    promptText = "Опишите логику маппинга..."
                }
                button("Добавить маппинг") {
                    action { addMapping() }
                }
                button("Удалить маппинг") {
                    action { removeMapping() }
                }
            }

            // Правая панель - исходное DTO
            vbox {
                label("Исходное DTO (откуда маппить)")
                sourceTree = treeview {
                    root = TreeItem("Исходное DTO")
                    cellFormat { text = it }
                }
            }
        }

        bottom = vbox {
            label("Текущие маппинги")
            mappingsTable = tableview {
                readonlyColumn("Целевое поле", FieldMapping::targetField)
                readonlyColumn("Исходное поле", FieldMapping::sourceField)
                readonlyColumn("Логика", FieldMapping::mappingLogic)
            }
        }
    }

    private fun loadProject() {
        controller.loadProject()
        updateSourceTree()
        updateTargetTree()
        updateMappingsTable()
    }

    private fun loadSourceDto() {
        chooseFile(
            "Выберите файл исходного DTO",
            arrayOf(FileChooser.ExtensionFilter("OpenAPI files", "*.json", "*.yaml", "*.yml"))
        ).firstOrNull()?.let { file ->
            controller.loadSourceDto(file)
            updateSourceTree()
        }
    }

    private fun loadTargetDto() {
        chooseFile(
            "Выберите файл целевого DTO",
            arrayOf(FileChooser.ExtensionFilter("OpenAPI files", "*.json", "*.yaml", "*.yml"))
        ).firstOrNull()?.let { file ->
            controller.loadTargetDto(file)
            updateTargetTree()
        }
    }

    private fun updateSourceTree() {
        sourceTree.root.children.clear()
        controller.sourceDto?.fields?.forEach { field ->
            val item = TreeItem("${field.name}: ${field.type}")
            sourceTree.root.children.add(item)
        }
    }

    private fun updateTargetTree() {
        targetTree.root.children.clear()
        controller.targetDto?.fields?.forEach { field ->
            val item = TreeItem("${field.name}: ${field.type}")
            targetTree.root.children.add(item)
        }
    }

    private fun addMapping() {
        val sourceSelection = sourceTree.selectionModel.selectedItem
        val targetSelection = targetTree.selectionModel.selectedItem

        if (sourceSelection != null && targetSelection != null) {
            val sourceField = extractFieldFromTreeItem(sourceSelection)
            val targetField = extractFieldFromTreeItem(targetSelection)
            val mappingLogic = mappingLogicText.text

            controller.addMapping(sourceField, targetField, mappingLogic)
            updateMappingsTable()
            mappingLogicText.clear()
        } else {
            information("Выберите поля в обоих деревьях")
        }
    }

    private fun extractFieldFromTreeItem(item: TreeItem<String>): Field {
        val text = item.value
        val parts = text.split(":")
        return Field(
            name = parts[0].trim(),
            type = parts[1].trim()
        )
    }

    private fun updateMappingsTable() {
        mappingsTable.items.clear()
        mappingsTable.items.addAll(controller.currentMappings)
    }

    private fun removeMapping() {
        val selected = mappingsTable.selectionModel.selectedItem
        if (selected != null) {
            controller.removeMapping(selected)
            updateMappingsTable()
        }
    }

    private fun generateMappers() {
        controller.generateMappers()
    }
}