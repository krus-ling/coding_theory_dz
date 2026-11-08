package com.example.test1internalrepresentation.core.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class BitStreamTest {

    @Test
    fun testBitOutputAndInput() {
        val outStream = ByteArrayOutputStream()
        BitOutputStream(outStream).use { bitOut ->
            bitOut.writeBits("1101")
            bitOut.writeBits("0010")
            bitOut.flushBits()
        }

        val bytes = outStream.toByteArray()
        assertEquals(1, bytes.size)
        // 11010010 in binary is 0xD2 (210 or -46)
        assertEquals(0xD2.toByte(), bytes[0])

        val inStream = ByteArrayInputStream(bytes)
        BitInputStream(inStream).use { bitIn ->
            val resultBits = buildString {
                repeat(8) {
                    append(bitIn.readBit())
                }
            }
            assertEquals("11010010", resultBits)
            assertEquals(-1, bitIn.readBit())
        }
    }

    @Test
    fun testFormatUtils() {
        assertEquals("0 Б", FormatUtils.formatFileSize(0))
        assertEquals("100 Б", FormatUtils.formatShortSize(100))
        assertEquals("' ' (Пробел)", FormatUtils.formatByteLabel(32.toByte()))
        assertEquals("'\\n' (Перенос)", FormatUtils.formatByteLabel(10.toByte()))
        assertEquals("'A'", FormatUtils.formatByteLabel('A'.code.toByte()))
        assertEquals("0xFF", FormatUtils.formatByteLabel(0xFF.toByte()))
    }

    @Test
    fun testExtensions() {
        val pi = 3.14159265
        assertEquals("3.1416", pi.formatDecimal(4))
        assertEquals("3.14", pi.formatDecimal(2))
    }
}
