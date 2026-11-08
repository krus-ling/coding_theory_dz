package com.example.test1internalrepresentation.feature.archiver.domain

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import kotlin.random.Random

class ArchiverUseCasesTest {

    private val compressUseCase = CompressHuffmanUseCase()
    private val decompressUseCase = DecompressHuffmanUseCase()

    @Test
    fun testTextRoundtrip() {
        val originalText = "Теория информации и кодирования в УрФУ. Оптимальные коды Хаффмана без потерь!"
        val originalBytes = originalText.toByteArray(StandardCharsets.UTF_8)
        val fileName = "test_document.txt"

        val compReport = compressUseCase(originalBytes, fileName)
        assertTrue(compReport.compressedSizeBytes > 0)
        assertTrue(compReport.codesMap.isNotEmpty())

        val decompReport = decompressUseCase(compReport.compressedData, "archive.huff")
        assertEquals(fileName, decompReport.restoredFileName)
        assertEquals(originalBytes.size.toLong(), decompReport.restoredSizeBytes)
        assertArrayEquals(originalBytes, decompReport.restoredData)
    }

    @Test
    fun testSingleByteRoundtrip() {
        val singleByte = byteArrayOf(0x42)
        val compReport = compressUseCase(singleByte, "one_byte.bin")
        val decompReport = decompressUseCase(compReport.compressedData, "one_byte.huff")

        assertEquals("one_byte.bin", decompReport.restoredFileName)
        assertEquals(1L, decompReport.restoredSizeBytes)
        assertArrayEquals(singleByte, decompReport.restoredData)
    }

    @Test
    fun testRandomBytesRoundtrip() {
        val randomBytes = Random(42).nextBytes(2048)
        val compReport = compressUseCase(randomBytes, "random.dat")
        val decompReport = decompressUseCase(compReport.compressedData, "archive.huff")

        assertEquals("random.dat", decompReport.restoredFileName)
        assertEquals(2048L, decompReport.restoredSizeBytes)
        assertArrayEquals(randomBytes, decompReport.restoredData)
    }

    @Test
    fun testEmptyBytesRoundtrip() {
        val empty = ByteArray(0)
        val compReport = compressUseCase(empty, "empty.bin")
        val decompReport = decompressUseCase(compReport.compressedData, "empty.huff")

        assertEquals("empty.bin", decompReport.restoredFileName)
        assertEquals(0L, decompReport.restoredSizeBytes)
        assertArrayEquals(empty, decompReport.restoredData)
    }

    @Test
    fun testPathTraversalSanitization() {
        // Zip slip attack simulation: file name containing path traversal
        val data = "Hello world".toByteArray(StandardCharsets.UTF_8)
        val compReport = compressUseCase(data, "../../etc/passwd")

        // Should be sanitized to just "passwd"
        assertEquals("passwd", compReport.originalFileName)

        val decompReport = decompressUseCase(compReport.compressedData, "evil.huff")
        assertEquals("passwd", decompReport.restoredFileName)
        assertFalse(decompReport.restoredFileName.contains("/"))
        assertFalse(decompReport.restoredFileName.contains(".."))
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidSignature_ThrowsException() {
        val corrupted = byteArrayOf('X'.code.toByte(), 'Y'.code.toByte(), 0, 0, 0, 0)
        decompressUseCase(corrupted, "corrupt.huff")
    }

    @Test(expected = Exception::class)
    fun testTruncatedArchive_ThrowsException() {
        val originalBytes = "Some longer text for compression".repeat(5).toByteArray(StandardCharsets.UTF_8)
        val compReport = compressUseCase(originalBytes, "file.txt")

        // Truncate the compressed data in the middle
        val truncated = compReport.compressedData.copyOf(compReport.compressedData.size / 2)
        decompressUseCase(truncated, "truncated.huff")
    }
}
