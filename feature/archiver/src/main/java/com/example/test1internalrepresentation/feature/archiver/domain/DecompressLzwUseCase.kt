package com.example.test1internalrepresentation.feature.archiver.domain

import java.io.ByteArrayOutputStream

/**
 * Декомпрессор LZW, восстанавливающий словарь фраз на лету без необходимости
 * сохранять его в теле архива (раздел 3.2 методички).
 */
class DecompressLzwUseCase {

    fun execute(compressedData: ByteArray): ByteArray {
        if (compressedData.isEmpty() || compressedData.size % 2 != 0) return ByteArray(0)

        val codes = ArrayList<Int>(compressedData.size / 2)
        for (i in 0 until compressedData.size step 2) {
            val high = compressedData[i].toInt() and 0xFF
            val low = compressedData[i + 1].toInt() and 0xFF
            codes.add((high shl 8) or low)
        }

        if (codes.isEmpty()) return ByteArray(0)

        val dictionary = ArrayList<ByteArray>()
        for (i in 0..255) {
            dictionary.add(byteArrayOf(i.toByte()))
        }

        val output = ByteArrayOutputStream()
        var oldCode = codes[0]
        var phrase = dictionary.getOrNull(oldCode) ?: return ByteArray(0)
        output.write(phrase)
        var nextCode = 256

        for (i in 1 until codes.size) {
            val newCode = codes[i]
            val currentPhrase: ByteArray = when {
                newCode < dictionary.size -> dictionary[newCode]
                newCode == nextCode -> phrase + phrase[0]
                else -> return ByteArray(0) // поврежденные данные
            }

            output.write(currentPhrase)

            if (nextCode < 65535) {
                dictionary.add(phrase + currentPhrase[0])
                nextCode++
            }
            phrase = currentPhrase
        }

        return output.toByteArray()
    }
}
