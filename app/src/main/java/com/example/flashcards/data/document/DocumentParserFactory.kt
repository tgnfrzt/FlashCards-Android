package com.example.flashcards.data.document

import android.net.Uri
import com.example.flashcards.util.AppResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Routes document parsing to the correct implementation based on file extension.
 * Acts as the single entry point for document import in the rest of the app.
 */
@Singleton
class DocumentParserFactory @Inject constructor(
    private val docxParser: DocxParser,
    private val pdfParser: PdfParser
) {
    private val parsers: List<DocumentParser> = listOf(docxParser, pdfParser)

    /**
     * Extracts text from [uri], selecting the appropriate parser by file extension.
     * @param fileName Original file name (used to determine extension).
     */
    suspend fun extractText(uri: Uri, fileName: String): AppResult<String> {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        val parser = parsers.firstOrNull { extension in it.supportedExtensions }
            ?: return AppResult.Error("Tipul de fișier '.$extension' nu este suportat. Folosește .docx sau .pdf.")
        return parser.extractText(uri)
    }

    fun getSupportedExtensions(): List<String> =
        parsers.flatMap { it.supportedExtensions }
}
