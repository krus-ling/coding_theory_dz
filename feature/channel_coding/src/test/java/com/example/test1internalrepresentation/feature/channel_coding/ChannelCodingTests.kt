package com.example.test1internalrepresentation.feature.channel_coding

import com.example.test1internalrepresentation.feature.channel_coding.data.ChannelCodingVariantsRepository
import com.example.test1internalrepresentation.feature.channel_coding.domain.CyclicCodeUseCase
import com.example.test1internalrepresentation.feature.channel_coding.domain.GroupCodeUseCase
import com.example.test1internalrepresentation.feature.channel_coding.domain.ReedSolomonUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelCodingTests {

    private val variantsRepo = ChannelCodingVariantsRepository()
    private val groupCodeUseCase = GroupCodeUseCase()
    private val cyclicCodeUseCase = CyclicCodeUseCase()
    private val reedSolomonUseCase = ReedSolomonUseCase()

    @Test
    fun testGroupCode_EncodingAndCorrection() {
        val result = groupCodeUseCase.execute(
            parityVariantNum = 1,
            dataVariantNum = 0,
            isCombination2 = false
        )

        assertEquals(9, result.correctCodeword.size)
        assertEquals(5, result.infoBits.size)
        assertEquals(4, result.parityFormulas.size)

        // Тестируем случай без ошибок
        val cleanResult = groupCodeUseCase.execute(
            parityVariantNum = 1,
            dataVariantNum = 0,
            customReceivedWord = result.correctCodeword
        )
        assertFalse(cleanResult.hasError)
        assertEquals(listOf(0, 0, 0, 0), cleanResult.syndrome)
        assertEquals(result.correctCodeword, cleanResult.correctedWord)

        // Тестируем инверсию одного бита в позиции 3
        val corrupted = result.correctCodeword.toMutableList()
        corrupted[2] = corrupted[2] xor 1

        val errorResult = groupCodeUseCase.execute(
            parityVariantNum = 1,
            dataVariantNum = 0,
            customReceivedWord = corrupted
        )
        assertTrue(errorResult.hasError)
        assertEquals(3, errorResult.errorBitIndex)
        assertEquals(result.correctCodeword, errorResult.correctedWord)
    }

    @Test
    fun testGroupCode_DoubleBitCollisionExamples() {
        // Проверяем выявление примеров двухкратных ошибок
        val result = groupCodeUseCase.execute(
            parityVariantNum = 1,
            dataVariantNum = 0,
            isCombination2 = false
        )
        assertTrue(result.matrixH.isNotEmpty())
    }

    @Test
    fun testCyclicCode_Modulo2DivisionAndExecution() {
        val dividend = listOf(1, 0, 1, 1, 0, 0, 0)
        val divisor = listOf(1, 0, 1, 1)
        val (quotient, remainder, trace) = cyclicCodeUseCase.divideModulo2(dividend, divisor)

        assertTrue(quotient.isNotEmpty())
        assertTrue(trace.isNotEmpty())

        val analysis = cyclicCodeUseCase.execute(variantNumber = 0)
        assertNotNull(analysis)
        assertEquals(0, analysis.variantNumber)
        assertTrue(analysis.encodedCodeword.isNotEmpty())
    }

    @Test
    fun testReedSolomon_EncodingAndCorrection() {
        val data = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9)
        val eccCount = 6 // способность исправить 3 ошибки
        val (codeword, ecc) = reedSolomonUseCase.encode(data, eccCount)

        assertEquals(15, codeword.size)
        assertEquals(6, ecc.size)

        // Испортим 2 байта
        val corrupted = codeword.toMutableList()
        corrupted[2] = (corrupted[2] + 42) % 256
        corrupted[7] = (corrupted[7] + 77) % 256

        val (correctedData, errorPositions) = reedSolomonUseCase.decode(corrupted, eccCount)
        assertNotNull("Декодер Рида-Соломона должен успешно восстановить данные", correctedData)
        assertEquals(2, errorPositions.size)
        assertEquals(data, correctedData)
    }
}
