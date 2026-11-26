package com.example.flashcards.data.document

import android.content.Context
import android.net.Uri
import com.example.flashcards.util.AppResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.zip.ZipInputStream
import javax.inject.Inject

/**
 * Parses .docx files WITHOUT Apache POI — uses raw ZIP+XML parsing.
 *
 * A .docx file is a ZIP archive containing word/document.xml.
 * We extract that file and strip XML tags, which gives clean paragraph text
 * for the vast majority of real documents.
 *
 * This keeps the dependency footprint small (~0 extra MB) while handling
 * normally formatted study documents correctly.
 *
 * Limitations:
 * - Text in text boxes, headers/footers, and some SmartArt may be missed.
 * - These edge cases are rare in typical study material.
 */
class DocxParser @Inject constructor(
    @ApplicationContext private val context: Context
) : DocumentParser {

    override val supportedExtensions = listOf("docx")

    override suspend fun extractText(uri: Uri): AppResult<String> =
        withContext(Dispatchers.IO) {
            AppResult.ofSuspend {
                val inputStream: InputStream = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalArgumentException("Nu s-a putut deschide fișierul")
                inputStream.use { stream ->
                    val text = extractFromDocxStream(stream)
                    if (text.isBlank()) throw IllegalStateException("Documentul nu conține text extractibil")
                    text
                }
            }
        }

    private fun extractFromDocxStream(stream: InputStream): String {
        val zip = ZipInputStream(stream)
        var entry = zip.nextEntry
        while (entry != null) {
            if (entry.name == "word/document.xml") {
                val xmlBytes = zip.readBytes()
                val xmlText = String(xmlBytes, Charsets.UTF_8)
                return parseDocumentXml(xmlText)
            }
            entry = zip.nextEntry
        }
        throw IllegalStateException("Fișierul nu este un .docx valid (nu conține word/document.xml)")
    }

    /**
     * Converts raw document.xml content into readable paragraphs.
     *
     * Strategy:
     * 1. Extract text runs (<w:t>) preserving spaces.
     * 2. Separate paragraphs (<w:p>) with newlines.
     * 3. Strip all remaining XML tags.
     */
    private fun parseDocumentXml(xml: String): String {
        // Mark paragraph boundaries before stripping tags
        var processed = xml
            .replace(Regex("<w:p[ >]"), "\n<w:p ")  // paragraph start → newline
            .replace("</w:p>", "\n")                 // paragraph end → newline

        // Preserve spaces that Word marks with xml:space="preserve"
        processed = processed.replace(Regex("<w:t[^>]*>"), "")
        // Strip all remaining XML tags
        processed = processed.replace(Regex("<[^>]+>"), "")

        // Decode common XML entities
        processed = processed
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#xA;", "\n")
            .replace("&#xD;", "\r")

        // Normalise whitespace: collapse multiple blank lines to max 2
        return processed
            .lines()
            .joinToString("\n") { it.trimEnd() }
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }
}
