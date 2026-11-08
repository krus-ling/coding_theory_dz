package com.example.test1internalrepresentation.feature.coding.domain

import com.example.test1internalrepresentation.core.domain.model.SymbolProbability
import com.example.test1internalrepresentation.feature.coding.data.VariantsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CodingUseCasesTest {

    private val repository = VariantsRepository()
    private val shannonFanoUseCase = BuildShannonFanoUseCase()
    private val huffmanUseCase = BuildHuffmanUseCase()
    private val metricsUseCase = CalculateMetricsUseCase()
    private val textAnalysisUseCase = AnalyzeTextFrequencyUseCase()

    @Test
    fun testVariant7_ShannonFanoAndHuffman() {
        val symbols = repository.getVariantSymbols(7, isUpper = true)
        assertEquals(8, symbols.size)

        val sfCodes = shannonFanoUseCase.execute(symbols)
        assertEquals(8, sfCodes.size)
        // All codes must be non-empty binary strings
        assertTrue(sfCodes.all { it.code.isNotEmpty() && it.code.all { ch -> ch == '0' || ch == '1' } })

        val hufCodes = huffmanUseCase.execute(symbols)
        assertEquals(8, hufCodes.size)
        assertTrue(hufCodes.all { it.code.isNotEmpty() && it.code.all { ch -> ch == '0' || ch == '1' } })

        // Check prefix-free condition for Huffman
        for (i in hufCodes.indices) {
            for (j in hufCodes.indices) {
                if (i != j) {
                    val codeI = hufCodes[i].code
                    val codeJ = hufCodes[j].code
                    assertTrue(!codeI.startsWith(codeJ))
                }
            }
        }

        val h = metricsUseCase.calculateEntropy(symbols.map { it.probability })
        val hMax = metricsUseCase.calculateMaxEntropy(symbols.size)
        val hufAvgLen = metricsUseCase.calculateAverageLength(hufCodes)
        val sfAvgLen = metricsUseCase.calculateAverageLength(sfCodes)

        assertTrue(h > 0)
        assertTrue(hMax >= h)
        // Huffman is optimal: hufAvgLen <= sfAvgLen + epsilon
        assertTrue(hufAvgLen <= sfAvgLen + 1e-6)
        // Theoretical Shannon bound: H <= L_avg < H + 1
        assertTrue(hufAvgLen >= h - 1e-6)
        assertTrue(hufAvgLen < h + 1.0)
    }

    @Test
    fun testShannonFano_NoInfiniteRecursionOnIdenticalOrEdgeProbabilities() {
        // List with duplicate probabilities
        val symbols = listOf(
            SymbolProbability("a", 0.5),
            SymbolProbability("b", 0.25),
            SymbolProbability("c", 0.25)
        )
        val codes = shannonFanoUseCase.execute(symbols)
        assertEquals(3, codes.size)
    }

    @Test
    fun testMetrics_ZeroEntropyHandling() {
        // Single symbol: probability = 1.0, entropy should be 0.0 (not -0.0)
        val entropy = metricsUseCase.calculateEntropy(listOf(1.0))
        assertEquals(0.0, entropy, 1e-9)
        assertEquals("0.0000", String.format(java.util.Locale.US, "%.4f", entropy))
    }

    @Test
    fun testTextAnalysis_FrequencyCalculation() {
        val text = "AABB"
        val symbols = textAnalysisUseCase.execute(text)
        assertEquals(2, symbols.size)
        assertEquals(0.5, symbols[0].probability, 1e-6)
        assertEquals(0.5, symbols[1].probability, 1e-6)
    }
}
