package com.example.flashcards

import com.example.flashcards.data.ai.AIConfig
import com.example.flashcards.data.ai.AIProvider
import com.example.flashcards.data.ai.AIServiceFactory
import com.example.flashcards.data.ai.ApiRateLimiter
import com.example.flashcards.data.preferences.AIPreferencesManager
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.Deflater
import java.util.zip.Inflater

class PdfParserTest {

    @Test
    fun `flateDecode stream decompression logic works correctly`() {
        val originalText = "BT (Anatomia omului - Sistemul nervos) Tj ET"
        val deflater = Deflater()
        deflater.setInput(originalText.toByteArray(Charsets.ISO_8859_1))
        deflater.finish()

        val bos = ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        while (!deflater.finished()) {
            val count = deflater.deflate(buffer)
            bos.write(buffer, 0, count)
        }
        deflater.end()

        val compressedBytes = bos.toByteArray()
        assertTrue(compressedBytes.isNotEmpty())

        // Test inflater decompression
        val inflater = Inflater()
        inflater.setInput(compressedBytes)
        val decompressedBos = ByteArrayOutputStream()
        val buf = ByteArray(1024)
        while (!inflater.finished()) {
            val count = inflater.inflate(buf)
            if (count == 0 && inflater.needsInput()) break
            decompressedBos.write(buf, 0, count)
        }
        inflater.end()

        val decompressedText = String(decompressedBos.toByteArray(), Charsets.ISO_8859_1)
        assertEquals(originalText, decompressedText)
    }

    @Test
    fun `ai service factory throws clear error when api key is missing`() {
        val preferencesManager = mockk<AIPreferencesManager>()
        every { preferencesManager.getCloudApiKey() } returns ""

        val factory = AIServiceFactory(preferencesManager, ApiRateLimiter())
        val geminiConfig = AIConfig(provider = AIProvider.GEMINI)

        val exception = assertThrows(IllegalStateException::class.java) {
            factory.createFlashcardGenerator(geminiConfig)
        }

        assertTrue(exception.message?.contains("Google Gemini nu este configurată") == true)
    }

    @Test
    fun `ai service factory returns mock when mock provider selected`() {
        val preferencesManager = mockk<AIPreferencesManager>()
        val factory = AIServiceFactory(preferencesManager, com.example.flashcards.data.ai.ApiRateLimiter())
        val mockConfig = AIConfig(provider = AIProvider.MOCK)

        val generator = factory.createFlashcardGenerator(mockConfig)
        assertNotNull(generator)
    }
}
