package com.example.test1internalrepresentation.feature.coding.domain

import com.example.test1internalrepresentation.core.domain.model.CodeWord
import com.example.test1internalrepresentation.core.domain.model.SymbolProbability
import kotlin.math.abs

/**
 * UseCase построения двоичного кода алгоритмом Шеннона — Фано путем рекурсивного деления упорядоченного списка на две группы.
 */
class BuildShannonFanoUseCase {

    private data class IndexedSymbol(
        val originalIndex: Int,
        val item: SymbolProbability
    )

    /**
     * Строит кодовые слова методом Шеннона — Фано.
     *
     * @param symbols Исходный ансамбль символов с вероятностями.
     * @return Список построенных кодовых слов [CodeWord].
     */
    fun execute(symbols: List<SymbolProbability>): List<CodeWord> {
        if (symbols.isEmpty()) return emptyList()

        val indexed = symbols.mapIndexed { index, sp -> IndexedSymbol(index, sp) }
        val sorted = indexed.sortedByDescending { it.item.probability }
        val codeMap = HashMap<Int, String>()

        buildCodes(sorted, "", codeMap)

        return sorted.map { elem ->
            CodeWord(
                symbol = elem.item.symbol,
                probability = elem.item.probability,
                code = codeMap[elem.originalIndex] ?: ""
            )
        }
    }

    private fun buildCodes(
        list: List<IndexedSymbol>,
        prefix: String,
        outMap: MutableMap<Int, String>
    ) {
        if (list.size == 1) {
            val item = list.first()
            outMap[item.originalIndex] = if (prefix.isEmpty()) "0" else prefix
            return
        }

        var total = 0.0
        for (elem in list) {
            total += elem.item.probability
        }

        var halfSum = 0.0
        var splitIndex = 0
        var minDiff = Double.MAX_VALUE

        // Loop strictly up to list.size - 2 so both group0 and group1 are guaranteed non-empty
        for (i in 0 until list.size - 1) {
            halfSum += list[i].item.probability
            val rest = total - halfSum
            val diff = abs(halfSum - rest)
            if (diff < minDiff) {
                minDiff = diff
                splitIndex = i
            }
        }

        splitIndex = splitIndex.coerceIn(0, list.size - 2)

        val group0 = list.subList(0, splitIndex + 1)
        val group1 = list.subList(splitIndex + 1, list.size)

        buildCodes(group0, prefix + "0", outMap)
        buildCodes(group1, prefix + "1", outMap)
    }
}
