package com.example.test1internalrepresentation.feature.archiver.domain

import com.example.test1internalrepresentation.core.domain.util.BitInputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.PriorityQueue

/**
 * UseCase декодирования и деархивации файлов формата `.huff`.
 * Валидирует сигнатуру 'HF', восстанавливает таблицу частот и дерево кодирования,
 * зачитывает байты и восстанавливает оригинальное имя файла с его расширением.
 */
class DecompressHuffmanUseCase {

    private data class Node(
        val byteVal: Byte? = null,
        val freq: Int,
        val minByte: Int,
        val left: Node? = null,
        val right: Node? = null
    ) : Comparable<Node> {
        val isLeaf: Boolean get() = left == null && right == null

        override fun compareTo(other: Node): Int {
            val freqCmp = this.freq.compareTo(other.freq)
            return if (freqCmp != 0) freqCmp else this.minByte.compareTo(other.minByte)
        }
    }

    /**
     * Выполняет деархивацию сжатого массива байт архива Хаффмана.
     *
     * @param compressedBytes Массив байт сжатого архива.
     * @param archiveFileName Имя архива.
     * @return [DecompressionReport] с восстановленными данными и исходным именем файла.
     */
    operator fun invoke(compressedBytes: ByteArray, archiveFileName: String = "archive.huff"): DecompressionReport {
        if (compressedBytes.isEmpty()) {
            return DecompressionReport(
                archiveFileName = archiveFileName,
                restoredFileName = "restored_file.bin",
                archiveSizeBytes = 0,
                restoredSizeBytes = 0,
                alphabetSize = 0,
                restoredData = ByteArray(0),
                sampleHex = ""
            )
        }

        val byteInput = ByteArrayInputStream(compressedBytes)
        val dataIn = DataInputStream(byteInput)

        val sig1 = dataIn.readByte().toInt().toChar()
        val sig2 = dataIn.readByte().toInt().toChar()
        require(sig1 == 'H' && sig2 == 'F') { "Некорректный формат архива: неверная сигнатура '$sig1$sig2', ожидалась 'HF'" }

        val nameLength = dataIn.readUnsignedShort()
        val nameBytes = ByteArray(nameLength)
        dataIn.readFully(nameBytes)
        val rawName = String(nameBytes, StandardCharsets.UTF_8)
        val restoredFileName = File(rawName).name
            .replace(Regex("[^a-zA-Z0-9._\\-а-яА-ЯёЁ ]"), "_")
            .ifEmpty { "restored_file.bin" }

        val originalSize = dataIn.readInt()
        require(originalSize >= 0) { "Некорректный отрицательный размер распакованных данных: $originalSize" }
        val maxDecompressedBytes = 100 * 1024 * 1024 // 100 MB safety limit
        require(originalSize <= maxDecompressedBytes) {
            "Размер файла в архиве ($originalSize байт) превышает допустимый предел безопасности (100 МБ)"
        }

        if (originalSize == 0) {
            return DecompressionReport(
                archiveFileName = archiveFileName,
                restoredFileName = restoredFileName,
                archiveSizeBytes = compressedBytes.size.toLong(),
                restoredSizeBytes = 0,
                alphabetSize = 0,
                restoredData = ByteArray(0),
                sampleHex = ""
            )
        }

        val alphabetSize = dataIn.readInt()
        require(alphabetSize in 1..256) { "Некорректная мощность алфавита: $alphabetSize (допустимо от 1 до 256)" }

        val frequencies = HashMap<Byte, Int>()
        for (i in 0 until alphabetSize) {
            val byteVal = dataIn.readByte()
            val flag = dataIn.readByte().toInt()
            val freq = when (flag) {
                0 -> dataIn.readByte().toInt() and 0xFF
                1 -> dataIn.readUnsignedShort()
                2 -> dataIn.readInt()
                else -> throw IllegalArgumentException("Неизвестный флаг формата частоты: $flag")
            }
            require(freq > 0) { "Частота появления байта должна быть больше 0: $freq" }
            frequencies[byteVal] = freq
        }

        val totalFreq = frequencies.values.sumOf { it.toLong() }
        require(totalFreq == originalSize.toLong()) {
            "Поврежден заголовок архива: сумма частот ($totalFreq) не совпадает с размером файла ($originalSize)"
        }

        val pq = PriorityQueue<Node>()
        for ((byteVal, freq) in frequencies) {
            pq.add(
                Node(
                    byteVal = byteVal,
                    freq = freq,
                    minByte = byteVal.toInt() and 0xFF
                )
            )
        }

        if (pq.size == 1) {
            val single = pq.poll()!!
            pq.add(
                Node(
                    freq = single.freq,
                    minByte = single.minByte,
                    left = single,
                    right = null
                )
            )
        }

        while (pq.size > 1) {
            val left = pq.poll()!!
            val right = pq.poll()!!
            pq.add(
                Node(
                    freq = left.freq + right.freq,
                    minByte = minOf(left.minByte, right.minByte),
                    left = left,
                    right = right
                )
            )
        }

        val root = pq.peek() ?: error("Ошибка восстановления дерева декодирования")
        val restoredData = ByteArray(originalSize)

        BitInputStream(byteInput).use { bitInput ->
            var decodedCount = 0
            while (decodedCount < originalSize) {
                var curr: Node? = root
                while (curr != null && !curr.isLeaf) {
                    val bit = bitInput.readBit()
                    if (bit == -1) break
                    curr = if (bit == 0) curr.left else curr.right
                }

                if (curr != null && curr.isLeaf && curr.byteVal != null) {
                    restoredData[decodedCount] = curr.byteVal
                    decodedCount++
                } else {
                    break
                }
            }

            if (decodedCount < originalSize) {
                throw IllegalArgumentException(
                    "Архив поврежден: прочитано $decodedCount байт из ожидаемых $originalSize"
                )
            }
        }

        val sampleHex = restoredData.take(32).joinToString(" ") { "%02X".format(it) }

        return DecompressionReport(
            archiveFileName = archiveFileName,
            restoredFileName = restoredFileName,
            archiveSizeBytes = compressedBytes.size.toLong(),
            restoredSizeBytes = restoredData.size.toLong(),
            alphabetSize = alphabetSize,
            restoredData = restoredData,
            sampleHex = sampleHex
        )
    }
}
