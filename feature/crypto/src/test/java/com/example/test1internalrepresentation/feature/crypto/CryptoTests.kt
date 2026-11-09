package com.example.test1internalrepresentation.feature.crypto

import com.example.test1internalrepresentation.feature.crypto.domain.CryptoUseCase
import com.example.test1internalrepresentation.feature.crypto.domain.PrngType
import com.example.test1internalrepresentation.feature.crypto.domain.PrngUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CryptoTests {

    private val prngUseCase = PrngUseCase()
    private val cryptoUseCase = CryptoUseCase()

    @Test
    fun testPrng_GenerationAndNist() {
        PrngType.entries.forEach { type ->
            val result = prngUseCase.analyze(
                type = type,
                seed = 123456789L,
                byteCount = 500
            )

            assertEquals(500, result.generatedBytes.size)
            assertTrue("Shannon entropy should be positive", result.shannonEntropy > 0.0)
            assertTrue("Monobit p-value should be non-negative", result.monobitTest.pValue >= 0.0)
            assertTrue("Runs p-value should be non-negative", result.runsTest.pValue >= 0.0)
            assertTrue("Chi-square should be non-negative", result.chiSquareTest.statisticValue >= 0.0)
        }
    }

    @Test
    fun testAes128_AnalysisAndAvalanche() {
        val key = "UrFUCodingKey26!"
        val plaintext = "Hello UrFU 2026!"
        val aesResult = cryptoUseCase.analyzeAes(plaintext, key)

        assertEquals(32, aesResult.ciphertextHex.length) // 16 bytes = 32 hex chars
        assertEquals(11, aesResult.roundStates.size) // Round 0 + Rounds 1..10
        assertEquals(11, aesResult.avalancheBitFlipsPerRound.size)

        // Лавинный эффект: к 10-му раунду около половины из 128 бит меняются (лавина > 30 бит)
        val finalAvalancheDiff = aesResult.avalancheBitFlipsPerRound.last()
        assertTrue("Avalanche effect should flip > 30 bits in final rounds, got $finalAvalancheDiff", finalAvalancheDiff > 30)
    }

    @Test
    fun testRsa_KeygenAndRoundTrip() {
        val message = "UrFU"
        val rsaResult = cryptoUseCase.executeRsa(message)

        assertNotEquals(rsaResult.e, rsaResult.d)
        assertEquals(message, rsaResult.decryptedText)
        assertEquals(message.length, rsaResult.encryptedNumbers.size)
    }
}
