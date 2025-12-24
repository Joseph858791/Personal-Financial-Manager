package com.example.personal_financial_manager.data.service

import android.content.Context
import com.example.personal_financial_manager.data.entity.TransactionEntity
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExcelService(private val context: Context) {

    fun exportTransactions(transactions: List<TransactionEntity>): File? {
        return try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Transactions")

            // Header Row
            val headerRow = sheet.createRow(0)
            headerRow.createCell(0).setCellValue("ID")
            headerRow.createCell(1).setCellValue("Date")
            headerRow.createCell(2).setCellValue("Type")
            headerRow.createCell(3).setCellValue("Amount")
            headerRow.createCell(4).setCellValue("Category")
            headerRow.createCell(5).setCellValue("Note")

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            // Data Rows
            for ((index, t) in transactions.withIndex()) {
                val row = sheet.createRow(index + 1)
                row.createCell(0).setCellValue(t.id.toDouble())
                row.createCell(1).setCellValue(dateFormat.format(Date(t.timestamp)))
                row.createCell(2).setCellValue(t.type)
                row.createCell(3).setCellValue(t.amount)
                row.createCell(4).setCellValue(t.categoryId?.toString() ?: "N/A")
                row.createCell(5).setCellValue(t.note ?: "")
            }

            // Save to file
            val fileName = "PFM_Export_${System.currentTimeMillis()}.xlsx"
            val file = File(context.getExternalFilesDir(null), fileName)
            val fileOut = FileOutputStream(file)
            workbook.write(fileOut)
            fileOut.close()
            workbook.close()
            
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
