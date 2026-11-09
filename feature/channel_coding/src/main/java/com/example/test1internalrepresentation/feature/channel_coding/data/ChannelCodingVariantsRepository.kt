package com.example.test1internalrepresentation.feature.channel_coding.data

import com.example.test1internalrepresentation.feature.channel_coding.domain.CyclicCodeVariantData
import com.example.test1internalrepresentation.feature.channel_coding.domain.GroupCodeVariantData
import com.example.test1internalrepresentation.feature.channel_coding.domain.ParitySubmatrixVariant

/**
 * Репозиторий всех вариантов из методического руководства по Лабораторной работе №3.
 * Содержит Таблицу 2.1 (18 вариантов проверочных матриц),
 * Таблицу 2.2 (10 вариантов комбинаций группового кода 9,5)
 * и Таблицу 2.3 (10 вариантов образующих полиномов циклических кодов).
 */
class ChannelCodingVariantsRepository {

    /**
     * Таблица 2.1: Варианты проверочной матрицы кода P (размер 5x4).
     */
    val parityVariants: List<ParitySubmatrixVariant> = listOf(
        ParitySubmatrixVariant(1, listOf(
            listOf(0, 0, 1, 1),
            listOf(0, 1, 0, 1),
            listOf(1, 0, 0, 1),
            listOf(1, 0, 1, 0),
            listOf(1, 1, 0, 0)
        )),
        ParitySubmatrixVariant(2, listOf(
            listOf(0, 1, 1, 0),
            listOf(1, 0, 1, 0),
            listOf(1, 1, 0, 0),
            listOf(1, 0, 1, 1),
            listOf(0, 1, 1, 1)
        )),
        ParitySubmatrixVariant(3, listOf(
            listOf(1, 1, 1, 1),
            listOf(0, 1, 1, 1),
            listOf(0, 0, 1, 1),
            listOf(1, 0, 0, 1),
            listOf(1, 1, 0, 0)
        )),
        ParitySubmatrixVariant(4, listOf(
            listOf(1, 1, 0, 1),
            listOf(0, 1, 1, 0),
            listOf(1, 0, 1, 1),
            listOf(1, 1, 1, 0),
            listOf(0, 1, 1, 1)
        )),
        ParitySubmatrixVariant(5, listOf(
            listOf(1, 1, 1, 0),
            listOf(1, 1, 1, 1),
            listOf(0, 1, 1, 1),
            listOf(0, 0, 1, 1),
            listOf(1, 0, 0, 1)
        )),
        ParitySubmatrixVariant(6, listOf(
            listOf(0, 1, 1, 1),
            listOf(1, 0, 1, 0),
            listOf(1, 1, 0, 0),
            listOf(0, 1, 1, 0),
            listOf(1, 0, 1, 1)
        )),
        ParitySubmatrixVariant(7, listOf(
            listOf(1, 1, 0, 0),
            listOf(1, 0, 0, 1),
            listOf(1, 0, 1, 1),
            listOf(0, 1, 1, 1),
            listOf(0, 1, 0, 1)
        )),
        ParitySubmatrixVariant(8, listOf(
            listOf(0, 0, 1, 1),
            listOf(0, 1, 1, 0),
            listOf(1, 1, 0, 0),
            listOf(0, 1, 1, 1),
            listOf(1, 1, 1, 0)
        )),
        ParitySubmatrixVariant(9, listOf(
            listOf(1, 1, 1, 1),
            listOf(1, 1, 1, 0),
            listOf(1, 1, 0, 1),
            listOf(1, 0, 1, 1),
            listOf(0, 1, 1, 1)
        )),
        ParitySubmatrixVariant(10, listOf(
            listOf(0, 1, 0, 1),
            listOf(1, 0, 1, 0),
            listOf(0, 1, 1, 1),
            listOf(1, 1, 1, 1),
            listOf(1, 1, 1, 0)
        )),
        ParitySubmatrixVariant(11, listOf(
            listOf(1, 0, 1, 1),
            listOf(1, 1, 0, 1),
            listOf(1, 1, 1, 0),
            listOf(1, 1, 1, 1),
            listOf(0, 1, 1, 1)
        )),
        ParitySubmatrixVariant(12, listOf(
            listOf(1, 0, 1, 0),
            listOf(0, 0, 1, 1),
            listOf(1, 1, 1, 0),
            listOf(1, 1, 0, 1),
            listOf(0, 1, 1, 1)
        )),
        ParitySubmatrixVariant(13, listOf(
            listOf(1, 1, 0, 1),
            listOf(1, 1, 1, 0),
            listOf(1, 1, 1, 1),
            listOf(0, 1, 1, 1),
            listOf(1, 0, 1, 1)
        )),
        ParitySubmatrixVariant(14, listOf(
            listOf(0, 1, 0, 1),
            listOf(1, 0, 1, 1),
            listOf(1, 0, 1, 0),
            listOf(1, 0, 0, 1),
            listOf(0, 0, 1, 1)
        )),
        ParitySubmatrixVariant(15, listOf(
            listOf(0, 1, 1, 1),
            listOf(1, 0, 1, 1),
            listOf(1, 1, 0, 1),
            listOf(1, 1, 1, 0),
            listOf(1, 1, 1, 1)
        )),
        ParitySubmatrixVariant(16, listOf(
            listOf(1, 0, 0, 1),
            listOf(0, 0, 1, 1),
            listOf(0, 1, 1, 0),
            listOf(1, 1, 0, 0),
            listOf(1, 0, 1, 1)
        )),
        ParitySubmatrixVariant(17, listOf(
            listOf(1, 1, 1, 0),
            listOf(0, 0, 1, 1),
            listOf(1, 1, 0, 1),
            listOf(0, 1, 1, 0),
            listOf(1, 1, 1, 1)
        )),
        ParitySubmatrixVariant(18, listOf(
            listOf(0, 1, 0, 1),
            listOf(0, 0, 1, 1),
            listOf(1, 0, 1, 1),
            listOf(1, 1, 0, 1),
            listOf(1, 1, 1, 0)
        ))
    )

    /**
     * Таблица 2.2: Варианты информационных (5 бит) и избыточных принятых комбинаций (9 бит).
     */
    val groupCodeVariants: List<GroupCodeVariantData> = listOf(
        GroupCodeVariantData(0, listOf(1, 1, 0, 0, 1), listOf(1, 0, 0, 0, 1, 0, 0, 1, 0), listOf(0, 0, 1, 0, 1, 1, 0, 0, 1)),
        GroupCodeVariantData(1, listOf(1, 0, 1, 0, 1), listOf(0, 1, 0, 1, 0, 1, 1, 0, 0), listOf(1, 0, 0, 1, 0, 1, 1, 1, 0)),
        GroupCodeVariantData(2, listOf(1, 0, 1, 1, 1), listOf(1, 0, 1, 0, 0, 1, 0, 1, 1), listOf(0, 1, 1, 0, 0, 0, 1, 0, 1)),
        GroupCodeVariantData(3, listOf(1, 1, 1, 0, 1), listOf(0, 1, 1, 1, 0, 0, 0, 0, 1), listOf(1, 1, 0, 0, 1, 0, 0, 0, 1)),
        GroupCodeVariantData(4, listOf(0, 1, 0, 1, 1), listOf(1, 0, 0, 1, 1, 0, 1, 1, 1), listOf(1, 0, 0, 1, 1, 1, 1, 0, 0)),
        GroupCodeVariantData(5, listOf(0, 1, 1, 1, 0), listOf(1, 1, 0, 0, 1, 1, 0, 1, 0), listOf(0, 1, 0, 0, 1, 1, 0, 1, 1)),
        GroupCodeVariantData(6, listOf(1, 0, 1, 1, 0), listOf(0, 0, 1, 1, 0, 0, 1, 0, 0), listOf(1, 0, 1, 1, 0, 1, 0, 1, 0)),
        GroupCodeVariantData(7, listOf(1, 1, 1, 1, 0), listOf(0, 1, 0, 1, 1, 1, 0, 1, 0), listOf(0, 1, 1, 0, 1, 0, 1, 1, 1)),
        GroupCodeVariantData(8, listOf(1, 0, 0, 1, 1), listOf(1, 0, 1, 1, 0, 0, 0, 1, 1), listOf(1, 0, 0, 1, 0, 1, 1, 0, 0)),
        GroupCodeVariantData(9, listOf(1, 1, 0, 1, 1), listOf(0, 1, 0, 0, 1, 0, 1, 0, 1), listOf(0, 1, 1, 1, 1, 0, 0, 0, 1))
    )

    /**
     * Таблица 2.3: Варианты циклических кодов (образующий многочлен K(x), инф. часть, принятый код).
     */
    val cyclicVariants: List<CyclicCodeVariantData> = listOf(
        CyclicCodeVariantData(0, listOf(1, 0, 0, 0, 1, 1), listOf(0, 1, 0, 0, 1, 0, 1, 0, 1), listOf(1, 0, 1, 1, 1, 0, 0, 1, 0, 1, 1, 0, 0, 0)),
        CyclicCodeVariantData(1, listOf(1, 0, 0, 1, 0, 1), listOf(1, 0, 1, 1, 0, 1, 0, 0, 1), listOf(0, 1, 0, 0, 1, 1, 0, 1, 1, 0, 0, 1, 0, 1)),
        CyclicCodeVariantData(2, listOf(1, 0, 0, 1, 1, 1), listOf(1, 0, 0, 1, 1, 1, 0, 1, 0), listOf(1, 0, 0, 1, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1)),
        CyclicCodeVariantData(3, listOf(1, 0, 1, 0, 0, 1), listOf(0, 1, 1, 0, 0, 0, 1, 1, 1), listOf(1, 1, 0, 0, 0, 1, 0, 1, 0, 0, 1, 0, 1, 1)),
        CyclicCodeVariantData(4, listOf(1, 0, 1, 0, 1, 1), listOf(1, 1, 0, 1, 0, 1, 1, 0, 0), listOf(0, 1, 1, 1, 1, 0, 1, 0, 0, 1, 0, 0, 1, 0)),
        CyclicCodeVariantData(5, listOf(1, 0, 1, 1, 1, 1), listOf(1, 0, 1, 1, 0, 0, 1, 1, 0), listOf(1, 0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 1, 1)),
        CyclicCodeVariantData(6, listOf(1, 1, 0, 0, 1, 1), listOf(0, 1, 0, 0, 1, 0, 1, 0, 1), listOf(0, 1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 0, 0, 0)),
        CyclicCodeVariantData(7, listOf(1, 1, 0, 0, 0, 1), listOf(1, 0, 1, 1, 0, 1, 0, 1, 1), listOf(1, 1, 1, 0, 0, 1, 0, 0, 0, 1, 1, 0, 0, 1)),
        CyclicCodeVariantData(8, listOf(1, 1, 0, 1, 0, 1), listOf(0, 1, 0, 0, 0, 1, 1, 1, 0), listOf(0, 1, 0, 1, 1, 0, 0, 1, 1, 0, 1, 0, 1, 0)),
        CyclicCodeVariantData(9, listOf(1, 1, 0, 1, 1, 1), listOf(1, 1, 0, 1, 1, 1, 0, 0, 1), listOf(1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 0, 1, 0, 0))
    )
}
