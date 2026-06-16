package com.streaming.sales.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.data.database.entity.VentaEntity
import com.streaming.sales.data.database.entity.CategoriaEntity
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

object ExportUtils {

    fun exportToExcel(
        context: Context,
        clientes: List<ClienteEntity>,
        ventas: List<VentaEntity>,
        categorias: List<CategoriaEntity>
    ) {
        try {
            val workbook = XSSFWorkbook()

            val clienteSheet = workbook.createSheet("Clientes")
            val clienteHeader = clienteSheet.createRow(0)
            clienteHeader.createCell(0).setCellValue("ID")
            clienteHeader.createCell(1).setCellValue("Nombre")
            clienteHeader.createCell(2).setCellValue("Teléfono")
            clienteHeader.createCell(3).setCellValue("Observaciones")
            clienteHeader.createCell(4).setCellValue("Fecha Registro")

            clientes.forEachIndexed { index, c ->
                val row = clienteSheet.createRow(index + 1)
                row.createCell(0).setCellValue(c.id.toDouble())
                row.createCell(1).setCellValue(c.nombre)
                row.createCell(2).setCellValue(c.telefono)
                row.createCell(3).setCellValue(c.observacion)
                row.createCell(4).setCellValue(DateUtils.formatDate(c.fechaRegistro))
            }

            val ventaSheet = workbook.createSheet("Ventas")
            val ventaHeader = ventaSheet.createRow(0)
            ventaHeader.createCell(0).setCellValue("ID")
            ventaHeader.createCell(1).setCellValue("Cliente ID")
            ventaHeader.createCell(2).setCellValue("Categoría ID")
            ventaHeader.createCell(3).setCellValue("Costo")
            ventaHeader.createCell(4).setCellValue("Precio Venta")
            ventaHeader.createCell(5).setCellValue("Ganancia")
            ventaHeader.createCell(6).setCellValue("Fecha Venta")
            ventaHeader.createCell(7).setCellValue("Fecha Vencimiento")
            ventaHeader.createCell(8).setCellValue("Estado")
            ventaHeader.createCell(9).setCellValue("Pagada")

            ventas.forEachIndexed { index, v ->
                val row = ventaSheet.createRow(index + 1)
                row.createCell(0).setCellValue(v.id.toDouble())
                row.createCell(1).setCellValue(v.clienteId.toDouble())
                row.createCell(2).setCellValue(v.categoriaId.toDouble())
                row.createCell(3).setCellValue(v.costo)
                row.createCell(4).setCellValue(v.precioVenta)
                row.createCell(5).setCellValue(v.ganancia)
                row.createCell(6).setCellValue(DateUtils.formatDate(v.fechaVenta))
                row.createCell(7).setCellValue(DateUtils.formatDate(v.fechaVencimiento))
                row.createCell(8).setCellValue(v.estado)
                row.createCell(9).setCellValue(if (v.pagada) "Sí" else "No")
            }

            val fileName = "StreamingSales_${DateUtils.formatDate(System.currentTimeMillis()).replace("/", "-")}.xlsx"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { os ->
                        workbook.write(os)
                    }
                }
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(dir, fileName)
                FileOutputStream(file).use { os ->
                    workbook.write(os)
                }
            }

            workbook.close()
            Toast.makeText(context, "Exportado a Excel: $fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al exportar: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    fun exportToPdf(
        context: Context,
        clientes: List<ClienteEntity>,
        ventas: List<VentaEntity>,
        categorias: List<CategoriaEntity>
    ) {
        try {
            val fileName = "StreamingSales_${DateUtils.formatDate(System.currentTimeMillis()).replace("/", "-")}.pdf"

            val writer = com.itextpdf.kernel.pdf.PdfWriter(fileName)
            val pdf = com.itextpdf.kernel.pdf.PdfDocument(writer)
            val document = com.itextpdf.layout.Document(pdf)

            document.add(com.itextpdf.layout.element.Paragraph("Reporte Streaming Sales")
                .setFontSize(20f)
                .setBold())
            document.add(com.itextpdf.layout.element.Paragraph("Generado: ${DateUtils.formatDateDisplay(System.currentTimeMillis())}"))

            document.add(com.itextpdf.layout.element.Paragraph("\nCLIENTES").setBold().setFontSize(16f))
            clientes.forEach { c ->
                document.add(com.itextpdf.layout.element.Paragraph(
                    "${c.nombre} - ${c.telefono} - ${DateUtils.formatDate(c.fechaRegistro)}"
                ))
            }

            document.add(com.itextpdf.layout.element.Paragraph("\nVENTAS").setBold().setFontSize(16f))
            ventas.forEach { v ->
                document.add(com.itextpdf.layout.element.Paragraph(
                    "Venta #${v.id}: ${v.estado} - ${Formatters.formatCurrency(v.precioVenta)} - Vence: ${DateUtils.formatDate(v.fechaVencimiento)}"
                ))
            }

            document.close()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { os ->
                        val file = File(context.cacheDir, fileName)
                        os.write(file.readBytes())
                        file.delete()
                    }
                }
            }

            Toast.makeText(context, "Exportado a PDF: $fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al exportar PDF: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
}
