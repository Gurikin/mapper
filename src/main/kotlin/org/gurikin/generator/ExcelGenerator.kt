package org.gurikin.generator

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.gurikin.model.MappingProject
import java.io.FileOutputStream

class ExcelGenerator {

    fun generateExcel(project: MappingProject) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Маппинг DTO")

        // Заголовки
        val headerRow = sheet.createRow(0)
        headerRow.createCell(0).setCellValue("Поле назначения")
        headerRow.createCell(1).setCellValue("Тип назначения")
        headerRow.createCell(2).setCellValue("Обязательность")
        headerRow.createCell(3).setCellValue("Поле источник")
        headerRow.createCell(4).setCellValue("Тип источника")
        headerRow.createCell(5).setCellValue("Логика маппинга")

        // Данные
        project.fieldMappings.forEachIndexed { index, mapping ->
            val row = sheet.createRow(index + 1)

            // Поле назначения
            row.createCell(0).setCellValue(mapping.targetField.getFullPath())
            row.createCell(1).setCellValue(mapping.targetField.type)
            row.createCell(2).setCellValue(mapping.targetField.requiredProperty.value)

            // Поле источник
            row.createCell(3).setCellValue(mapping.sourceField.getFullPath())
            row.createCell(4).setCellValue(mapping.sourceField.type)

            // Логика маппинга
            row.createCell(5).setCellValue(mapping.mappingLogic)
        }

        // Авто-размер колонок
        for (i in 0..6) {
            sheet.autoSizeColumn(i)
        }

        // Сохраняем файл
        val fileName = project.xlsFileName ?: "${project.projectName}_mapping.xlsx"
        FileOutputStream(fileName).use { output ->
            workbook.write(output)
        }

        workbook.close()
    }
}