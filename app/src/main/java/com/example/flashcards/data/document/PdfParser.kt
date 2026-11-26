package com.example.flashcards.data.document

import android.content.Context
import android.net.Uri
import com.example.flashcards.util.AppResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.zip.Inflater
import javax.inject.Inject

/**
 * Extracts selectable text from PDF files.
 *
 * Handles both uncompressed text streams and compressed streams (FlateDecode/zlib),
 * as well as hex-encoded strings (<...>) and array-formatted text (TJ).
 */
class PdfParser @Inject constructor(
    @ApplicationContext private val context: Context
) : DocumentParser {

    override val supportedExtensions = listOf("pdf")

    override suspend fun extractText(uri: Uri): AppResult<String> =
        withContext(Dispatchers.IO) {
            AppResult.ofSuspend {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalArgumentException("Nu s-a putut deschide fișierul PDF")
                val bytes = inputStream.use { it.readBytes() }
                val text = extractTextFromPdfBytes(bytes)
                if (text.isBlank()) {
                    throw IllegalStateException(
                        "Nu s-a putut extrage text din PDF. " +
                        "Fișierul poate fi scanat sau bazat pe imagini. " +
                        "Încearcă să exporți materialul ca .docx."
                    )
                }
                text
            }
        }

    /**
     * Decompresses all stream objects in the PDF and extracts text layer content.
     */
    private fun extractTextFromPdfBytes(bytes: ByteArray): String {
        val decompressedStreams = extractAndDecompressStreams(bytes)
        val sb = StringBuilder()

        for (streamText in decompressedStreams) {
            val extracted = parseTextFromContentStream(streamText)
            if (extracted.isNotBlank()) {
                sb.append(extracted).append("\n")
            }
        }

        var result = sb.toString().trim()

        // Fallback: If no structured BT...ET blocks were found, try direct pass over ISO_8859_1 content
        if (result.isBlank()) {
            val rawContent = String(bytes, Charsets.ISO_8859_1)
            result = parseTextFromContentStream(rawContent)
        }

        return result
            .replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex("(\r?\n\\s*){3,}"), "\n\n")
            .trim()
    }

    /**
     * Finds `stream` ... `endstream` byte blocks in the PDF, checks if they are FlateDecode compressed,
     * decompresses them using Inflater, and returns the stream texts.
     */
    private fun extractAndDecompressStreams(bytes: ByteArray): List<String> {
        val streams = mutableListOf<String>()
        val streamKeyword = "stream".toByteArray(Charsets.ISO_8859_1)
        val endstreamKeyword = "endstream".toByteArray(Charsets.ISO_8859_1)

        var pos = 0
        while (pos < bytes.size) {
            val startPos = indexOf(bytes, streamKeyword, pos)
            if (startPos == -1) break

            // Skip "stream\r\n" or "stream\n"
            var dataStart = startPos + streamKeyword.size
            if (dataStart < bytes.size && bytes[dataStart] == '\r'.code.toByte()) dataStart++
            if (dataStart < bytes.size && bytes[dataStart] == '\n'.code.toByte()) dataStart++

            val endPos = indexOf(bytes, endstreamKeyword, dataStart)
            if (endPos == -1) break

            var dataEnd = endPos
            if (dataEnd > dataStart && bytes[dataEnd - 1] == '\n'.code.toByte()) dataEnd--
            if (dataEnd > dataStart && bytes[dataEnd - 1] == '\r'.code.toByte()) dataEnd--

            if (dataEnd > dataStart) {
                val streamBytes = bytes.copyOfRange(dataStart, dataEnd)

                // Check dictionary before stream for /FlateDecode or /Flate
                val dictBytes = bytes.copyOfRange(maxOf(0, startPos - 300), startPos)
                val dictString = String(dictBytes, Charsets.ISO_8859_1)
                val isFlate = dictString.contains("/Flate") || dictString.contains("/FlateDecode")

                val decompressed = if (isFlate) decompressZlib(streamBytes) else streamBytes
                val streamContent = String(decompressed ?: streamBytes, Charsets.ISO_8859_1)
                streams.add(streamContent)
            }

            pos = endPos + endstreamKeyword.size
        }

        return streams
    }

    private fun decompressZlib(compressed: ByteArray): ByteArray? {
        return try {
            val inflater = Inflater()
            inflater.setInput(compressed)
            val bos = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count == 0 && inflater.needsInput()) break
                bos.write(buffer, 0, count)
            }
            inflater.end()
            bos.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun indexOf(array: ByteArray, target: ByteArray, start: Int): Int {
        outer@ for (i in start..array.size - target.size) {
            for (j in target.indices) {
                if (array[i + j] != target[j]) continue@outer
            }
            return i
        }
        return -1
    }

    /**
     * Parses PDF operators inside content stream text (BT ... ET, Tj, TJ, ', ").
     */
    private fun parseTextFromContentStream(streamText: String): String {
        val sb = StringBuilder()
        val btEtPattern = Regex("BT[\\s\\S]*?ET", RegexOption.DOT_MATCHES_ALL)
        val matches = btEtPattern.findAll(streamText)

        for (block in matches) {
            val blockText = block.value

            // 1. Array strings: [(text) -10 (more)] TJ or [<48656c6c6f>] TJ
            val tjArrayPattern = Regex("""\[([^\]]*)\]\s*TJ""", RegexOption.IGNORE_CASE)
            tjArrayPattern.findAll(blockText).forEach { m ->
                val innerContent = m.groupValues[1]
                extractStringsFromTjGroup(innerContent, sb)
                sb.append(" ")
            }

            // 2. Single strings: (text) Tj or <hex> Tj or (text) ' or (text) "
            val tjSinglePattern = Regex("""(\([^)]*\)|<[0-9a-fA-F\s]+>)\s*(Tj|'|")""")
            tjSinglePattern.findAll(blockText).forEach { m ->
                val stringToken = m.groupValues[1]
                decodeAndAppendPdfToken(stringToken, sb)
                if (m.groupValues[2] == "'" || m.groupValues[2] == "\"") {
                    sb.append("\n")
                } else {
                    sb.append(" ")
                }
            }

            sb.append("\n")
        }

        return sb.toString()
    }

    private fun extractStringsFromTjGroup(group: String, sb: StringBuilder) {
        // Find all (...) or <...> inside TJ array
        val tokenPattern = Regex("""\([^)]*\)|<[0-9a-fA-F\s]+>""")
        tokenPattern.findAll(group).forEach { tokenMatch ->
            decodeAndAppendPdfToken(tokenMatch.value, sb)
        }
    }

    private fun decodeAndAppendPdfToken(token: String, sb: StringBuilder) {
        if (token.startsWith("(") && token.endsWith(")")) {
            val raw = token.substring(1, token.length - 1)
            sb.append(decodePdfString(raw))
        } else if (token.startsWith("<") && token.endsWith(">")) {
            val hex = token.substring(1, token.length - 1).replace("\\s+".toRegex(), "")
            sb.append(decodeHexPdfString(hex))
        }
    }

    private fun decodeHexPdfString(hex: String): String {
        return try {
            val sb = StringBuilder()
            var i = 0
            while (i < hex.length) {
                if (i + 1 < hex.length) {
                    val code = hex.substring(i, i + 2).toInt(16)
                    if (code in 32..126 || code in 160..255 || code == 10 || code == 13) {
                        sb.append(code.toChar())
                    }
                    i += 2
                } else {
                    break
                }
            }
            sb.toString()
        } catch (_: Exception) {
            ""
        }
    }

    private fun decodePdfString(raw: String): String {
        var text = raw
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\(", "(")
            .replace("\\)", ")")
            .replace("\\\\", "\\")

        // Replace octal escapes \ddd
        val octalPattern = Regex("""\\([0-7]{1,3})""")
        text = octalPattern.replace(text) { match ->
            try {
                val code = match.groupValues[1].toInt(8)
                code.toChar().toString()
            } catch (_: Exception) {
                match.value
            }
        }

        return text
    }
}
