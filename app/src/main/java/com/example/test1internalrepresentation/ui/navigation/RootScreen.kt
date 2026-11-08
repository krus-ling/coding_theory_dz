package com.example.test1internalrepresentation.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.test1internalrepresentation.feature.archiver.ui.Lab2Screen
import com.example.test1internalrepresentation.feature.coding.ui.CodingViewModel
import com.example.test1internalrepresentation.feature.coding.ui.InputScreen
import com.example.test1internalrepresentation.feature.coding.ui.ResultsScreen
import com.example.test1internalrepresentation.feature.representation.ui.RepresentationScreen
import com.example.test1internalrepresentation.ui.home.HomeScreen

/**
 * Корневой навигационный контейнер приложения.
 * Сохраняет состояние скролла [homeLazyListState] при переходах между экранами.
 */
@Composable
fun RootScreen() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    val homeLazyListState = rememberLazyListState()

    val codingViewModel: CodingViewModel = viewModel()
    val codingState by codingViewModel.uiState.collectAsState()
    var isShowingResults by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentScreen) {
            is Screen.Home -> {
                HomeScreen(
                    lazyListState = homeLazyListState,
                    onNavigateToScreen = { targetScreen ->
                        isShowingResults = false
                        currentScreen = targetScreen
                    }
                )
            }

            is Screen.Representation -> {
                RepresentationScreen(
                    onBackClick = { currentScreen = Screen.Home }
                )
            }

            is Screen.Coding -> {
                val currentAnalysis = codingState.analysisResult
                if (isShowingResults && currentAnalysis != null) {
                    ResultsScreen(
                        analysis = currentAnalysis,
                        onBackClick = { isShowingResults = false }
                    )
                } else {
                    InputScreen(
                        state = codingState,
                        onSelectMode = { codingViewModel.selectMode(it) },
                        onTextChanged = { codingViewModel.onTextChanged(it) },
                        onInsertRichTextPreset = { codingViewModel.onInsertRichTextPreset() },
                        onCustomProbChanged = { codingViewModel.onCustomProbabilitiesChanged(it) },
                        onCalculateClick = {
                            codingViewModel.calculate()
                            if (codingViewModel.uiState.value.errorMessage == null && codingViewModel.uiState.value.analysisResult != null) {
                                isShowingResults = true
                            }
                        },
                        onBackClick = { currentScreen = Screen.Home }
                    )
                }
            }

            is Screen.Lab2Compressor -> {
                Lab2Screen(
                    onBackClick = { currentScreen = Screen.Home }
                )
            }
        }
    }
}
