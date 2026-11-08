package com.example.test1internalrepresentation.feature.representation.domain

import kotlin.math.abs

/**
 * UseCase алгоритма перевода операндов в дополнительный код и их двоичного сложения
 * с автоматическим подбором разрядной сетки (2, 4, 8, 16, 32 бит).
 */
class CalculateNumberRepresentationUseCase {

    /**
     * Выполняет двоичное сложение двух целых десятичных чисел A и B.
     *
     * @param a Операнд A.
     * @param b Операнд B.
     * @return Объект [Task1Result] с двоичной суммой, пошаговым решением и проверкой.
     */
    fun execute(a: Int, b: Int): Task1Result {
        val aLong = a.toLong()
        val bLong = b.toLong()
        val sumLong = aLong + bLong
        val sum = sumLong.toInt()

        val maxValue = maxOf(abs(aLong), abs(bLong), abs(sumLong))
        val minBitsNeeded = maxValue.toString(2).length + 1

        val targetBits = when {
            minBitsNeeded <= 2 -> 2
            minBitsNeeded <= 4 -> 4
            minBitsNeeded <= 8 -> 8
            minBitsNeeded <= 16 -> 16
            else -> 32
        }

        val paddedA = padToBitsCount(toBinaryMagnitude(aLong), targetBits)
        val binA = if (a < 0) {
            val inverted = invertBits(paddedA)
            addOneInBinary(inverted, targetBits)
        } else {
            paddedA
        }

        val paddedB = padToBitsCount(toBinaryMagnitude(bLong), targetBits)
        val binB = if (b < 0) {
            val inverted = invertBits(paddedB)
            addOneInBinary(inverted, targetBits)
        } else {
            paddedB
        }

        val resultBin = sumInBinary(binA, binB, targetBits)

        val stepsList = buildList {
            add("Задание 1: $a + $b")
            add("В десятичной: $a₁₀ + $b₁₀ = $sum₁₀")
            add("Выбранная разрядная сетка: $targetBits бит\n")

            add("1. Переводим |$a| в двоичную систему: ${toBinaryMagnitude(aLong)}₂")
            add("2. Представляем в $targetBits-битной сетке: $paddedA")
            if (a < 0) {
                val invertedA = invertBits(paddedA)
                add("3. Обратный ход и +1: $invertedA + 1 = $binA₂")
            }

            add("\n4. Переводим |$b| в двоичную систему: ${toBinaryMagnitude(bLong)}₂")
            add("5. Представляем в $targetBits-битной сетке: $paddedB")
            if (b < 0) {
                val invertedB = invertBits(paddedB)
                add("Обратный ход и +1: $invertedB + 1 = $binB₂")
            }

            add("\n6. Суммируем $a₁₀ и $b₁₀:")
            add("  $binA ($a)")
            add("+ $binB ($b)")
            add("  ${"-".repeat(targetBits)}")
            add("  $resultBin₂ ($sum)")
        }

        val verificationList = generateVerificationStep(resultBin, sumLong)

        return Task1Result(
            decimalResult = sum,
            binaryResult = resultBin,
            steps = stepsList,
            verification = verificationList
        )
    }

    private fun generateVerificationStep(resultBin: String, expectedDecimal: Long): List<String> = buildList {
        val isNegative = resultBin.startsWith("1")
        val targetBits = resultBin.length

        if (!isNegative) {
            val positiveVal = resultBin.toLong(2)
            add("1. Проверка: старший бит 0, число положительное.")
            add("Результат: ${positiveVal}₁₀")
            add(if (positiveVal == expectedDecimal) "Все сходится ✔" else "Ошибка в расчетах ❌")
            return@buildList
        }

        val inverted = invertBits(resultBin)
        val magnitudeBin = addOneInBinary(inverted, targetBits)

        add("1. Определение знака и нахождение модуля:")
        add("Старший бит равен 1 — результат отрицательный (в дополнительном коде).")
        add("• Инвертируем биты: $resultBin = $inverted₂")
        add("• Прибавляем 1: $inverted₂ + 1 = $magnitudeBin₂")

        val powersExpansion = magnitudeBin.mapIndexed { index, bit ->
            val power = targetBits - 1 - index
            val powerStr = formatSuperscript(power)
            "$bit⋅2$powerStr"
        }.joinToString(" + ")

        val nonZeroTerms = magnitudeBin.mapIndexedNotNull { index, bit ->
            if (bit == '1') {
                1L shl (targetBits - 1 - index)
            } else null
        }

        val calculatedMagnitude = magnitudeBin.toLong(2)

        add("\n2. Перевод модуля в десятичную систему:")
        add("$magnitudeBin₂ = $powersExpansion")
        add("= ${nonZeroTerms.joinToString(" + ")} = ${calculatedMagnitude}₁₀")

        add("\n3. Итог проверки:")
        add("С учетом знака результат равен -$calculatedMagnitude₁₀.")
        add("Ожидалось: $expectedDecimal₁₀, получено: -$calculatedMagnitude₁₀.")
        add(if (-calculatedMagnitude == expectedDecimal) "Все сходится ✔" else "Ошибка в расчетах ❌")
    }

    private fun formatSuperscript(power: Int): String {
        val superscriptDigits = mapOf(
            '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
            '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹"
        )
        return power.toString().map { superscriptDigits[it] ?: it.toString() }.joinToString("")
    }

    private fun toBinaryMagnitude(a: Long): String {
        return abs(a).toString(2)
    }

    private fun padToBitsCount(digit: String, targetBits: Int): String {
        return digit.takeLast(targetBits).padStart(targetBits, '0')
    }

    private fun invertBits(digit: String): String {
        return digit.map { char ->
            if (char == '1') '0' else '1'
        }.joinToString("")
    }

    private fun addOneInBinary(digit: String, targetBits: Int): String {
        val incremented = digit.toLong(2) + 1L
        return incremented
            .toString(2)
            .takeLast(targetBits)
            .padStart(targetBits, '0')
    }

    private fun sumInBinary(binA: String, binB: String, targetBits: Int): String {
        val sumLong = binA.toLong(2) + binB.toLong(2)
        return sumLong
            .toString(2)
            .takeLast(targetBits)
            .padStart(targetBits, '0')
    }
}
