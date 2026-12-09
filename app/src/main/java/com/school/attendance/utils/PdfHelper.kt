package com.school.attendance.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStream

object PdfHelper {

    data class MonthlyAttendanceRow(
        val rollNumber: String,
        val name: String,
        val presentDays: Int,
        val absentDays: Int,
        val missingExitDays: Int
    )

    data class ExamSummaryRow(
        val rollNumber: String,
        val name: String,
        val paperName: String,
        val obtainedMarks: Double,
        val totalMarks: Double
    )

    fun createMonthlyAttendancePdf(
        context: Context,
        schoolName: String,
        yearMonth: String,
        rows: List<MonthlyAttendanceRow>
    ): Result<String> {
        val lines = buildList {
            add("School / Institute: $schoolName")
            add("Monthly Attendance Report: $yearMonth")
            add("------------------------------------------------------------")
            add("Roll | Name | Present | Absent | Missing Exit")
            add("------------------------------------------------------------")
            rows.forEach { r ->
                add("${r.rollNumber} | ${r.name} | ${r.presentDays} | ${r.absentDays} | ${r.missingExitDays}")
            }
        }
        return writeSimplePdf(context, "Attendance_${yearMonth}.pdf", lines)
    }

    fun createExamSummaryPdf(
        context: Context,
        schoolName: String,
        paperName: String,
        rows: List<ExamSummaryRow>
    ): Result<String> {
        val safePaper = paperName.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val lines = buildList {
            add("School / Institute: $schoolName")
            add("Exam Notice Board Result - Paper: $paperName")
            add("------------------------------------------------------------")
            add("Roll | Name | Marks")
            add("------------------------------------------------------------")
            rows.forEach { r ->
                add("${r.rollNumber} | ${r.name} | ${r.obtainedMarks} / ${r.totalMarks}")
            }
        }
        return writeSimplePdf(context, "ExamResult_${safePaper}.pdf", lines)
    }

    private fun writeSimplePdf(
        context: Context,
        fileName: String,
        lines: List<String>
    ): Result<String> {
        return try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val marginX = 36f
            var yPos = 48f
            var pageNumber = 1

            val paint = Paint().apply {
                textSize = 11f
                isAntiAlias = true
            }

            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page: PdfDocument.Page = pdfDocument.startPage(pageInfo)
            var canvas: Canvas = page.canvas

            for (line in lines) {
                if (yPos > pageHeight - 40f) {
                    pdfDocument.finishPage(page)
                    pageNumber += 1
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPos = 48f
                }
                canvas.drawText(line, marginX, yPos, paint)
                yPos += 20f
            }

            pdfDocument.finishPage(page)

            val savedPath = savePdfToDownloads(context, fileName, pdfDocument)
            pdfDocument.close()
            Result.success(savedPath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun savePdfToDownloads(
        context: Context,
        fileName: String,
        pdfDocument: PdfDocument
    ): String {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val itemUri = resolver.insert(collection, contentValues)
            ?: throw IllegalStateException("ڈاؤن لوڈ فولڈر میں PDF فائل نہیں بن سکی۔")

        val outputStream: OutputStream = resolver.openOutputStream(itemUri)
            ?: throw IllegalStateException("PDF فائل کھولنے میں مسئلہ آیا۔")

        outputStream.use { stream ->
            pdfDocument.writeTo(stream)
        }

        contentValues.clear()
        contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(itemUri, contentValues, null, null)

        return "${Environment.DIRECTORY_DOWNLOADS}/$fileName"
    }
}
