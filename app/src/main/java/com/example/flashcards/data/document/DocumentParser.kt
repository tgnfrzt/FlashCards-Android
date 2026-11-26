package com.example.flashcards.data.document

import android.net.Uri
import com.example.flashcards.util.AppResult

/**
 * Extracts plain text from a document file.
 * Implementations must be safe to call from a coroutine dispatcher (typically IO).
 */
interface DocumentParser {
    /**
     * @param uri Content URI from Android Storage Access Framework
     * @return [AppResult.Success] with extracted text, or [AppResult.Error]
     */
    suspend fun extractText(uri: Uri): AppResult<String>

    /** File extensions this parser handles, lowercase without dot, e.g. "docx" */
    val supportedExtensions: List<String>
}
