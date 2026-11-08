package com.example.test1internalrepresentation.feature.coding.domain

import com.example.test1internalrepresentation.core.domain.model.CodeWord
import com.example.test1internalrepresentation.core.domain.model.SymbolProbability
import java.util.PriorityQueue

/**
 * UseCase построения оптимального префиксного кода Хаффмана методом объединения наименее вероятных символов.
 */
class BuildHuffmanUseCase {

    private data class Node(
        val originalIndex: Int? = null,
        val symbol: String? = null,
        val probability: Double,
        val minIndex: Int,
        val left: Node? = null,
        val right: Node? = null
    ) : Comparable<Node> {
        val isLeaf: Boolean get() = left == null && right == null

        override fun compareTo(other: Node): Int {
            val pCmp = this.probability.compareTo(other.probability)
            return if (pCmp != 0) pCmp else this.minIndex.compareTo(other.minIndex)
        }
    }

    /**
     * Строит оптимальные кодовые слова Хаффмана для заданного ансамбля символов.
     *
     * @param symbols Ансамбль символов и их вероятностей.
     * @return Список кодовых слов [CodeWord].
     */
    fun execute(symbols: List<SymbolProbability>): List<CodeWord> {
        if (symbols.isEmpty()) return emptyList()

        val sorted = symbols.mapIndexed { index, sp -> index to sp }
            .sortedByDescending { it.second.probability }

        val pq = PriorityQueue<Node>()
        for ((index, sp) in sorted) {
            pq.add(
                Node(
                    originalIndex = index,
                    symbol = sp.symbol,
                    probability = sp.probability,
                    minIndex = index
                )
            )
        }

        if (pq.size == 1) {
            val single = pq.poll()!!
            pq.add(
                Node(
                    probability = single.probability,
                    minIndex = single.minIndex,
                    left = single,
                    right = null
                )
            )
        }

        while (pq.size > 1) {
            val left = pq.poll()!!
            val right = pq.poll()!!
            val parent = Node(
                probability = left.probability + right.probability,
                minIndex = minOf(left.minIndex, right.minIndex),
                left = left,
                right = right
            )
            pq.add(parent)
        }

        val root = pq.peek()
        val codeMap = HashMap<Int, String>()
        buildCodes(root, "", codeMap)

        return sorted.map { (index, sp) ->
            CodeWord(
                symbol = sp.symbol,
                probability = sp.probability,
                code = codeMap[index] ?: ""
            )
        }
    }

    private fun buildCodes(node: Node?, prefix: String, outMap: MutableMap<Int, String>) {
        if (node == null) return
        if (node.isLeaf && node.originalIndex != null) {
            outMap[node.originalIndex] = if (prefix.isEmpty()) "0" else prefix
            return
        }
        buildCodes(node.left, prefix + "0", outMap)
        buildCodes(node.right, prefix + "1", outMap)
    }
}
