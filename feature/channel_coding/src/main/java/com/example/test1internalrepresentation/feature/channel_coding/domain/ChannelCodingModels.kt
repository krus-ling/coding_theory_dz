package com.example.test1internalrepresentation.feature.channel_coding.domain

/**
 * Вариант проверочной подматрицы P (размера 5x4) из Таблицы 2.1 методички.
 */
data class ParitySubmatrixVariant(
    val number: Int,
    val matrixP: List<List<Int>> // 5 строк, 4 столбца
)

/**
 * Вариант входных кодовых комбинаций из Таблицы 2.2 методички.
 */
data class GroupCodeVariantData(
    val number: Int,
    val infoBits: List<Int>, // 5 бит
    val receivedCombination1: List<Int>, // 9 бит
    val receivedCombination2: List<Int> // 9 бит
)

/**
 * Результат анализа и исправления ошибок групповым кодом (9, 5).
 */
data class GroupCodeAnalysisResult(
    val variantNumber: Int,
    val matrixP: List<List<Int>>,
    val matrixH: List<List<Int>>, // 4 x 9
    val parityFormulas: List<String>, // контрольные соотношения c1..c4
    val infoBits: List<Int>,
    val correctCodeword: List<Int>, // 9 бит
    val receivedWord: List<Int>,
    val syndrome: List<Int>, // 4 бита
    val hasError: Boolean,
    val errorBitIndex: Int?, // 1..9 (1-based), null если нет однократной ошибки
    val correctedWord: List<Int>?,
    val doubleErrorExamples: List<Pair<List<Int>, String>> // 2 примера двухкратных ошибок с тем же синдромом
)

/**
 * Вариант циклического кода из Таблицы 2.3 методички.
 */
data class CyclicCodeVariantData(
    val number: Int,
    val generatorPoly: List<Int>, // K(x), например [1, 0, 0, 0, 1, 1]
    val infoBits: List<Int>,
    val receivedCombination: List<Int>
)

/**
 * Результат кодирования и декодирования циклического кода.
 */
data class CyclicCodeAnalysisResult(
    val variantNumber: Int,
    val generatorPoly: List<Int>,
    val infoBits: List<Int>,
    val remainderBits: List<Int>,
    val encodedCodeword: List<Int>,
    val receivedWord: List<Int>,
    val syndromeBits: List<Int>,
    val hasError: Boolean,
    val divisionStepsText: String,
    val errorPosition: Int?,
    val correctedWord: List<Int>?
)

/**
 * Результат кодирования и исправления ошибок кодом Рида — Соломона в GF(256).
 */
data class ReedSolomonResult(
    val originalBytes: List<Int>,
    val eccBytes: List<Int>,
    val encodedCodeword: List<Int>,
    val corruptedCodeword: List<Int>,
    val injectedErrorPositions: List<Int>,
    val syndromes: List<Int>,
    val errorLocatorPoly: List<Int>,
    val detectedErrorPositions: List<Int>,
    val calculatedErrorValues: List<Int>,
    val correctedBytes: List<Int>,
    val isSuccess: Boolean
)
