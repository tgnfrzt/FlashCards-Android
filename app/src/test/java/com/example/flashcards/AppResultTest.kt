package com.example.flashcards

import com.example.flashcards.util.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AppResultTest {

    @Test
    fun `Success isSuccess is true`() {
        val result: AppResult<Int> = AppResult.Success(42)
        assertTrue(result.isSuccess)
        assertFalse(result.isError)
    }

    @Test
    fun `Error isError is true`() {
        val result: AppResult<Int> = AppResult.Error("oops")
        assertTrue(result.isError)
        assertFalse(result.isSuccess)
    }

    @Test
    fun `getOrNull returns data on success`() {
        val result: AppResult<String> = AppResult.Success("hello")
        assertEquals("hello", result.getOrNull())
    }

    @Test
    fun `getOrNull returns null on error`() {
        val result: AppResult<String> = AppResult.Error("fail")
        assertNull(result.getOrNull())
    }

    @Test
    fun `map transforms success value`() {
        val result: AppResult<Int> = AppResult.Success(5)
        val mapped = result.map { it * 2 }
        assertEquals(10, (mapped as AppResult.Success).data)
    }

    @Test
    fun `map propagates error unchanged`() {
        val result: AppResult<Int> = AppResult.Error("fail")
        val mapped = result.map { it * 2 }
        assertTrue(mapped.isError)
    }

    @Test
    fun `of wraps successful computation`() {
        val result = AppResult.of { 42 }
        assertEquals(42, (result as AppResult.Success).data)
    }

    @Test
    fun `of wraps thrown exception as Error`() {
        val result = AppResult.of { throw RuntimeException("boom") }
        assertTrue(result.isError)
        assertEquals("boom", (result as AppResult.Error).message)
    }

    @Test
    fun `ofSuspend wraps successful suspend computation`() = runTest {
        val result = AppResult.ofSuspend { "test" }
        assertEquals("test", (result as AppResult.Success).data)
    }

    @Test
    fun `ofSuspend wraps exception in suspend block`() = runTest {
        val result = AppResult.ofSuspend { throw IllegalStateException("suspend fail") }
        assertTrue(result.isError)
    }
}
