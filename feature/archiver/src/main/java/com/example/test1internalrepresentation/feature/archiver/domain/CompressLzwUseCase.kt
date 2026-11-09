package com.example.test1internalrepresentation.feature.archiver.domain

import java.io.ByteArrayOutputStream

/**
 * Вариант алгоритма упаковки данных: LZW (Лемпел — Зив — Велч),
 * подробно рассмотренный в методичке (раздел 3.2, стр. 9-11).
 *
 * Работает со словарем фраз, динамически расширяемым в процессе однопроходного сжатия.
 */
class CompressLzwUseCase {

    /**
     * Сжимает входной массив байт методом LZW.
     * Коды словаря кодируются 16-битными словами (Big-Endian).
     */
    fun execute(data: ByteArray): ByteArray {
        if (data.isEmpty()) return ByteArray(0)

        val dictionary = HashMap<ByteArrayKey, Int>()
        for (i in 0..255) {
            dictionary[ByteArrayKey(byteArrayOf(i.toByte()))] = i
        }

        var nextCode = 256
        val output = ByteArrayOutputStream()
        var currentPrefix = byteArrayOf(data[0])

        for (i in 1 until data.size) {
            val nextByte = data[i]
            val extended = currentPrefix + nextByte
            val extendedKey = ByteArrayKey(extended)

            if (dictionary.containsKey(extendedKey)) {
                currentPrefix = extended
            } else {
                val code = dictionary[ByteArrayKey(currentPrefix)] ?: 0
                output.write((code ushr 8) and 0xFF)
                output.write(code and 0xFF)

                // Ограничиваем словарь до 65535 (16 бит)
                if (nextCode < 65535) {
                    dictionary[extendedKey] = nextCode++
                }
                currentPrefix = byteArrayOf(nextByte)
            }
        }

        val lastCode = dictionary[ByteArrayKey(currentPrefix)] ?: 0
        output.write((lastCode ushr 8) and 0xFF)
        output.write(lastCode and 0xFF)

        return output.toByteArray()
    }
}

/**
 * Вспомогательный класс-обертка для корректного equals/hashCode в словаре фраз.
 */
class ByteArrayKey(val bytes: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ByteArrayKey) return false
        return bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int = bytes.contentHashCode()
}
