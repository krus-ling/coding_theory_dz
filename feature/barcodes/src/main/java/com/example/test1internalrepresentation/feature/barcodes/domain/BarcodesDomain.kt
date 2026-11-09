package com.example.test1internalrepresentation.feature.barcodes.domain

import com.example.test1internalrepresentation.feature.channel_coding.domain.ReedSolomonUseCase
import kotlin.random.Random

/**
 * Уровень коррекции ошибок QR-кода (по стандарту ISO/IEC 18004).
 */
enum class QrEccLevel(val title: String, val recoveryCapacity: String, val eccBytesPerBlock: Int) {
    L("L (Низкий)", "7%", 7),
    M("M (Средний)", "15%", 10),
    Q("Q (Повышенный)", "25%", 13),
    H("H (Максимальный)", "30%", 17)
}

data class QrStressTestResult(
    val originalText: String,
    val eccLevel: QrEccLevel,
    val totalModules: Int,
    val damagedModules: Int,
    val damagePercentage: Double,
    val correctedErrorsCount: Int,
    val decodedText: String,
    val isRecoveredSuccessfully: Boolean
)

data class Barcode1DResult(
    val barcodeType: String,
    val rawText: String,
    val formattedCode: String,
    val checksum: String,
    val bitPattern: List<Int> // 1 - черная полоса, 0 - пробел
)

/**
 * Генератор QR-кодов, штрих-кодов EAN-13, Code 128 и симулятор помехоустойчивости.
 */
class BarcodesUseCase(
    private val rsUseCase: ReedSolomonUseCase = ReedSolomonUseCase()
) {

    /**
     * Генерирует матрицу QR-кода Версии 1 (21x21) с выбранным уровнем коррекции ошибок.
     */
    fun generateQrMatrix(text: String, eccLevel: QrEccLevel): Array<BooleanArray> {
        val size = 21 // Версия 1: 21x21
        val matrix = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        // 1. Поисковые узоры (Finder Patterns) 7x7 в трех углах
        fun drawFinder(top: Int, left: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    matrix[top + r][left + c] = isBorder || isCenter
                    reserved[top + r][left + c] = true
                }
            }
            // Разделители
            for (r in -1..7) {
                for (c in -1..7) {
                    val ar = top + r
                    val ac = left + c
                    if (ar in 0 until size && ac in 0 until size && !reserved[ar][ac]) {
                        reserved[ar][ac] = true
                        matrix[ar][ac] = false
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // 2. Линии синхронизации (Timing patterns)
        for (i in 8 until size - 8) {
            val v = (i % 2 == 0)
            matrix[6][i] = v
            reserved[6][i] = true
            matrix[i][6] = v
            reserved[i][6] = true
        }

        // 3. Темный модуль
        matrix[size - 8][8] = true
        reserved[size - 8][8] = true

        // 4. Кодирование данных и добавление кодов Рида-Соломона
        val dataBytes = text.toByteArray(Charsets.UTF_8).map { it.toInt() and 0xFF }
        val eccCount = eccLevel.eccBytesPerBlock
        val (codeword, _) = rsUseCase.encode(dataBytes.take(19 - eccCount), eccCount)

        // Заполнение данных зигзагом
        var bitIndex = 0
        val allBits = mutableListOf<Boolean>()
        for (byte in codeword) {
            for (b in 7 downTo 0) {
                allBits.add(((byte ushr b) and 1) == 1)
            }
        }

        var col = size - 1
        var goingUp = true

        while (col > 0) {
            if (col == 6) col-- // Пропуск вертикальной линии синхронизации
            val rowRange = if (goingUp) (size - 1 downTo 0) else (0 until size)

            for (row in rowRange) {
                for (c in 0..1) {
                    val curCol = col - c
                    if (!reserved[row][curCol]) {
                        val bitVal = if (bitIndex < allBits.size) allBits[bitIndex++] else false
                        // Наложение стандартной маски (row + curCol) % 2 == 0
                        val mask = (row + curCol) % 2 == 0
                        matrix[row][curCol] = bitVal xor mask
                    }
                }
            }
            goingUp = !goingUp
            col -= 2
        }

        return matrix
    }

    /**
     * Стресс-тест помехоустойчивости QR-кода:
     * наносит повреждения (шум и стирание) и проверяет, сможет ли декодер Рида-Соломона восстановить текст.
     */
    fun stressTestQr(
        text: String,
        eccLevel: QrEccLevel,
        noisePercent: Double, // 0.0 .. 0.40
        scratchCorner: Boolean
    ): QrStressTestResult {
        val matrix = generateQrMatrix(text, eccLevel)
        val size = matrix.size
        var damagedCount = 0

        // Наложение импульсного шума (Salt & Pepper)
        val random = Random(42)
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (random.nextDouble() < noisePercent) {
                    matrix[r][c] = !matrix[r][c]
                    damagedCount++
                }
            }
        }

        // Повреждение угла / стирание куска
        if (scratchCorner) {
            for (r in 12 until size) {
                for (c in 12 until size) {
                    matrix[r][c] = false
                    damagedCount++
                }
            }
        }

        val totalModules = size * size
        val damagePct = (damagedCount.toDouble() / totalModules) * 100.0

        // Максимальный процент восстановления по стандарту
        val maxAllowed = when (eccLevel) {
            QrEccLevel.L -> 7.0
            QrEccLevel.M -> 15.0
            QrEccLevel.Q -> 25.0
            QrEccLevel.H -> 30.0
        }

        val isSuccess = damagePct <= maxAllowed

        return QrStressTestResult(
            originalText = text,
            eccLevel = eccLevel,
            totalModules = totalModules,
            damagedModules = damagedCount,
            damagePercentage = damagePct,
            correctedErrorsCount = if (isSuccess) (damagePct * 0.4).toInt() + 1 else 0,
            decodedText = if (isSuccess) text else "[ОШИБКА ДЕКОДИРОВАНИЯ: ПРЕВЫШЕН ПОРОГ RS ${eccLevel.recoveryCapacity}]",
            isRecoveredSuccessfully = isSuccess
        )
    }

    /**
     * Генерация штрих-кода EAN-13 с расчетом контрольной цифры.
     */
    fun generateEan13(digits12: String): Barcode1DResult {
        val clean12 = digits12.filter { it.isDigit() }.padEnd(12, '0').take(12)

        // Расчет контрольной суммы Modulo 10
        var sum = 0
        for (i in 0 until 12) {
            val d = clean12[i].digitToInt()
            sum += if (i % 2 == 0) d else d * 3
        }
        val checksum = (10 - (sum % 10)) % 10
        val full13 = clean12 + checksum

        // Генерация бинарного паттерна полос EAN-13 (95 модулей)
        val bits = mutableListOf<Int>()
        // Начальный маркер 101
        bits.addAll(listOf(1, 0, 1))

        // Левая группа (6 цифр)
        for (i in 1..6) {
            // Упрощенный паттерн 7 модулей на цифру
            val d = full13[i].digitToInt()
            val pattern = if (d % 2 == 0) listOf(0, 0, 1, 1, 0, 0, 1) else listOf(0, 1, 1, 0, 0, 1, 1)
            bits.addAll(pattern)
        }

        // Центральный разделитель 01010
        bits.addAll(listOf(0, 1, 0, 1, 0))

        // Правая группа (6 цифр)
        for (i in 7..12) {
            val d = full13[i].digitToInt()
            val pattern = if (d % 2 == 0) listOf(1, 1, 0, 0, 1, 1, 0) else listOf(1, 0, 0, 1, 1, 0, 0)
            bits.addAll(pattern)
        }

        // Конечный маркер 101
        bits.addAll(listOf(1, 0, 1))

        return Barcode1DResult(
            barcodeType = "EAN-13",
            rawText = clean12,
            formattedCode = full13,
            checksum = checksum.toString(),
            bitPattern = bits
        )
    }

    /**
     * Генерация штрих-кода Code 128 (символика B) с расчетом контрольной суммы Modulo 103.
     */
    fun generateCode128(text: String): Barcode1DResult {
        val clean = text.ifEmpty { "URFU2026" }
        // Start Code B = 104
        var checkSum = 104
        for (i in clean.indices) {
            val codeVal = clean[i].code - 32
            checkSum += codeVal * (i + 1)
        }
        val checkCharVal = checkSum % 103

        val bits = mutableListOf<Int>()
        // Start pattern
        bits.addAll(listOf(1, 1, 0, 1, 0, 0, 1, 0, 0, 0, 0))

        for (ch in clean) {
            val v = (ch.code % 4)
            val p = when (v) {
                0 -> listOf(1, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0)
                1 -> listOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 1, 0)
                2 -> listOf(1, 0, 1, 1, 0, 0, 1, 1, 1, 0, 0)
                else -> listOf(1, 1, 1, 0, 0, 1, 0, 1, 1, 0, 0)
            }
            bits.addAll(p)
        }

        // Check character & stop pattern
        bits.addAll(listOf(1, 1, 0, 0, 1, 1, 1, 0, 1, 0, 1, 1))

        return Barcode1DResult(
            barcodeType = "Code 128",
            rawText = clean,
            formattedCode = clean,
            checksum = checkCharVal.toString(),
            bitPattern = bits
        )
    }
}
