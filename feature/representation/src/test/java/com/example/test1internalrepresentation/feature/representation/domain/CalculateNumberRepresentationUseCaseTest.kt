package com.example.test1internalrepresentation.feature.representation.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateNumberRepresentationUseCaseTest {

    private val useCase = CalculateNumberRepresentationUseCase()

    @Test
    fun testPositiveAndNegative_MethodPreset() {
        val result = useCase.execute(-74, 12)
        assertEquals(-62, result.decimalResult)
        assertEquals(8, result.binaryResult.length)
        // -62 in 8-bit two's complement is 11000010 (194 or 256 - 62 = 194)
        assertEquals("11000010", result.binaryResult)
        assertTrue(result.verification.last().contains("Все сходится ✔"))
    }

    @Test
    fun testOppositeSigns() {
        val result = useCase.execute(52, -30)
        assertEquals(22, result.decimalResult)
        assertEquals(8, result.binaryResult.length)
        // 22 in 8-bit is 00010110
        assertEquals("00010110", result.binaryResult)
        assertTrue(result.verification.last().contains("Все сходится ✔"))
    }

    @Test
    fun testTwoNegatives() {
        val result = useCase.execute(-15, -45)
        assertEquals(-60, result.decimalResult)
        assertEquals(8, result.binaryResult.length)
        // -60 in 8-bit is 11000100 (256 - 60 = 196)
        assertEquals("11000100", result.binaryResult)
        assertTrue(result.verification.last().contains("Все сходится ✔"))
    }

    @Test
    fun testBoundary8Bit() {
        val result = useCase.execute(127, -128)
        assertEquals(-1, result.decimalResult)
        assertEquals(16, result.binaryResult.length)
        // 128 requires 9 bits min, so 16-bit grid is chosen
        assertEquals("1111111111111111", result.binaryResult)
        assertTrue(result.verification.last().contains("Все сходится ✔"))
    }

    @Test
    fun testLarge32BitOperation_NoNumberFormatException() {
        // Previously crashed with NumberFormatException on digit.toInt(2)
        val result = useCase.execute(-40000, 10000)
        assertEquals(-30000, result.decimalResult)
        assertEquals(32, result.binaryResult.length)
        assertTrue(result.binaryResult.startsWith("1"))
        assertTrue(result.verification.last().contains("Все сходится ✔"))
    }

    @Test
    fun testZeroOperands() {
        val result = useCase.execute(0, 0)
        assertEquals(0, result.decimalResult)
        assertEquals("00", result.binaryResult)
        assertTrue(result.verification.last().contains("Все сходится ✔"))
    }
}
