package com.example.test1internalrepresentation.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.test1internalrepresentation.core.ui.util.AdaptiveContainer
import com.example.test1internalrepresentation.core.ui.util.edgeSwipeBack
import com.example.test1internalrepresentation.feature.archiver.ui.Lab2Screen
import com.example.test1internalrepresentation.feature.barcodes.ui.BarcodesScreen
import com.example.test1internalrepresentation.feature.channel_coding.ui.ChannelCodingScreen
import com.example.test1internalrepresentation.feature.coding.ui.CodingViewModel
import com.example.test1internalrepresentation.feature.coding.ui.InputScreen
import com.example.test1internalrepresentation.feature.coding.ui.ResultsScreen
import com.example.test1internalrepresentation.feature.crypto.ui.CryptoScreen
import com.example.test1internalrepresentation.feature.representation.ui.RepresentationScreen
import com.example.test1internalrepresentation.ui.home.HomeScreen

private const val TRANSITION_DURATION = 350

/**
 * Корневой навигационный контейнер приложения на базе Navigation 3.
 * Управляет стеком экранов [rememberNavBackStack], свайпами назад и плавными переходами.
 */
@Composable
fun RootScreen() {
    val backStack = rememberNavBackStack(Screen.Home)
    val homeLazyListState = rememberLazyListState()

    val codingViewModel: CodingViewModel = viewModel()
    val codingState by codingViewModel.uiState.collectAsState()

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    AdaptiveContainer {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .edgeSwipeBack(
                    enabled = backStack.size > 1,
                    onBack = { navigateBack() }
                ),
            onBack = { navigateBack() },
            transitionSpec = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                ) togetherWith
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                )
            },
            popTransitionSpec = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                ) togetherWith
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                )
            },
            entryProvider = entryProvider {
                entry<Screen.Home> {
                    HomeScreen(
                        lazyListState = homeLazyListState,
                        onNavigateToScreen = { targetScreen ->
                            backStack.add(targetScreen)
                        }
                    )
                }

                entry<Screen.Representation> {
                    RepresentationScreen(
                        onBackClick = { navigateBack() }
                    )
                }

                entry<Screen.Coding> {
                    InputScreen(
                        state = codingState,
                        onSelectMode = { codingViewModel.selectMode(it) },
                        onTextChanged = { codingViewModel.onTextChanged(it) },
                        onInsertRichTextPreset = { codingViewModel.onInsertRichTextPreset() },
                        onCustomProbChanged = { codingViewModel.onCustomProbabilitiesChanged(it) },
                        onCalculateClick = {
                            codingViewModel.calculate()
                            if (codingViewModel.uiState.value.errorMessage == null && codingViewModel.uiState.value.analysisResult != null) {
                                backStack.add(Screen.CodingResults)
                            }
                        },
                        onBackClick = { navigateBack() }
                    )
                }

                entry<Screen.CodingResults> {
                    codingState.analysisResult?.let { analysis ->
                        ResultsScreen(
                            analysis = analysis,
                            onBackClick = { navigateBack() }
                        )
                    }
                }

                entry<Screen.Lab2Compressor> {
                    Lab2Screen(
                        onBackClick = { navigateBack() }
                    )
                }

                entry<Screen.ChannelCoding> {
                    ChannelCodingScreen(
                        onBackClick = { navigateBack() }
                    )
                }

                entry<Screen.CryptoPrng> {
                    CryptoScreen(
                        onBackClick = { navigateBack() }
                    )
                }

                entry<Screen.Barcodes> {
                    BarcodesScreen(
                        onBackClick = { navigateBack() }
                    )
                }
            }
        )
    }
}
