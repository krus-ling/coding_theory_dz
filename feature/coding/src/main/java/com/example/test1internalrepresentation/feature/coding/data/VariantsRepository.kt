package com.example.test1internalrepresentation.feature.coding.data

import com.example.test1internalrepresentation.core.domain.model.SymbolProbability

/**
 * Модель данных варианта из методического пособия (Таблица 1.1).
 *
 * @property number Номер варианта (от 1 до 20).
 * @property upperRow Верхний ряд вероятностей (8 символов).
 * @property lowerRow Нижний ряд вероятностей (8 символов).
 */
data class VariantData(
    val number: Int,
    val upperRow: List<Double>,
    val lowerRow: List<Double>
)

/**
 * Репозиторий вариантов лабораторной работы №1 (Таблица 1.1 методички),
 * распределения Ципфа (N = 120 символов) и генерации текстов.
 */
class VariantsRepository {

    val variants = listOf(
        VariantData(
            number = 1,
            upperRow = listOf(0.209, 0.193, 0.174, 0.118, 0.099, 0.115, 0.087, 0.005),
            lowerRow = listOf(0.180, 0.177, 0.159, 0.152, 0.077, 0.117, 0.077, 0.061)
        ),
        VariantData(
            number = 2,
            upperRow = listOf(0.192, 0.182, 0.173, 0.172, 0.126, 0.099, 0.050, 0.006),
            lowerRow = listOf(0.155, 0.147, 0.138, 0.137, 0.116, 0.110, 0.085, 0.112)
        ),
        VariantData(
            number = 3,
            upperRow = listOf(0.285, 0.183, 0.164, 0.122, 0.093, 0.086, 0.056, 0.011),
            lowerRow = listOf(0.179, 0.177, 0.166, 0.165, 0.162, 0.079, 0.052, 0.020)
        ),
        VariantData(
            number = 4,
            upperRow = listOf(0.161, 0.165, 0.138, 0.132, 0.128, 0.114, 0.087, 0.075),
            lowerRow = listOf(0.220, 0.199, 0.154, 0.121, 0.118, 0.093, 0.076, 0.019)
        ),
        VariantData(
            number = 5,
            upperRow = listOf(0.194, 0.151, 0.131, 0.119, 0.108, 0.100, 0.099, 0.098),
            lowerRow = listOf(0.164, 0.156, 0.140, 0.140, 0.133, 0.110, 0.110, 0.047)
        ),
        VariantData(
            number = 6,
            upperRow = listOf(0.242, 0.188, 0.176, 0.119, 0.118, 0.066, 0.048, 0.043),
            lowerRow = listOf(0.207, 0.175, 0.153, 0.127, 0.108, 0.104, 0.075, 0.051)
        ),
        VariantData(
            number = 7,
            upperRow = listOf(0.190, 0.165, 0.137, 0.122, 0.112, 0.107, 0.091, 0.076),
            lowerRow = listOf(0.199, 0.157, 0.143, 0.140, 0.139, 0.122, 0.063, 0.037)
        ),
        VariantData(
            number = 8,
            upperRow = listOf(0.225, 0.161, 0.136, 0.130, 0.109, 0.096, 0.074, 0.069),
            lowerRow = listOf(0.208, 0.203, 0.149, 0.135, 0.121, 0.094, 0.055, 0.035)
        ),
        VariantData(
            number = 9,
            upperRow = listOf(0.224, 0.203, 0.131, 0.130, 0.124, 0.094, 0.089, 0.005),
            lowerRow = listOf(0.219, 0.192, 0.137, 0.135, 0.112, 0.070, 0.070, 0.065)
        ),
        VariantData(
            number = 10,
            upperRow = listOf(0.195, 0.167, 0.151, 0.130, 0.122, 0.093, 0.080, 0.062),
            lowerRow = listOf(0.215, 0.196, 0.165, 0.133, 0.108, 0.071, 0.069, 0.043)
        ),
        VariantData(
            number = 11,
            upperRow = listOf(0.170, 0.168, 0.166, 0.140, 0.118, 0.110, 0.083, 0.045),
            lowerRow = listOf(0.243, 0.225, 0.224, 0.096, 0.078, 0.067, 0.039, 0.028)
        ),
        VariantData(
            number = 12,
            upperRow = listOf(0.204, 0.184, 0.176, 0.146, 0.134, 0.077, 0.071, 0.008),
            lowerRow = listOf(0.283, 0.275, 0.215, 0.072, 0.057, 0.049, 0.033, 0.016)
        ),
        VariantData(
            number = 13,
            upperRow = listOf(0.214, 0.197, 0.154, 0.153, 0.107, 0.101, 0.051, 0.023),
            lowerRow = listOf(0.182, 0.170, 0.162, 0.158, 0.149, 0.102, 0.060, 0.017)
        ),
        VariantData(
            number = 14,
            upperRow = listOf(0.237, 0.217, 0.142, 0.127, 0.086, 0.086, 0.053, 0.052),
            lowerRow = listOf(0.242, 0.137, 0.132, 0.130, 0.107, 0.106, 0.097, 0.049)
        ),
        VariantData(
            number = 15,
            upperRow = listOf(0.197, 0.182, 0.170, 0.100, 0.094, 0.090, 0.089, 0.078),
            lowerRow = listOf(0.269, 0.257, 0.219, 0.114, 0.067, 0.031, 0.022, 0.021)
        ),
        VariantData(
            number = 16,
            upperRow = listOf(0.213, 0.196, 0.147, 0.142, 0.095, 0.065, 0.031, 0.111),
            lowerRow = listOf(0.229, 0.197, 0.116, 0.102, 0.101, 0.087, 0.065, 0.103)
        ),
        VariantData(
            number = 17,
            upperRow = listOf(0.209, 0.172, 0.137, 0.133, 0.102, 0.095, 0.079, 0.073),
            lowerRow = listOf(0.270, 0.250, 0.172, 0.101, 0.069, 0.063, 0.042, 0.033)
        ),
        VariantData(
            number = 18,
            upperRow = listOf(0.200, 0.192, 0.185, 0.118, 0.105, 0.091, 0.057, 0.052),
            lowerRow = listOf(0.216, 0.206, 0.187, 0.164, 0.093, 0.056, 0.047, 0.031)
        ),
        VariantData(
            number = 19,
            upperRow = listOf(0.243, 0.149, 0.138, 0.118, 0.092, 0.090, 0.087, 0.083),
            lowerRow = listOf(0.193, 0.162, 0.153, 0.129, 0.102, 0.097, 0.085, 0.079)
        ),
        VariantData(
            number = 20,
            upperRow = listOf(0.196, 0.189, 0.187, 0.124, 0.123, 0.088, 0.051, 0.042),
            lowerRow = listOf(0.163, 0.155, 0.154, 0.148, 0.143, 0.096, 0.097, 0.044)
        )
    )

    /**
     * Возвращает список вероятностей символов для указанного варианта.
     *
     * @param variantNumber Номер варианта (1..20).
     * @param isUpper Флаг выбора верхнего ряда (true) или нижнего ряда (false).
     */
    fun getVariantSymbols(variantNumber: Int, isUpper: Boolean): List<SymbolProbability> {
        val variant = variants.find { it.number == variantNumber } ?: variants.first()
        val row = if (isUpper) variant.upperRow else variant.lowerRow
        return row.mapIndexed { index, prob ->
            SymbolProbability(symbol = "a${index + 1}", probability = prob)
        }
    }

    /**
     * Генерирует ансамбль сообщений из N = 120 символов по закону распределения Ципфа
     * для получения максимального балла по методичке (N > 100).
     */
    fun getZipf120Symbols(): List<SymbolProbability> {
        val count = 120
        val weights = (1..count).map { 1.0 / it }
        val sumWeights = weights.sum()
        return weights.mapIndexed { index, w ->
            SymbolProbability(symbol = "s${index + 1}", probability = w / sumWeights)
        }
    }

    /**
     * Возвращает образцовый текст средней длины для тестирования частотного анализа.
     */
    fun getSampleLongText(): String {
        return "Теория информации и кодирования изучает математические методы сжатия, передачи и защиты данных. " +
                "Алгоритмы Хаффмана и Шеннона-Фано устраняют избыточность сообщений в каналах без помех."
    }

    /**
     * Возвращает насыщенный текст, содержащий более 100 уникальных символов алфавита.
     */
    fun getRich100PlusUniqueSymbolsText(): String {
        return "Теория информации & алгоритмы сжатия данных (Lab №1): " +
                "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ " +
                "абвгдеёжзийклмнопрстуфхцчшщъыьэюя " +
                "ABCDEFGHIJKLMNOPQRSTUVWXYZ " +
                "abcdefghijklmnopqrstuvwxyz " +
                "0123456789 " +
                "!@#$%^&*()_+-=[]{}|;:'\",.<>/?~«»—±°×÷"
    }
}
