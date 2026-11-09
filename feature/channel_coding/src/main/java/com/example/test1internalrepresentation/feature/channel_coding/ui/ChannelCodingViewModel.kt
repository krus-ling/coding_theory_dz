package com.example.test1internalrepresentation.feature.channel_coding.ui

import androidx.lifecycle.ViewModel
import com.example.test1internalrepresentation.feature.channel_coding.data.ChannelCodingVariantsRepository
import com.example.test1internalrepresentation.feature.channel_coding.domain.CyclicCodeAnalysisResult
import com.example.test1internalrepresentation.feature.channel_coding.domain.CyclicCodeUseCase
import com.example.test1internalrepresentation.feature.channel_coding.domain.GroupCodeAnalysisResult
import com.example.test1internalrepresentation.feature.channel_coding.domain.GroupCodeUseCase
import com.example.test1internalrepresentation.feature.channel_coding.domain.ReedSolomonResult
import com.example.test1internalrepresentation.feature.channel_coding.domain.ReedSolomonUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ChannelCodingUiState(
    val selectedTab: Int = 0, // 0: Групповой (9,5), 1: Циклический, 2: Рид-Соломон
    // Параметры группового кода (9,5)
    val groupParityVariant: Int = 1, // 1..18
    val groupDataVariant: Int = 0, // 0..9
    val isCombination2: Boolean = false,
    val groupCodeResult: GroupCodeAnalysisResult? = null,
    // Параметры циклического кода
    val cyclicVariant: Int = 0, // 0..9
    val cyclicResult: CyclicCodeAnalysisResult? = null,
    // Параметры Рида-Соломона
    val rsInputText: String = "URFU_MATH",
    val rsEccCount: Int = 4, // 2 ошибки
    val rsErrorCount: Int = 2,
    val rsResult: ReedSolomonResult? = null
)

class ChannelCodingViewModel(
    private val groupCodeUseCase: GroupCodeUseCase = GroupCodeUseCase(),
    private val cyclicCodeUseCase: CyclicCodeUseCase = CyclicCodeUseCase(),
    private val reedSolomonUseCase: ReedSolomonUseCase = ReedSolomonUseCase(),
    val repository: ChannelCodingVariantsRepository = ChannelCodingVariantsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChannelCodingUiState())
    val uiState: StateFlow<ChannelCodingUiState> = _uiState.asStateFlow()

    init {
        calculateGroupCode()
        calculateCyclicCode()
        calculateReedSolomon()
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setGroupParityVariant(num: Int) {
        _uiState.update { it.copy(groupParityVariant = num) }
        calculateGroupCode()
    }

    fun setGroupDataVariant(num: Int) {
        _uiState.update { it.copy(groupDataVariant = num) }
        calculateGroupCode()
    }

    fun setCombination(isSecond: Boolean) {
        _uiState.update { it.copy(isCombination2 = isSecond) }
        calculateGroupCode()
    }

    fun calculateGroupCode() {
        val s = _uiState.value
        val res = groupCodeUseCase.execute(
            parityVariantNum = s.groupParityVariant,
            dataVariantNum = s.groupDataVariant,
            isCombination2 = s.isCombination2
        )
        _uiState.update { it.copy(groupCodeResult = res) }
    }

    fun setCyclicVariant(num: Int) {
        _uiState.update { it.copy(cyclicVariant = num) }
        calculateCyclicCode()
    }

    fun calculateCyclicCode() {
        val s = _uiState.value
        val res = cyclicCodeUseCase.execute(variantNumber = s.cyclicVariant)
        _uiState.update { it.copy(cyclicResult = res) }
    }

    fun setRsInputText(text: String) {
        _uiState.update { it.copy(rsInputText = text) }
        calculateReedSolomon()
    }

    fun setRsErrorCount(count: Int) {
        _uiState.update { it.copy(rsErrorCount = count) }
        calculateReedSolomon()
    }

    fun calculateReedSolomon() {
        val s = _uiState.value
        val bytes = s.rsInputText.map { it.code and 0xFF }.ifEmpty { listOf(65, 66, 67, 68) }
        val ecc = s.rsEccCount
        val errorIndices = (0 until s.rsErrorCount).map { it % (bytes.size + ecc) }
        val res = reedSolomonUseCase.executeDemo(
            inputBytes = bytes,
            eccCount = ecc,
            errorIndicesToInject = errorIndices
        )
        _uiState.update { it.copy(rsResult = res) }
    }
}
