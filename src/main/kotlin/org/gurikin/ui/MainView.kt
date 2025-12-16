package org.gurikin.ui

import javafx.beans.property.ReadOnlyStringWrapper
import javafx.beans.property.SimpleStringProperty
import javafx.beans.property.StringProperty
import javafx.event.Event
import javafx.scene.control.ButtonType
import javafx.scene.control.Dialog
import javafx.scene.control.TableView
import javafx.scene.control.TextArea
import javafx.scene.control.TreeItem
import javafx.scene.control.TreeView
import javafx.scene.layout.HBox
import javafx.scene.text.FontWeight
import javafx.stage.FileChooser
import org.gurikin.model.Field
import org.gurikin.model.FieldMapping
import tornadofx.SmartResize
import tornadofx.View
import tornadofx.action
import tornadofx.borderpane
import tornadofx.box
import tornadofx.button
import tornadofx.c
import tornadofx.cellFormat
import tornadofx.chooseFile
import tornadofx.column
import tornadofx.getChildList
import tornadofx.getValue
import tornadofx.hbox
import tornadofx.information
import tornadofx.item
import tornadofx.label
import tornadofx.menu
import tornadofx.menubar
import tornadofx.px
import tornadofx.setValue
import tornadofx.splitpane
import tornadofx.style
import tornadofx.tableview
import tornadofx.text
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

    // Выбранные элементы для отслеживания
    private var selectedSourceField: Field? = null
    private var selectedTargetField: Field? = null
    private var sourceFieldText = SimpleStringProperty("Не выбрано")
    private var targetFieldText = SimpleStringProperty("Не выбрано")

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
            setDividerPositions(0.25, 0.75)
            // Левая панель - целевое DTO
            vbox {
                minWidth = 200.0
                label("Целевое DTO (куда маппить)")
                targetTree = treeview<Field> {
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

                        // Подсветка выбранного элемента
                        style {
                            if (it == selectedTargetField) {
                                backgroundColor += c("#e3f2fd")
                            }
                        }
                    }

                    // Обработка выбора элемента
                    selectionModel.selectedItemProperty().addListener { _, _, newValue ->
                        if (newValue != null && newValue.value.name != "Целевое DTO") {
                            selectedTargetField = newValue.value
                            targetFieldText.value = "${selectedTargetField?.name}: ${selectedTargetField?.type}"
                            updateSelectionStyles()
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
                minWidth = 400.0
                // Используем binding для текста
                sourceFieldText = SimpleStringProperty("Не выбрано")
                targetFieldText = SimpleStringProperty("Не выбрано")

                label("Выбранные поля:")
                hbox(spacing = 10) {
                    label("Источник:") {
                        style { fontWeight = FontWeight.BOLD }
                    }
                    label(sourceFieldText) {
                        style {
                            backgroundColor += c("#f0f4c3")
                            padding = box(5.px)
                            minWidth = 200.px
                        }
                    }
                }

                hbox(spacing = 10) {
                    label("Цель:") {
                        style { fontWeight = FontWeight.BOLD }
                    }
                    label(targetFieldText) {
                        style {
                            backgroundColor += c("#fff8e1")
                            padding = box(5.px)
                            minWidth = 200.px
                        }
                    }
                }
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
                minWidth = 200.0
                label("Исходное DTO (откуда маппить)")
                sourceTree = treeview<Field> {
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

                        // Подсветка выбранного элемента
                        style {
                            if (it == selectedSourceField) {
                                backgroundColor += c("#f3e5f5")
                            }
                        }
                    }

                    // Обработка выбора элемента
                    selectionModel.selectedItemProperty().addListener { _, _, newValue ->
                        if (newValue != null && newValue.value.name != "Исходное DTO") {
                            selectedSourceField = newValue.value
                            sourceFieldText.value = "${selectedSourceField?.name}: ${selectedSourceField?.type}"
                            updateSelectionStyles()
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
            mappingsTable = tableview<FieldMapping> {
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

                // Двойной клик для редактирования логики
                setOnMouseClicked { event ->
                    if (event.clickCount == 2) {
                        val selected = selectionModel.selectedItem
                        if (selected != null) {
                            editMappingLogic(selected)
                        }
                    }
                }
            }
        }
    }

    private fun updateSelectionStyles() {
        // Обновляем стили обоих деревьев
        sourceTree.refresh()
        targetTree.refresh()
    }

    private fun loadChildrenRecursive(parentItem: TreeItem<Field>) {
        // Если у элемента уже есть дети, просто раскрываем/скрываем
        if (parentItem.children.isNotEmpty() && parentItem.children[0].value.name != "Загрузка...") {
            parentItem.isExpanded = !parentItem.isExpanded
            return
        }

        // Очищаем детей (удаляем заглушку "Загрузка...")
        parentItem.children.clear()

        // Загружаем вложенные поля
        parentItem.value.nestedDto?.fields?.forEach { nestedField ->
            // Создаем копию поля (вручную, так как Field не data class)
            val fieldCopy = Field(
                name = nestedField.name,
                type = nestedField.type,
                complex = nestedField.complex,
                nestedDto = nestedField.nestedDto,
                path = nestedField.path
            )

            val childItem = TreeItem(fieldCopy)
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

            // Двойной клик для редактирования логики
            setOnMouseClicked { event ->
                if (event.clickCount == 2) {
                    val selected = selectionModel.selectedItem
                    if (selected != null) {
                        editMappingLogic(selected)
                    }
                }
            }
        }
    }

    private fun editMappingLogic(mapping: FieldMapping) {
        val dialog = Dialog<ButtonType>().apply {
            title = "Редактирование логики маппинга"
            headerText = "Редактируйте логику маппинга для поля:"
            contentText = "${mapping.sourceField?.getFullPath()} -> ${mapping.targetField?.getFullPath()}"

            dialogPane.buttonTypes.addAll(ButtonType.OK, ButtonType.CANCEL)

            val textArea = TextArea(mapping.mappingLogic).apply {
                prefRowCount = 5
                prefWidth = 400.0
            }

            dialogPane.content = vbox {
                add(textArea)
            }

            setResultConverter { buttonType ->
                if (buttonType == ButtonType.OK) {
                    mapping.mappingLogic = textArea.text
                    controller.updateMappingLogic(mapping)
                }
                buttonType
            }
        }

        dialog.showAndWait()
        updateMappingsTable()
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
        selectedSourceField = null
    }

    private fun updateTargetTree() {
        targetTree.root.children.clear()
        controller.targetDto?.fields?.forEach { field ->
            val item = createTreeItemRecursive(field)
            targetTree.root.children.add(item)
        }
        targetTree.root.isExpanded = true
        selectedTargetField = null
    }

    private fun createTreeItemRecursive(field: Field): TreeItem<Field> {
        // Создаем копию поля вручную
        val fieldCopy = Field(
            name = field.name,
            type = field.type,
            complex = field.complex,
            nestedDto = field.nestedDto,
            path = field.path
        )

        val item = TreeItem(fieldCopy)

        // Если поле сложное и имеет вложенный DTO, добавляем заглушку для ленивой загрузки
        if (field.complex && field.nestedDto != null) {
            val loadingItem = TreeItem(Field(name = "Загрузка...", type = "", complex = false))
            item.children.add(loadingItem)
        }

        return item
    }

    private fun addMapping() {
        if (selectedSourceField == null || selectedTargetField == null) {
            information("Ошибка", "Выберите поля в обоих деревьях")
            return
        }

        // Проверяем, что выбраны не корневые элементы и не заглушки загрузки
        if (selectedSourceField?.name == "Исходное DTO" ||
            selectedTargetField?.name == "Целевое DTO" ||
            selectedSourceField?.name == "Загрузка..." ||
            selectedTargetField?.name == "Загрузка..."
        ) {
            information("Ошибка", "Выберите конкретные поля DTO")
            return
        }

        // Получаем полные пути полей
        val sourcePath = getFieldPath(selectedSourceField!!, sourceTree)
        val targetPath = getFieldPath(selectedTargetField!!, targetTree)

        // Создаем копии полей с обновленными путями
        val sourceWithPath = Field(
            name = selectedSourceField!!.name,
            type = selectedSourceField!!.type,
            complex = selectedSourceField!!.complex,
            nestedDto = selectedSourceField!!.nestedDto,
            path = sourcePath
        )

        val targetWithPath = Field(
            name = selectedTargetField!!.name,
            type = selectedTargetField!!.type,
            complex = selectedTargetField!!.complex,
            nestedDto = selectedTargetField!!.nestedDto,
            path = targetPath
        )

        val mappingLogic = mappingLogicText.text
        val packageName = packageNameProperty.value

        controller.addMapping(sourceWithPath, targetWithPath, mappingLogic, packageName)
        updateMappingsTable()
        mappingLogicText.clear()

        // Сбрасываем выбранные поля
        selectedSourceField = null
        selectedTargetField = null
        updateSelectionStyles()
    }

    private fun getFieldPath(field: Field, tree: TreeView<Field>): String {
        // Ищем элемент в дереве, содержащий это поле
        val item = findTreeItemForField(tree.root, field)
        if (item != null) {
            return buildPath(item)
        }
        return field.name
    }

    private fun findTreeItemForField(root: TreeItem<Field>, field: Field): TreeItem<Field>? {
        if (root.value == field) {
            return root
        }

        for (child in root.children) {
            val found = findTreeItemForField(child, field)
            if (found != null) {
                return found
            }
        }

        return null
    }

    private fun buildPath(item: TreeItem<Field>): String {
        val pathSegments = mutableListOf<String>()
        var current: TreeItem<Field>? = item

        while (current != null && current.value.name != "Исходное DTO" && current.value.name != "Целевое DTO") {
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