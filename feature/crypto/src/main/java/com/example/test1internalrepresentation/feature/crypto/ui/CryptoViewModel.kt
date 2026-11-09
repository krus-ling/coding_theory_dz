package com.example.test1internalrepresentation.feature.crypto.ui

import androidx.lifecycle.ViewModel
import com.example.test1internalrepresentation.feature.crypto.domain.AesAnalysisResult
import com.example.test1internalrepresentation.feature.crypto.domain.CryptoUseCase
import com.example.test1internalrepresentation.feature.crypto.domain.PrngAnalysisResult
import com.example.test1internalrepresentation.feature.crypto.domain.PrngType
import com.example.test1internalrepresentation.feature.crypto.domain.PrngUseCase
import com.example.test1internalrepresentation.feature.crypto.domain.RsaResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CryptoUiState(
    val selectedTab: Int = 0, // 0: ГПСЧ, 1: AES-128, 2: RSA
    // ГПСЧ
    val prngType: PrngType = PrngType.BBS,
    val prngSeed: Long = 1234567L,
    val prngResult: PrngAnalysisResult? = null,
    // AES-128
    val aesText: String = "TOP_SECRET_CODE",
    val aesKey: String = "CRYPTO_KEY_2026",
    val aesResult: AesAnalysisResult? = null,
    val selectedRoundStateIndex: Int = 0,
    // RSA
    val rsaText: String = "URFU",
    val rsaResult: RsaResult? = null
)

class CryptoViewModel(
    private val prngUseCase: PrngUseCase = PrngUseCase(),
    private val cryptoUseCase: CryptoUseCase = CryptoUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CryptoUiState())
    val uiState: StateFlow<CryptoUiState> = _uiState.asStateFlow()

    init {
        runPrng()
        runAes()
        runRsa()
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setPrngType(type: PrngType) {
        _uiState.update { it.copy(prngType = type) }
        runPrng()
    }

    fun setPrngSeed(seed: Long) {
        _uiState.update { it.copy(prngSeed = seed) }
        runPrng()
    }

    fun runPrng() {
        val s = _uiState.value
        val res = prngUseCase.analyze(s.prngType, s.prngSeed, byteCount = 512)
        _uiState.update { it.copy(prngResult = res) }
    }

    fun setAesText(text: String) {
        _uiState.update { it.copy(aesText = text) }
        runAes()
    }

    fun setAesKey(key: String) {
        _uiState.update { it.copy(aesKey = key) }
        runAes()
    }

    fun selectRoundState(idx: Int) {
        _uiState.update { it.copy(selectedRoundStateIndex = idx) }
    }

    fun runAes() {
        val s = _uiState.value
        val res = cryptoUseCase.analyzeAes(s.aesText, s.aesKey)
        _uiState.update { it.copy(aesResult = res) }
    }

    fun setRsaText(text: String) {
        _uiState.update { it.copy(rsaText = text) }
        runRsa()
    }

    fun runRsa() {
        val s = _uiState.value
        val res = cryptoUseCase.executeRsa(s.rsaText)
        _uiState.update { it.copy(rsaResult = res) }
    }
}
