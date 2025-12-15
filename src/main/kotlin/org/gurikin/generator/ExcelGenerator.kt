package org.gurikin.generator

import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.gurikin.model.MappingProject
import java.io.File
import java.io.FileOutputStream

class ExcelGenerator {
    fun generateExcel(project: MappingProject) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Маппинг DTO")

        // Заголовки
        val headerRow = sheet.createRow(0)
        headerRow.createCell(0).setCellValue("Поле назначения")
        headerRow.createCell(1).setCellValue("Поле источник")
        headerRow.createCell(2).setCellValue("Логика маппинга")

        // Данные
        project.fieldMappings.forEachIndexed { index, mapping ->
            val row = sheet.createRow(index + 1)
            row.createCell(0).setCellValue("${mapping.targetField?.name}: ${mapping.targetField?.type}")
            row.createCell(1).setCellValue("${mapping.sourceField?.name}: ${mapping.sourceField?.type}")
            row.createCell(2).setCellValue(mapping.mappingLogic)
        }

        // Авто-размер колонок
        for (i in 0..2) {
            sheet.autoSizeColumn(i)
        }

        // Сохраняем файл
        FileOutputStream("${project.projectName}_mapping.xlsx").use { output ->
            workbook.write(output)
        }

        workbook.close()
    }
}