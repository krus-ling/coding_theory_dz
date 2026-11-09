package com.example.test1internalrepresentation.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Маршруты и экраны навигации приложения на базе Navigation 3.
 * Каждый экран реализует [NavKey] и сериализуем для автоматического сохранения
 * состояния стека навигации [rememberNavBackStack] при поворотах и смерти процесса.
 */
@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Home : Screen

    @Serializable
    data object Representation : Screen

    @Serializable
    data object Coding : Screen

    @Serializable
    data object CodingResults : Screen

    @Serializable
    data object Lab2Compressor : Screen

    @Serializable
    data object ChannelCoding : Screen

    @Serializable
    data object CryptoPrng : Screen

    @Serializable
    data object Barcodes : Screen
}
