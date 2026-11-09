package com.example.test1internalrepresentation.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.test1internalrepresentation.feature.coding.ui.CodingViewModel
import com.example.test1internalrepresentation.feature.coding.ui.InputScreen
import com.example.test1internalrepresentation.feature.coding.ui.ResultsScreen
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
            modifier = Modifier.edgeSwipeBack(
                enabled = backStack.size > 1,
                onBack = { navigateBack() }
            ),
            onBack = { navigateBack() },
            transitionSpec = {
                (slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(TRANSITION_DURATION))) togetherWith
                (slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(TRANSITION_DURATION)))
            },
            popTransitionSpec = {
                (slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(TRANSITION_DURATION))) togetherWith
                (slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(durationMillis = TRANSITION_DURATION, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(TRANSITION_DURATION)))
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
                    val analysis = codingState.analysisResult
                    if (analysis != null) {
                        ResultsScreen(
                            analysis = analysis,
                            onBackClick = { navigateBack() }
                        )
                    } else {
                        navigateBack()
                    }
                }

                entry<Screen.Lab2Compressor> {
                    Lab2Screen(
                        onBackClick = { navigateBack() }
                    )
                }
            }
        )
    }
}
