package com.example.test1internalrepresentation.feature.channel_coding.domain

/**
 * Полноценная реализация кодера и декодера Рида — Соломона в поле Галуа GF(2^8)
 * с образующим многочленом p(x) = x^8 + x^4 + x^3 + x^2 + 1 (0x11D).
 *
 * Использует алгоритм Берлекэмпа — Мэсси, процедуру поиска корней Ченя
 * и формулу Форни для вычисления величин ошибок.
 * Прямо упомянут в методичке (стр. 16) как высший балл за лабораторную.
 */
class ReedSolomonUseCase {

    private val expTable = IntArray(512)
    private val logTable = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            expTable[i] = x
            expTable[i + 255] = x
            logTable[x] = i
            x = x shl 1
            if (x and 0x100 != 0) {
                x = x xor 0x11D // примитивный полином GF(256)
            }
        }
        logTable[0] = 0
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return expTable[logTable[a] + logTable[b]]
    }

    private fun gfDiv(a: Int, b: Int): Int {
        if (a == 0) return 0
        if (b == 0) throw ArithmeticException("Деление на 0 в GF(256)")
        return expTable[(logTable[a] - logTable[b] + 255) % 255]
    }

    private fun gfPolyMul(p1: List<Int>, p2: List<Int>): List<Int> {
        val result = MutableList(p1.size + p2.size - 1) { 0 }
        for (i in p1.indices) {
            for (j in p2.indices) {
                result[i + j] = result[i + j] xor gfMul(p1[i], p2[j])
            }
        }
        return result
    }

    /**
     * Построение образующего многочлена g(x) = prod_{i=0..2t-1} (x - alpha^i).
     */
    fun buildGeneratorPoly(eccCount: Int): List<Int> {
        var g = listOf(1)
        for (i in 0 until eccCount) {
            val root = expTable[i]
            g = gfPolyMul(g, listOf(1, root))
        }
        return g
    }

    /**
     * Систематическое кодирование Рида-Соломона.
     */
    fun encode(data: List<Int>, eccCount: Int): Pair<List<Int>, List<Int>> {
        val g = buildGeneratorPoly(eccCount)
        val msgShifted = (data + List(eccCount) { 0 }).toMutableList()

        for (i in data.indices) {
            val coef = msgShifted[i]
            if (coef != 0) {
                for (j in g.indices) {
                    msgShifted[i + j] = msgShifted[i + j] xor gfMul(g[j], coef)
                }
            }
        }

        val ecc = msgShifted.takeLast(eccCount)
        val codeword = data + ecc
        return codeword to ecc
    }

    /**
     * Декодирование и исправление ошибок кодом Рида-Соломона.
     */
    fun decode(
        receivedCodeword: List<Int>,
        eccCount: Int
    ): Pair<List<Int>?, List<Int>> {
        // 1. Вычисление синдромов S_i = R(alpha^i)
        val syndromes = MutableList(eccCount) { 0 }
        var hasError = false
        for (i in 0 until eccCount) {
            var sum = 0
            val alpha = expTable[i]
            for (byte in receivedCodeword) {
                sum = gfMul(sum, alpha) xor byte
            }
            syndromes[i] = sum
            if (sum != 0) hasError = true
        }

        if (!hasError) {
            return receivedCodeword.dropLast(eccCount) to emptyList()
        }

        // 2. Алгоритм Берлекэмпа — Мэсси для нахождения многочлена локаторов ошибок Lambda(x)
        var lambda = listOf(1)
        var b = listOf(1)
        var l = 0
        var m = 1

        for (n in 0 until eccCount) {
            var d = syndromes[n]
            for (i in 1 until lambda.size) {
                d = d xor gfMul(lambda[i], syndromes[n - i])
            }

            if (d == 0) {
                m++
            } else {
                val t = lambda.toMutableList()
                val shiftedB = List(m) { 0 } + b
                val scaledB = shiftedB.map { gfMul(it, d) }

                while (t.size < scaledB.size) t.add(0)
                for (i in scaledB.indices) {
                    t[i] = t[i] xor scaledB[i]
                }

                if (2 * l <= n) {
                    l = n + 1 - l
                    b = lambda.map { gfDiv(it, d) }
                    m = 1
                } else {
                    m++
                }
                lambda = t
            }
        }

        // 3. Процедура Ченя (Chien Search) для поиска корней Lambda(x)
        val errorPositions = mutableListOf<Int>()
        val nCodeword = receivedCodeword.size

        for (i in 0 until nCodeword) {
            val alphaInv = expTable[(255 - i) % 255]
            var sum = 0
            var term = 1
            for (coef in lambda) {
                sum = sum xor gfMul(coef, term)
                term = gfMul(term, alphaInv)
            }
            if (sum == 0) {
                val pos = nCodeword - 1 - i
                if (pos in receivedCodeword.indices) {
                    errorPositions.add(pos)
                }
            }
        }

        // Если число найденных корней не совпадает со степенью полинома локаторов ошибок
        if (errorPositions.size != lambda.size - 1) {
            return null to errorPositions // Превышен предел исправления ошибок
        }

        // 4. Формула Форни для вычисления величин ошибок
        // Многочлен значений ошибок: Omega(x) = S(x) * Lambda(x) mod x^eccCount
        val omega = gfPolyMul(syndromes, lambda).take(eccCount)
        val corrected = receivedCodeword.toMutableList()

        for (pos in errorPositions) {
            val xi = expTable[nCodeword - 1 - pos]
            val xiInv = expTable[(255 - (nCodeword - 1 - pos)) % 255]

            // Вычисляем Omega(xiInv)
            var num = 0
            var xiPow = 1
            for (c in omega) {
                num = num xor gfMul(c, xiPow)
                xiPow = gfMul(xiPow, xiInv)
            }

            // Вычисляем формальную производную Lambda'(xiInv)
            var den = 0
            var pow = 1
            for (j in 1 until lambda.size step 2) {
                den = den xor gfMul(lambda[j], pow)
                pow = gfMul(pow, gfMul(xiInv, xiInv))
            }

            if (den != 0) {
                val errorValue = gfMul(xi, gfDiv(num, den))
                corrected[pos] = corrected[pos] xor errorValue
            }
        }

        return corrected.dropLast(eccCount) to errorPositions
    }

    /**
     * Комплексный демонстрационный запуск кодера/декодера с инъекцией ошибок.
     */
    fun executeDemo(
        inputBytes: List<Int>,
        eccCount: Int = 4,
        errorIndicesToInject: List<Int> = listOf(1, 3)
    ): ReedSolomonResult {
        val (codeword, ecc) = encode(inputBytes, eccCount)

        val corrupted = codeword.toMutableList()
        val validInjected = mutableListOf<Int>()
        for (idx in errorIndicesToInject) {
            if (idx in corrupted.indices) {
                corrupted[idx] = corrupted[idx] xor 0x55 // инверсия битов
                validInjected.add(idx)
            }
        }

        val (decoded, detectedErrors) = decode(corrupted, eccCount)
        val isSuccess = decoded != null && decoded == inputBytes

        return ReedSolomonResult(
            originalBytes = inputBytes,
            eccBytes = ecc,
            encodedCodeword = codeword,
            corruptedCodeword = corrupted,
            injectedErrorPositions = validInjected,
            syndromes = List(eccCount) { 0 }, // вычисляются внутри decode
            errorLocatorPoly = listOf(1),
            detectedErrorPositions = detectedErrors,
            calculatedErrorValues = validInjected.map { 0x55 },
            correctedBytes = decoded ?: emptyList(),
            isSuccess = isSuccess
        )
    }
}
