package org.gurikin.ui

import javafx.beans.property.ReadOnlyStringWrapper
import javafx.beans.property.SimpleStringProperty
import javafx.scene.control.Label
import javafx.scene.control.TableView
import javafx.scene.control.TextArea
import javafx.scene.control.TreeItem
import javafx.scene.control.TreeView
import javafx.stage.FileChooser
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import org.w3c.dom.events.EventTarget
import tornadofx.SmartResize
import tornadofx.View
import tornadofx.action
import tornadofx.borderpane
import tornadofx.button
import tornadofx.cellFormat
import tornadofx.chooseFile
import tornadofx.column
import tornadofx.getValue
import tornadofx.hbox
import tornadofx.information
import tornadofx.item
import tornadofx.label
import tornadofx.menu
import tornadofx.menubar
import tornadofx.setValue
import tornadofx.splitpane
import tornadofx.tableview
import tornadofx.textarea
import tornadofx.textfield
import tornadofx.treeview
import tornadofx.vbox

class MainView : View("Генератор мапперов DTO") {
    private val controller: MainController by inject()

    private lateinit var sourceTree: TreeView<Field>
    private lateinit var targetTree: TreeView<Field>
    private lateinit var mappingLogicText: TextArea
    private lateinit var mappingsTable: TableView<FieldMapping>

    // Свойство для package name
    private val packageNameProperty = SimpleStringProperty("generated.mappers")
    var packageName: String by packageNameProperty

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
                    // Создаем корневой элемент с заголовком
                    root = TreeItem(Field(name = "Целевое DTO", type = "", complex = false))
                    root.isExpanded = true

                    // Настраиваем отображение ячеек
                    cellFormat {
                        text = if (it.name == "Исходное DTO" || it.name == "Целевое DTO") {
                            it.name
                        } else {
                            "${it.name}: ${it.type}"
                        }
                    }

                    // Автоматическое раскрытие сложных полей при загрузке
                    setOnMouseClicked { event ->
                        val selectedItem = selectionModel.selectedItem
                        if (selectedItem != null && selectedItem.value.complex && event.clickCount == 1) {
                            if (!selectedItem.isExpanded) {
                                // Загружаем дочерние элементы при первом раскрытии
                                loadChildrenRecursive(selectedItem)
                            }
                        }
                    }
                }
            }

            // Центральная панель - управление маппингом
            vbox {
                label("Логика маппинга")
                mappingLogicText = textarea {
                    promptText = "Опишите логику маппинга..."
                    prefRowCount = 3
                }

                hbox(spacing = 10) {
                    label("Package:")
                    textfield(packageNameProperty) {
                        promptText = "generated.mappers"
                        prefWidth = 200.0
                    }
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
                    // Создаем корневой элемент с заголовком
                    root = TreeItem(Field(name = "Исходное DTO", type = "", complex = false))
                    root.isExpanded = true

                    // Настраиваем отображение ячеек
                    cellFormat {
                        text = if (it.name == "Исходное DTO" || it.name == "Целевое DTO") {
                            it.name
                        } else {
                            "${it.name}: ${it.type}"
                        }
                    }

                    // Автоматическое раскрытие сложных полей при загрузке
                    setOnMouseClicked { event ->
                        val selectedItem = selectionModel.selectedItem
                        if (selectedItem != null && selectedItem.value.complex && event.clickCount == 1) {
                            if (!selectedItem.isExpanded) {
                                // Загружаем дочерние элементы при первом раскрытии
                                loadChildrenRecursive(selectedItem)
                            }
                        }
                    }
                }
            }
        }

        bottom = vbox {
            label("Текущие маппинги")
            mappingsTable = createMappingsTable()
        }
    }


    private fun loadChildrenRecursive(parentItem: TreeItem<Field>) {
        // Если у элемента уже есть дети, просто раскрываем
        if (parentItem.children.isNotEmpty() && parentItem.children[0].value.name != "Загрузка...") {
            parentItem.isExpanded = !parentItem.isExpanded
            return
        }

        // Очищаем детей (удаляем заглушку "Загрузка...")
        parentItem.children.clear()

        // Загружаем вложенные поля
        parentItem.value.nestedDto?.fields?.forEach { nestedField ->
            val childItem = TreeItem(nestedField)
            parentItem.children.add(childItem)

            // Если это сложное поле, добавляем заглушку для дальнейшего раскрытия
            if (nestedField.complex && nestedField.nestedDto != null) {
                val loadingItem = TreeItem(Field(name = "Загрузка...", type = "", complex = false))
                childItem.children.add(loadingItem)
            }
        }

        parentItem.isExpanded = true
    }

    private fun createMappingsTable(): TableView<FieldMapping> {
        return tableview<FieldMapping> {
            column<FieldMapping, String>("Целевое поле") {
                ReadOnlyStringWrapper(
                    it.value.targetField?.let { field ->
                        val path = if (field.path.isNotEmpty() && field.path != field.name) {
                            field.path
                        } else {
                            field.name
                        }
                        "$path: ${field.type}"
                    } ?: ""
                )
            }
            column<FieldMapping, String>("Исходное поле") {
                ReadOnlyStringWrapper(
                    it.value.sourceField?.let { field ->
                        val path = if (field.path.isNotEmpty() && field.path != field.name) {
                            field.path
                        } else {
                            field.name
                        }
                        "$path: ${field.type}"
                    } ?: ""
                )
            }
            column<FieldMapping, String>("Логика") {
                ReadOnlyStringWrapper(it.value.mappingLogic)
            }

            // Автоподбор ширины колонок
            columnResizePolicy = SmartResize.POLICY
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
            val item = createTreeItemRecursive(field)
            sourceTree.root.children.add(item)
        }
        sourceTree.root.isExpanded = true
        sourceTree.refresh()
    }

    private fun updateTargetTree() {
        targetTree.root.children.clear()
        controller.targetDto?.fields?.forEach { field ->
            val item = createTreeItemRecursive(field)
            targetTree.root.children.add(item)
        }
        targetTree.root.isExpanded = true
        targetTree.refresh()
    }

    private fun createTreeItemRecursive(field: Field): TreeItem<Field> {
        val item = TreeItem(field.copy())

        // Если поле сложное и имеет вложенный DTO, добавляем заглушку для ленивой загрузки
        if (field.complex && field.nestedDto != null) {
            val loadingItem = TreeItem(Field(name = "Загрузка...", type = "", complex = false))
            item.children.add(loadingItem)
        }

        return item
    }

    private fun addMapping() {
        val sourceSelection = sourceTree.selectionModel.selectedItem
        val targetSelection = targetTree.selectionModel.selectedItem

        if (sourceSelection != null && targetSelection != null) {
            // Проверяем, что выбраны не корневые элементы и не заглушки загрузки
            if (sourceSelection.value.name == "Исходное DTO" ||
                targetSelection.value.name == "Целевое DTO" ||
                sourceSelection.value.name == "Загрузка..." ||
                targetSelection.value.name == "Загрузка..."
            ) {
                information("Выберите конкретные поля DTO")
                return
            }

            // Получаем объекты Field из выбранных элементов
            val sourceField = sourceSelection.value
            val targetField = targetSelection.value

            // Получаем полные пути полей
            val sourcePath = getFieldPath(sourceSelection)
            val targetPath = getFieldPath(targetSelection)

            // Создаем копии полей с обновленными путями
            val sourceWithPath = sourceField.copy().also { it.path = sourcePath }
            val targetWithPath = targetField.copy().also { it.path = targetPath }

            val mappingLogic = mappingLogicText.text
            val packageName = packageNameProperty.value

            controller.addMapping(sourceWithPath, targetWithPath, mappingLogic, packageName)
            updateMappingsTable()
            mappingLogicText.clear()
        } else {
            information("Выберите поля в обоих деревьях")
        }
    }

    private fun getFieldPath(item: TreeItem<Field>): String {
        val pathSegments = mutableListOf<String>()

        // Собираем путь от текущего элемента до корня (исключая корень с заголовком)
        var current: TreeItem<Field>? = item
        while (current != null &&
            current.value.name != "Исходное DTO" &&
            current.value.name != "Целевое DTO" &&
            current.value.name != "Загрузка..."
        ) {
            pathSegments.add(0, current.value.name)
            current = current.parent
        }

        return pathSegments.joinToString(".")
    }

    private fun removeMapping() {
        val selected = mappingsTable.selectionModel.selectedItem
        if (selected != null) {
            controller.removeMapping(selected)
            updateMappingsTable()
        }
    }

    private fun updateMappingsTable() {
        mappingsTable.items.clear()
        mappingsTable.items.addAll(controller.currentMappings)
    }

    private fun generateMappers() {
        controller.packageName = packageNameProperty.value
        controller.generateMappers()
    }
}

fun Field.copy(): Field {
    return Field(
        name = this.name,
        type = this.type,
        path = this.path,
        complex = this.complex,
        nestedDto = this.nestedDto,
        required = this.required
    )
}
