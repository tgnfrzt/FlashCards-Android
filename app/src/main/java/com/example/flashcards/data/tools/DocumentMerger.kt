package com.example.flashcards.data.tools

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.flashcards.data.document.DocxParser
import com.example.flashcards.data.document.PdfParser
import com.example.flashcards.util.AppResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

data class SelectedMergeItem(
    val uri: Uri,
    val fileName: String,
    val mimeType: String
)

class DocumentMerger @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pdfParser: PdfParser,
    private val docxParser: DocxParser
) {

    suspend fun mergeToPdf(
        items: List<SelectedMergeItem>,
        outputStream: OutputStream
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        AppResult.ofSuspend {
            if (items.isEmpty()) throw IllegalArgumentException("Nu ai selectat niciun fișier.")

            val pdfDocument = PdfDocument()
            var pageNumber = 1

            for (item in items) {
                when {
                    item.mimeType.startsWith("image/") || isImageExtension(item.fileName) -> {
                        pageNumber = renderImageToPdf(pdfDocument, item.uri, pageNumber)
                    }
                    item.fileName.endsWith(".docx", ignoreCase = true) -> {
                        val textResult = docxParser.extractText(item.uri)
                        if (textResult.isSuccess) {
                            val text = (textResult as AppResult.Success).data
                            pageNumber = renderTextToPdf(pdfDocument, text, pageNumber)
                        }
                    }
                    item.fileName.endsWith(".pdf", ignoreCase = true) -> {
                        val textResult = pdfParser.extractText(item.uri)
                        if (textResult.isSuccess) {
                            val text = (textResult as AppResult.Success).data
                            pageNumber = renderTextToPdf(pdfDocument, text, pageNumber)
                        }
                    }
                }
            }

            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
        }
    }

    private fun renderImageToPdf(pdfDocument: PdfDocument, imageUri: Uri, startPageNum: Int): Int {
        val inputStream: InputStream = context.contentResolver.openInputStream(imageUri) ?: return startPageNum
        val bitmap = BitmapFactory.decodeStream(inputStream) ?: return startPageNum

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, startPageNum).create() // A4 at 72dpi
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Fit bitmap to A4 page
        val scale = minOf(595f / bitmap.width, 842f / bitmap.height)
        val scaledWidth = bitmap.width * scale
        val scaledHeight = bitmap.height * scale
        val left = (595f - scaledWidth) / 2f
        val top = (842f - scaledHeight) / 2f

        val destRect = RectF(left, top, left + scaledWidth, top + scaledHeight)
        canvas.drawBitmap(bitmap, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))

        pdfDocument.finishPage(page)
        bitmap.recycle()
        return startPageNum + 1
    }

    private fun renderTextToPdf(pdfDocument: PdfDocument, text: String, startPageNum: Int): Int {
        var pageNum = startPageNum
        val paint = Paint().apply {
            textSize = 12f
            isAntiAlias = true
        }

        val margin = 50f
        val pageWidth = 595f
        val pageHeight = 842f
        val maxTextWidth = pageWidth - (margin * 2)
        val lineHeight = 16f

        var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        var y = margin + lineHeight

        val lines = text.split("\n")
        for (line in lines) {
            val words = line.split(" ")
            var currentLine = ""

            for (word in words) {
                val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(testLine) <= maxTextWidth) {
                    currentLine = testLine
                } else {
                    canvas.drawText(currentLine, margin, y, paint)
                    y += lineHeight
                    if (y > pageHeight - margin) {
                        pdfDocument.finishPage(page)
                        pageNum++
                        pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        y = margin + lineHeight
                    }
                    currentLine = word
                }
            }

            if (currentLine.isNotEmpty()) {
                canvas.drawText(currentLine, margin, y, paint)
                y += lineHeight
                if (y > pageHeight - margin) {
                    pdfDocument.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = margin + lineHeight
                }
            }
        }

        pdfDocument.finishPage(page)
        return pageNum + 1
    }

    private fun isImageExtension(fileName: String): Boolean {
        val lower = fileName.lowercase()
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp")
    }
}
