package com.example.test1internalrepresentation.feature.barcodes

import com.example.test1internalrepresentation.feature.barcodes.domain.BarcodesUseCase
import com.example.test1internalrepresentation.feature.barcodes.domain.QrEccLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BarcodesTests {

    private val barcodesUseCase = BarcodesUseCase()

    @Test
    fun testEan13_ChecksumAndPattern() {
        val result = barcodesUseCase.generateEan13("460123456789")
        assertEquals(13, result.formattedCode.length)
        assertTrue(result.bitPattern.isNotEmpty())
        assertTrue(result.bitPattern.all { it == 0 || it == 1 })
    }

    @Test
    fun testCode128_Pattern() {
        val result = barcodesUseCase.generateCode128("TEST-128")
        assertTrue(result.bitPattern.isNotEmpty())
        assertTrue(result.bitPattern.all { it == 0 || it == 1 })
    }

    @Test
    fun testQrCode_GenerationAndStressTest() {
        val matrix = barcodesUseCase.generateQrMatrix("URFU", QrEccLevel.H)
        assertEquals(21, matrix.size)
        assertEquals(21, matrix[0].size)

        // Стресс-тест помехоустойчивости с кодом Рида-Соломона
        val stressResult = barcodesUseCase.stressTestQr(
            text = "URFU-2026",
            eccLevel = QrEccLevel.H,
            noisePercent = 0.15,
            scratchCorner = false
        )
        assertTrue("At 15% damage with Level H (30% capacity), recovery should succeed", stressResult.isRecoveredSuccessfully)
        assertEquals("URFU-2026", stressResult.decodedText)
    }
}
