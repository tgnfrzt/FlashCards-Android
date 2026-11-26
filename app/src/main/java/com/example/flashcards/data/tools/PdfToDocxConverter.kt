package com.example.flashcards.data.tools

import android.content.Context
import android.net.Uri
import com.example.flashcards.data.document.PdfParser
import com.example.flashcards.util.AppResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject

class PdfToDocxConverter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pdfParser: PdfParser
) {

    suspend fun convertPdfToDocx(
        pdfUri: Uri,
        outputStream: OutputStream
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        AppResult.ofSuspend {
            val textResult = pdfParser.extractText(pdfUri)
            if (textResult.isError) {
                throw IllegalStateException((textResult as AppResult.Error).message)
            }
            val text = (textResult as AppResult.Success).data
            if (text.isBlank()) {
                throw IllegalStateException("Fișierul PDF nu conține text extras.")
            }

            createDocxZip(text, outputStream)
        }
    }

    private fun createDocxZip(text: String, outputStream: OutputStream) {
        val zos = ZipOutputStream(outputStream)

        // 1. [Content_Types].xml
        zos.putNextEntry(ZipEntry("[Content_Types].xml"))
        zos.write(CONTENT_TYPES_XML.toByteArray(Charsets.UTF_8))
        zos.closeEntry()

        // 2. _rels/.rels
        zos.putNextEntry(ZipEntry("_rels/.rels"))
        zos.write(RELS_XML.toByteArray(Charsets.UTF_8))
        zos.closeEntry()

        // 3. word/_rels/document.xml.rels
        zos.putNextEntry(ZipEntry("word/_rels/document.xml.rels"))
        zos.write(DOC_RELS_XML.toByteArray(Charsets.UTF_8))
        zos.closeEntry()

        // 4. word/document.xml
        zos.putNextEntry(ZipEntry("word/document.xml"))
        val documentXml = buildDocumentXml(text)
        zos.write(documentXml.toByteArray(Charsets.UTF_8))
        zos.closeEntry()

        zos.finish()
    }

    private fun buildDocumentXml(text: String): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">""")
        sb.append("<w:body>")

        val paragraphs = text.split("\n")
        for (p in paragraphs) {
            val trimmed = escapeXml(p.trim())
            if (trimmed.isNotEmpty()) {
                sb.append("<w:p><w:r><w:t xml:space=\"preserve\">").append(trimmed).append("</w:t></w:r></w:p>")
            } else {
                sb.append("<w:p/>")
            }
        }

        sb.append("</w:body></w:document>")
        return sb.toString()
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    companion object {
        private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""

        private const val RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

        private const val DOC_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>"""
    }
}
