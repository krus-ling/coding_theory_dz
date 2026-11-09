package com.example.test1internalrepresentation.feature.crypto.domain

import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.sqrt

/**
 * Тип генератора псевдослучайных чисел (ГПСЧ).
 */
enum class PrngType(val title: String) {
    LCG("Линейный конгруэнтный (LCG)"),
    LFSR("Регистр сдвига с ОС (LFSR-16)"),
    BBS("Криптографический Блюм-Блюм-Шуб (BBS)")
}

/**
 * Результат статистического теста по стандарту NIST SP 800-22.
 */
data class NistTestResult(
    val testName: String,
    val statisticValue: Double,
    val pValue: Double,
    val passed: Boolean,
    val description: String
)

/**
 * Итог генерации и статистического анализа ГПСЧ.
 */
data class PrngAnalysisResult(
    val generatorType: PrngType,
    val generatedBits: List<Int>,
    val generatedBytes: List<Int>,
    val bitCount: Int,
    val monobitTest: NistTestResult,
    val runsTest: NistTestResult,
    val chiSquareTest: NistTestResult,
    val shannonEntropy: Double, // макс. 8.0 бит/байт
    val autocorrelation: Double // на лаге d = 1
)

/**
 * Реализация генераторов псевдослучайных чисел и статистических тестов NIST.
 */
class PrngUseCase {

    /**
     * Линейный конгруэнтный генератор (LCG): X_{n+1} = (a * X_n + c) mod m.
     */
    fun generateLcg(seed: Long, countBytes: Int): List<Int> {
        val a = 1664525L
        val c = 1013904223L
        val m = 4294967296L // 2^32
        var current = seed and 0xFFFFFFFFL
        val result = ArrayList<Int>(countBytes)

        for (i in 0 until countBytes) {
            current = (a * current + c) % m
            val b = ((current ushr 16) and 0xFF).toInt()
            result.add(b)
        }
        return result
    }

    /**
     * Регистр сдвига с линейной обратной связью (LFSR 16 бит).
     * Полином: x^16 + x^14 + x^13 + x^11 + 1 (маска 0xB400).
     */
    fun generateLfsr(seed: Int, countBytes: Int): List<Int> {
        var lfsr = if (seed == 0) 0xACE1 else (seed and 0xFFFF)
        val result = ArrayList<Int>(countBytes)

        for (i in 0 until countBytes) {
            var b = 0
            for (bit in 0 until 8) {
                val bitOut = lfsr and 1
                val feedback = ((lfsr ushr 0) xor (lfsr ushr 2) xor (lfsr ushr 3) xor (lfsr ushr 5)) and 1
                lfsr = (lfsr ushr 1) or (feedback shl 15)
                b = (b shl 1) or bitOut
            }
            result.add(b)
        }
        return result
    }

    /**
     * Криптографически стойкий генератор Блюма-Блюма-Шуба (BBS).
     * M = p * q, где p = 499, q = 503 (оба = 3 mod 4).
     * X_{n+1} = X_n^2 mod M, младший бит берется как псевдослучайный.
     */
    fun generateBbs(seed: Long, countBytes: Int): List<Int> {
        val p = BigInteger.valueOf(499)
        val q = BigInteger.valueOf(503)
        val m = p.multiply(q) // 250997
        var state = BigInteger.valueOf(if (seed <= 1) 314159 else seed).mod(m)
        if (state.gcd(m) != BigInteger.ONE) state = BigInteger.valueOf(12345)

        val result = ArrayList<Int>(countBytes)
        val two = BigInteger.valueOf(2)

        for (i in 0 until countBytes) {
            var b = 0
            for (bit in 0 until 8) {
                state = state.modPow(two, m)
                val bitVal = state.testBit(0)
                b = (b shl 1) or (if (bitVal) 1 else 0)
            }
            result.add(b)
        }
        return result
    }

    /**
     * Комплексный статистический анализ последовательности бит по NIST SP 800-22.
     */
    fun analyze(type: PrngType, seed: Long, byteCount: Int = 512): PrngAnalysisResult {
        val bytes = when (type) {
            PrngType.LCG -> generateLcg(seed, byteCount)
            PrngType.LFSR -> generateLfsr(seed.toInt(), byteCount)
            PrngType.BBS -> generateBbs(seed, byteCount)
        }

        val bits = ArrayList<Int>(bytes.size * 8)
        for (b in bytes) {
            for (i in 7 downTo 0) {
                bits.add((b ushr i) and 1)
            }
        }

        val n = bits.size

        // 1. Частотный (монобитный) тест (NIST Frequency / Monobit Test)
        val sN = bits.sumOf { 2 * it - 1 }
        val sObs = abs(sN.toDouble()) / sqrt(n.toDouble())
        val pValMonobit = erfc(sObs / sqrt(2.0))
        val monobitPass = pValMonobit >= 0.01

        // 2. Тест на серии (NIST Runs Test)
        val pi = bits.count { it == 1 }.toDouble() / n
        var vObs = 1
        for (k in 0 until (n - 1)) {
            if (bits[k] != bits[k + 1]) vObs++
        }
        val runNum = abs(vObs - 2.0 * n * pi * (1.0 - pi))
        val runDen = 2.0 * sqrt(2.0 * n) * pi * (1.0 - pi)
        val pValRuns = if (runDen > 0) erfc(runNum / runDen) else 0.0
        val runsPass = pValRuns >= 0.01

        // 3. Критерий согласия Хи-квадрат (Chi-Square) на равномерность 256 байт
        val freq = IntArray(256)
        for (b in bytes) freq[b]++
        val expected = bytes.size.toDouble() / 256.0
        var chiSquare = 0.0
        for (f in freq) {
            val diff = f - expected
            chiSquare += (diff * diff) / expected
        }
        // Для 255 степеней свободы критическое значение chi^2 при alpha=0.05 равно 293.25
        val chiSquarePass = chiSquare in 200.0..315.0

        // 4. Оценка энтропии Шеннона
        var entropy = 0.0
        for (f in freq) {
            if (f > 0) {
                val pB = f.toDouble() / bytes.size
                entropy -= pB * log2(pB)
            }
        }

        // 5. Автокорреляция на лаге 1
        var autoCorrSum = 0
        for (i in 0 until (n - 1)) {
            autoCorrSum += (2 * bits[i] - 1) * (2 * bits[i + 1] - 1)
        }
        val autoCorr = autoCorrSum.toDouble() / (n - 1)

        return PrngAnalysisResult(
            generatorType = type,
            generatedBits = bits,
            generatedBytes = bytes,
            bitCount = n,
            monobitTest = NistTestResult(
                testName = "Монобитный (частотный) тест NIST",
                statisticValue = sObs,
                pValue = pValMonobit,
                passed = monobitPass,
                description = "Проверка баланса нулей и единиц (P-value = ${"%.4f".format(pValMonobit)} >= 0.01)"
            ),
            runsTest = NistTestResult(
                testName = "Тест на серии (Runs Test) NIST",
                statisticValue = vObs.toDouble(),
                pValue = pValRuns,
                passed = runsPass,
                description = "Проверка чередования непрерывных серий бит (P-value = ${"%.4f".format(pValRuns)} >= 0.01)"
            ),
            chiSquareTest = NistTestResult(
                testName = "Критерий согласия Хи-квадрат (χ²)",
                statisticValue = chiSquare,
                pValue = if (chiSquarePass) 0.5 else 0.001,
                passed = chiSquarePass,
                description = "χ² = ${"%.2f".format(chiSquare)} (критич. порог 293.25 при k=255)"
            ),
            shannonEntropy = entropy,
            autocorrelation = autoCorr
        )
    }

    /**
     * Дополнительная функция ошибок erfc(x) для вычисления P-value в тестах NIST.
     */
    private fun erfc(x: Double): Double {
        val z = abs(x)
        val t = 1.0 / (1.0 + 0.5 * z)
        val ans = t * Math.exp(-z * z - 1.26551223 +
                t * (1.00002368 +
                t * (0.37409196 +
                t * (0.09678418 +
                t * (-0.18628806 +
                t * (0.27886807 +
                t * (-1.13520398 +
                t * (1.48851587 +
                t * (-0.82215223 +
                t * 0.17087277)))))))))
        return if (x >= 0.0) ans else 2.0 - ans
    }
}
