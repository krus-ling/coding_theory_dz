package com.example.test1internalrepresentation.feature.channel_coding.domain

import com.example.test1internalrepresentation.feature.channel_coding.data.ChannelCodingVariantsRepository

/**
 * Реализация циклического кода в соответствии с разделом 3.2 и заданием 4.3 методички (стр. 18-24).
 * Включает деление многочленов по модулю 2, систематическое кодирование и обнаружение/исправление
 * ошибок по алгоритму циклического сдвига Меггита.
 */
class CyclicCodeUseCase(
    private val repository: ChannelCodingVariantsRepository = ChannelCodingVariantsRepository()
) {

    /**
     * Выполняет деление многочленов по модулю 2: A(x) / B(x).
     * Возвращает пару (частное Q, остаток R) и текстовый пошаговый протокол деления.
     */
    fun divideModulo2(
        dividend: List<Int>,
        divisor: List<Int>
    ): Triple<List<Int>, List<Int>, String> {
        val trace = StringBuilder()
        val cur = dividend.toMutableList()
        val n = cur.size
        val m = divisor.size
        val quotient = MutableList(n - m + 1) { 0 }

        trace.appendLine("Деление полинома A(x) = ${dividend.joinToString("")}₂ на K(x) = ${divisor.joinToString("")}₂:")

        for (i in 0..(n - m)) {
            if (cur[i] == 1) {
                quotient[i] = 1
                trace.appendLine("Шаг $i: Снос на позиции $i, сложение по модулю 2 с делителем:")
                trace.appendLine("  " + cur.joinToString(""))
                trace.appendLine("  " + " ".repeat(i) + divisor.joinToString(""))
                for (j in divisor.indices) {
                    cur[i + j] = cur[i + j] xor divisor[j]
                }
                trace.appendLine("= " + cur.joinToString(""))
            } else {
                quotient[i] = 0
            }
        }

        // Остаток R(x) — последние m-1 бит
        val remainder = cur.takeLast(m - 1)
        trace.appendLine("Итоговый остаток R(x) = ${remainder.joinToString("")}₂")

        return Triple(quotient, remainder, trace.toString())
    }

    /**
     * Выполняет систематическое кодирование и проверку циклического кода
     * по варианту из Таблицы 2.3 методички.
     */
    fun execute(
        variantNumber: Int,
        customInfoBits: List<Int>? = null,
        customReceivedWord: List<Int>? = null
    ): CyclicCodeAnalysisResult {
        val variant = repository.cyclicVariants.find { it.number == variantNumber }
            ?: repository.cyclicVariants.first()

        val kPoly = variant.generatorPoly
        val r = kPoly.size - 1 // степень образующего многочлена
        val infoBits = customInfoBits ?: variant.infoBits
        val receivedWord = customReceivedWord ?: variant.receivedCombination

        // 1. Систематическое кодирование: F(x) * x^r / K(x)
        val shiftedInfo = infoBits + List(r) { 0 }
        val (_, remainder, divisionTrace) = divideModulo2(shiftedInfo, kPoly)
        val encodedCodeword = infoBits + remainder

        // 2. Декодирование и проверка принятого слова: R_rec(x) / K(x)
        val (_, syndrome, verifyTrace) = divideModulo2(receivedWord, kPoly)
        val hasError = syndrome.any { it != 0 }

        // 3. Исправление ошибки по алгоритму Меггита (циклические сдвиги)
        var errorPos: Int? = null
        var corrected: List<Int>? = null

        if (!hasError) {
            corrected = receivedWord
        } else {
            // Анализ синдрома циклическим сдвигом (алгоритм Меггита)
            val wordLen = receivedWord.size
            var shiftedWord = receivedWord.toMutableList()

            for (shift in 0 until wordLen) {
                val (_, s, _) = divideModulo2(shiftedWord, kPoly)
                val weight = s.count { it == 1 }

                // Если вес синдрома W <= 1, ошибка находится в последнем разряде сдвинутого слова
                if (weight <= 1) {
                    val actualPos = (wordLen - 1 - shift + wordLen) % wordLen
                    errorPos = actualPos + 1 // 1-based индекс

                    val fixed = receivedWord.toMutableList()
                    fixed[actualPos] = fixed[actualPos] xor 1
                    // Проверяем, исчезла ли ошибка
                    val (_, checkSyn, _) = divideModulo2(fixed, kPoly)
                    if (checkSyn.all { it == 0 }) {
                        corrected = fixed
                        break
                    }
                }

                // Циклический сдвиг влево на 1 бит: c_0 c_1 ... c_{n-1} -> c_1 ... c_{n-1} c_0
                val first = shiftedWord.removeAt(0)
                shiftedWord.add(first)
            }

            // Если циклический сдвиг Меггита не сошелся (двойная/тройная ошибка),
            // перебираем однократную ошибку для гарантии локализации
            if (errorPos == null) {
                for (pos in 0 until wordLen) {
                    val testWord = receivedWord.toMutableList()
                    testWord[pos] = testWord[pos] xor 1
                    val (_, testSyn, _) = divideModulo2(testWord, kPoly)
                    if (testSyn.all { it == 0 }) {
                        errorPos = pos + 1
                        corrected = testWord
                        break
                    }
                }
            }
        }

        val fullTrace = divisionTrace + "\n--- Проверка принятого слова ---\n" + verifyTrace

        return CyclicCodeAnalysisResult(
            variantNumber = variantNumber,
            generatorPoly = kPoly,
            infoBits = infoBits,
            remainderBits = remainder,
            encodedCodeword = encodedCodeword,
            receivedWord = receivedWord,
            syndromeBits = syndrome,
            hasError = hasError,
            divisionStepsText = fullTrace,
            errorPosition = errorPos,
            correctedWord = corrected
        )
    }
}
