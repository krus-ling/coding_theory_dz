package com.example.test1internalrepresentation.feature.crypto.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.test1internalrepresentation.core.ui.util.UiFeedbackUtils
import com.example.test1internalrepresentation.feature.crypto.domain.AesAnalysisResult
import com.example.test1internalrepresentation.feature.crypto.domain.NistTestResult
import com.example.test1internalrepresentation.feature.crypto.domain.PrngAnalysisResult
import com.example.test1internalrepresentation.feature.crypto.domain.PrngType
import com.example.test1internalrepresentation.feature.crypto.domain.RsaResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoScreen(
    onBackClick: () -> Unit,
    viewModel: CryptoViewModel = viewModel()
) {
    BackHandler(onBack = onBackClick)
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ГПСЧ и Криптография", fontWeight = FontWeight.Bold)
                        Text(
                            "Лабораторная работа №4 • NIST тесты, AES-128 и RSA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val report = when (state.selectedTab) {
                            0 -> state.prngResult?.let { buildPrngReport(it) } ?: ""
                            1 -> state.aesResult?.let { buildAesReport(it) } ?: ""
                            else -> state.rsaResult?.let { buildRsaReport(it) } ?: ""
                        }
                        UiFeedbackUtils.copyToClipboard(
                            context = context,
                            text = report,
                            label = "crypto_report",
                            toastMessage = "Отчет скопирован в буфер обмена"
                        )
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Скопировать отчет")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = state.selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Tab(
                    selected = state.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = { Text("1. ГПСЧ и NIST", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = state.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("2. AES-128", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = state.selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    text = { Text("3. RSA", fontWeight = FontWeight.Bold) }
                )
            }

            when (state.selectedTab) {
                0 -> PrngTabContent(state = state, viewModel = viewModel)
                1 -> AesTabContent(state = state, viewModel = viewModel)
                2 -> RsaTabContent(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PrngTabContent(
    state: CryptoUiState,
    viewModel: CryptoViewModel
) {
    val s = state

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Casino, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Выбор генератора псевдослучайных чисел", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrngType.entries.forEach { type ->
                            FilterChip(
                                selected = s.prngType == type,
                                onClick = { viewModel.setPrngType(type) },
                                label = { Text(type.title) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = s.prngSeed.toString(),
                        onValueChange = { newVal ->
                            newVal.toLongOrNull()?.let { viewModel.setPrngSeed(it) }
                        },
                        label = { Text("Начальное зерно (Seed)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        s.prngResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2D-карта битового шума (32x32 модуля)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Визуальный тест случайности: отсутствие периодических паттернов свидетельствует о высоком качестве псевдослучайной последовательности.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .align(Alignment.CenterHorizontally)
                        ) {
                            val bits = res.generatedBits.take(1024)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cols = 32
                                val cellSize = size.width / cols
                                for (i in bits.indices) {
                                    val r = i / cols
                                    val c = i % cols
                                    val color = if (bits[i] == 1) Color.White else Color.Black
                                    drawRect(
                                        color = color,
                                        topLeft = Offset(c * cellSize, r * cellSize),
                                        size = Size(cellSize, cellSize)
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Энтропия Шеннона:")
                            Text("${"%.4f".format(res.shannonEntropy)} / 8.0000 бит/байт", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Автокорреляция (лаг d=1):")
                            Text("%.4f".format(res.autocorrelation), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text("Статистические тесты NIST SP 800-22", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item { NistTestCard(res.monobitTest) }
            item { NistTestCard(res.runsTest) }
            item { NistTestCard(res.chiSquareTest) }
        }
    }
}

@Composable
private fun NistTestCard(test: NistTestResult) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (test.passed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
        )
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (test.passed) Icons.Default.CheckCircle else Icons.Default.Error,
                contentDescription = null,
                tint = if (test.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(test.testName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(test.description, style = MaterialTheme.typography.bodySmall)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (test.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            ) {
                Text(
                    text = if (test.passed) "PASS" else "FAIL",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AesTabContent(
    state: CryptoUiState,
    viewModel: CryptoViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Симметричное шифрование AES-128", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = state.aesText,
                        onValueChange = { viewModel.setAesText(it) },
                        label = { Text("Открытый текст (16 байт)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.aesKey,
                        onValueChange = { viewModel.setAesKey(it) },
                        label = { Text("Секретный ключ (16 байт / 128 бит)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        state.aesResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Итоговый шифротекст (HEX):", style = MaterialTheme.typography.labelMedium)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(res.ciphertextHex, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.primary)
                        }

                        HorizontalDivider()

                        Text("Выбор раунда для просмотра State Matrix 4x4:", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            res.roundStates.forEachIndexed { idx, st ->
                                FilterChip(
                                    selected = state.selectedRoundStateIndex == idx,
                                    onClick = { viewModel.selectRoundState(idx) },
                                    label = { Text("Раунд ${st.roundNumber}") },
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        val curSt = res.roundStates.getOrNull(state.selectedRoundStateIndex) ?: res.roundStates.first()
                        Text(curSt.description, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                        // Отрисовка матрицы 4x4
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            curSt.stateMatrix.forEach { row ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    row.forEach { byteVal ->
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                                        ) {
                                            Text(
                                                text = "%02X".format(byteVal),
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timeline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Лавинный эффект (Avalanche Effect)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Число изменившихся бит шифротекста по раундам при изменении всего 1 бита открытого текста (цель: ~64 бита / 50% к финалу):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        res.avalancheBitFlipsPerRound.forEachIndexed { rnd, diffs ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Р$rnd: $diffs бит", modifier = Modifier.width(80.dp), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                LinearProgressIndicator(
                                    progress = { (diffs.toFloat() / 128f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RsaTabContent(
    state: CryptoUiState,
    viewModel: CryptoViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Асимметричное шифрование RSA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = state.rsaText,
                        onValueChange = { viewModel.setRsaText(it) },
                        label = { Text("Сообщение для шифрования") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        state.rsaResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ключевые параметры RSA:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("• Простые числа: p = ${res.p}, q = ${res.q}", fontFamily = FontFamily.Monospace)
                                Text("• Модуль n = p * q = ${res.n}", fontFamily = FontFamily.Monospace)
                                Text("• Функция Эйлера φ(n) = (p-1)(q-1) = ${res.phi}", fontFamily = FontFamily.Monospace)
                                Text("• Открытая экспонента e = ${res.e} (Открытый ключ: {e, n})", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("• Закрытая экспонента d = ${res.d} (Закрытый ключ: {d, n})", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                        }

                        HorizontalDivider()

                        Text("Шифротекст C = M^e mod n:", style = MaterialTheme.typography.labelMedium)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = res.encryptedNumbers.joinToString(", "),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text("Расшифрованный текст M = C^d mod n:", style = MaterialTheme.typography.labelMedium)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "\"${res.decryptedText}\"",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildPrngReport(res: PrngAnalysisResult): String {
    return """
        # Отчет по тестированию ГПСЧ (${res.generatorType.title})
        Сгенерировано бит: ${res.bitCount} (${res.generatedBytes.size} байт)
        Энтропия Шеннона: ${"%.4f".format(res.shannonEntropy)} / 8.0000 бит/байт
        Автокорреляция (лаг d=1): ${"%.4f".format(res.autocorrelation)}
        
        Результаты тестов NIST SP 800-22:
        1. ${res.monobitTest.testName}: ${if (res.monobitTest.passed) "PASS" else "FAIL"} (P-value = ${"%.4f".format(res.monobitTest.pValue)})
        2. ${res.runsTest.testName}: ${if (res.runsTest.passed) "PASS" else "FAIL"} (P-value = ${"%.4f".format(res.runsTest.pValue)})
        3. ${res.chiSquareTest.testName}: ${if (res.chiSquareTest.passed) "PASS" else "FAIL"} (χ² = ${"%.2f".format(res.chiSquareTest.statisticValue)})
    """.trimIndent()
}

private fun buildAesReport(res: AesAnalysisResult): String {
    return """
        # Отчет по блочному шифрованию AES-128
        Открытый текст: "${res.plaintext}"
        Секретный ключ (HEX): ${res.keyHex}
        Шифротекст (HEX): ${res.ciphertextHex}
        
        Анализ лавинного эффекта (биты по раундам):
        ${res.avalancheBitFlipsPerRound.mapIndexed { r, d -> "Раунд $r: $d бит" }.joinToString("\n")}
    """.trimIndent()
}

private fun buildRsaReport(res: RsaResult): String {
    return """
        # Отчет по асимметричному шифрованию RSA
        Параметры: p = ${res.p}, q = ${res.q}, n = ${res.n}, φ(n) = ${res.phi}
        Открытый ключ: {e = ${res.e}, n = ${res.n}}
        Закрытый ключ: {d = ${res.d}, n = ${res.n}}
        
        Шифротекст: ${res.encryptedNumbers.joinToString(", ")}
        Расшифрованный текст: "${res.decryptedText}"
    """.trimIndent()
}
