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

    private lateinit var sourceTree: TreeView<Field>
    private lateinit var targetTree: TreeView<Field>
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
                    root = TreeItem(Field("Целевое DTO", "", "",false))
                    cellFormat {
                        text = "${it.name}: ${it.type}"
                    }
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
                    root = TreeItem(Field("Исходное DTO", "", "", false))
                    cellFormat {
                        text = "${it.name}: ${it.type}"
                    }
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
            val item = TreeItem(field)
            sourceTree.root.children.add(item)
        }
    }

    private fun updateTargetTree() {
        targetTree.root.children.clear()
        controller.targetDto?.fields?.forEach { field ->
            val item = TreeItem(field)
            targetTree.root.children.add(item)
        }
    }

    private fun addMapping() {
        val sourceSelection = sourceTree.selectionModel.selectedItem
        val targetSelection = targetTree.selectionModel.selectedItem

        if (sourceSelection != null && targetSelection != null) {
            // Берем напрямую объекты Field из TreeItem
            val sourceField = sourceSelection.value
            val targetField = targetSelection.value
            val mappingLogic = mappingLogicText.text

            // Проверяем, что это не заголовки
            if (sourceField.name == "Исходное DTO" || targetField.name == "Целевое DTO") {
                information("Выберите конкретные поля DTO, а не заголовки")
                return
            }

            controller.addMapping(sourceField, targetField, mappingLogic)
            updateMappingsTable()
            mappingLogicText.clear()
        } else {
            information("Выберите поля в обоих деревьях")
        }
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