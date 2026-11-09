package com.example.test1internalrepresentation.feature.channel_coding.domain

import com.example.test1internalrepresentation.feature.channel_coding.data.ChannelCodingVariantsRepository

/**
 * Реализация группового (блочного) систематического кода (9, 5)
 * в соответствии с разделом 3.1 и заданием 4.1 методички (стр. 17-21).
 */
class GroupCodeUseCase(
    private val repository: ChannelCodingVariantsRepository = ChannelCodingVariantsRepository()
) {

    /**
     * Выполняет полный расчет по заданному номеру варианта матрицы P (1..18)
     * и кодовой комбинации из Таблицы 2.2 (0..9).
     *
     * @param parityVariantNum Номер варианта проверочной матрицы P (1..18).
     * @param dataVariantNum Номер варианта данных (0..9).
     * @param isCombination2 Флаг выбора принятой комбинации: false — комбинация 1, true — комбинация 2.
     * @param customInfoBits Пользовательские 5 информационных бит (если null — берется из таблицы).
     * @param customReceivedWord Пользовательское 9-битное принятое слово (если null — из таблицы).
     */
    fun execute(
        parityVariantNum: Int,
        dataVariantNum: Int,
        isCombination2: Boolean = false,
        customInfoBits: List<Int>? = null,
        customReceivedWord: List<Int>? = null
    ): GroupCodeAnalysisResult {
        val pVar = repository.parityVariants.find { it.number == parityVariantNum }
            ?: repository.parityVariants.first()
        val dVar = repository.groupCodeVariants.find { it.number == dataVariantNum }
            ?: repository.groupCodeVariants.first()

        val pMatrix = pVar.matrixP // 5 строк, 4 столбца
        val infoBits = customInfoBits ?: dVar.infoBits
        val receivedWord = customReceivedWord ?: (if (isCombination2) dVar.receivedCombination2 else dVar.receivedCombination1)

        // 1. Построение контрольных соотношений для c1..c4
        // c_j = a1*p1j ^ a2*p2j ^ ... ^ a5*p5j
        val parityFormulas = mutableListOf<String>()
        val checkBits = mutableListOf<Int>()

        for (col in 0 until 4) {
            val participatingBits = mutableListOf<String>()
            var sum = 0
            for (row in 0 until 5) {
                if (pMatrix[row][col] == 1) {
                    participatingBits.add("a${row + 1}")
                    sum = sum xor infoBits[row]
                }
            }
            val formulaStr = "c${col + 1} = " + if (participatingBits.isEmpty()) "0" else participatingBits.joinToString(" ⊕ ")
            parityFormulas.add(formulaStr)
            checkBits.add(sum)
        }

        // Правильное кодовое слово: 5 информационных + 4 проверочных
        val correctCodeword = infoBits + checkBits

        // 2. Построение проверочной матрицы H = [P^T | I_4] размера 4 x 9
        // Столбцы 1..5 соответствуют строкам P (т.е. P^T), столбцы 6..9 — единичная матрица I_4
        val matrixH = mutableListOf<List<Int>>()
        for (r in 0 until 4) {
            val rowH = mutableListOf<Int>()
            for (c in 0 until 5) {
                rowH.add(pMatrix[c][r]) // P^T
            }
            for (c in 0 until 4) {
                rowH.add(if (c == r) 1 else 0) // I_4
            }
            matrixH.add(rowH)
        }

        // 3. Вычисление синдрома: S = R * H^T (4 бита)
        // S_r = sum_{j=0..8} (R[j] * H[r][j]) mod 2
        val syndrome = mutableListOf<Int>()
        for (r in 0 until 4) {
            var sum = 0
            for (col in 0 until 9) {
                sum = sum xor (receivedWord[col] * matrixH[r][col])
            }
            syndrome.add(sum)
        }

        val hasError = syndrome.any { it != 0 }

        // 4. Локализация однократной ошибки (поиск столбца H, совпадающего с S)
        var errorBitIndex: Int? = null
        if (hasError) {
            for (col in 0 until 9) {
                var matches = true
                for (r in 0 until 4) {
                    if (matrixH[r][col] != syndrome[r]) {
                        matches = false
                        break
                    }
                }
                if (matches) {
                    errorBitIndex = col + 1 // 1-based индекс (1..9)
                    break
                }
            }
        }

        // 5. Исправление однократной ошибки
        val correctedWord = if (errorBitIndex != null) {
            receivedWord.toMutableList().also {
                val idx = errorBitIndex - 1
                it[idx] = it[idx] xor 1
            }
        } else if (!hasError) {
            receivedWord
        } else {
            null // Многократная ошибка, синдром не совпал ни с одним одиночным столбцом
        }

        // 6. Поиск 2 примеров двухкратных ошибок, приводящих к тому же контрольному синдрому
        // Ищем пары столбцов (j1, j2), где (H_col[j1] ^ H_col[j2]) == S
        val doubleErrorExamples = mutableListOf<Pair<List<Int>, String>>()
        if (hasError) {
            for (i in 0 until 9) {
                for (j in (i + 1) until 9) {
                    var matches = true
                    for (r in 0 until 4) {
                        val colSum = matrixH[r][i] xor matrixH[r][j]
                        if (colSum != syndrome[r]) {
                            matches = false
                            break
                        }
                    }
                    if (matches) {
                        val errorVector = MutableList(9) { 0 }
                        errorVector[i] = 1
                        errorVector[j] = 1
                        val desc = "Ошибки в разрядах ${i + 1} и ${j + 1}: e = $errorVector дает синдром $syndrome"
                        doubleErrorExamples.add(errorVector to desc)
                        if (doubleErrorExamples.size >= 2) break
                    }
                }
                if (doubleErrorExamples.size >= 2) break
            }
        }

        return GroupCodeAnalysisResult(
            variantNumber = dataVariantNum,
            matrixP = pMatrix,
            matrixH = matrixH,
            parityFormulas = parityFormulas,
            infoBits = infoBits,
            correctCodeword = correctCodeword,
            receivedWord = receivedWord,
            syndrome = syndrome,
            hasError = hasError,
            errorBitIndex = errorBitIndex,
            correctedWord = correctedWord,
            doubleErrorExamples = doubleErrorExamples
        )
    }
}
