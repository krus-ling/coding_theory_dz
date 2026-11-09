package com.example.test1internalrepresentation.feature.barcodes.ui

import androidx.lifecycle.ViewModel
import com.example.test1internalrepresentation.feature.barcodes.domain.Barcode1DResult
import com.example.test1internalrepresentation.feature.barcodes.domain.BarcodesUseCase
import com.example.test1internalrepresentation.feature.barcodes.domain.QrEccLevel
import com.example.test1internalrepresentation.feature.barcodes.domain.QrStressTestResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BarcodesUiState(
    val selectedTab: Int = 0, // 0: QR-код со стресс-тестом, 1: Штрих-коды EAN-13 / Code 128
    // QR-код
    val qrText: String = "https://urfu.ru",
    val qrEccLevel: QrEccLevel = QrEccLevel.H,
    val noisePercentage: Double = 0.15, // 15%
    val scratchCorner: Boolean = false,
    val qrMatrix: Array<BooleanArray>? = null,
    val qrStressResult: QrStressTestResult? = null,
    // 1D Штрих-коды
    val barcode1dInput: String = "460123456789",
    val ean13Result: Barcode1DResult? = null,
    val code128Result: Barcode1DResult? = null
)

class BarcodesViewModel(
    private val useCase: BarcodesUseCase = BarcodesUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BarcodesUiState())
    val uiState: StateFlow<BarcodesUiState> = _uiState.asStateFlow()

    init {
        generateQr()
        generate1DBarcodes()
    }

    fun selectTab(idx: Int) {
        _uiState.update { it.copy(selectedTab = idx) }
    }

    fun setQrText(text: String) {
        _uiState.update { it.copy(qrText = text) }
        generateQr()
    }

    fun setEccLevel(level: QrEccLevel) {
        _uiState.update { it.copy(qrEccLevel = level) }
        generateQr()
    }

    fun setNoise(noise: Double) {
        _uiState.update { it.copy(noisePercentage = noise) }
        generateQr()
    }

    fun setScratchCorner(scratch: Boolean) {
        _uiState.update { it.copy(scratchCorner = scratch) }
        generateQr()
    }

    fun generateQr() {
        val s = _uiState.value
        val matrix = useCase.generateQrMatrix(s.qrText, s.qrEccLevel)
        val stressRes = useCase.stressTestQr(
            text = s.qrText,
            eccLevel = s.qrEccLevel,
            noisePercent = s.noisePercentage,
            scratchCorner = s.scratchCorner
        )
        _uiState.update { it.copy(qrMatrix = matrix, qrStressResult = stressRes) }
    }

    fun set1DBarcodeInput(input: String) {
        _uiState.update { it.copy(barcode1dInput = input) }
        generate1DBarcodes()
    }

    fun generate1DBarcodes() {
        val input = _uiState.value.barcode1dInput
        val ean = useCase.generateEan13(input)
        val c128 = useCase.generateCode128(input)
        _uiState.update { it.copy(ean13Result = ean, code128Result = c128) }
    }
}
