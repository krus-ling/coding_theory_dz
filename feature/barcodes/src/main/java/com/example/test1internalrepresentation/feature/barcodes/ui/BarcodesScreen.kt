package com.example.test1internalrepresentation.feature.barcodes.ui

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import com.example.test1internalrepresentation.feature.barcodes.domain.Barcode1DResult
import com.example.test1internalrepresentation.feature.barcodes.domain.QrEccLevel
import com.example.test1internalrepresentation.feature.barcodes.domain.QrStressTestResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodesScreen(
    onBackClick: () -> Unit,
    viewModel: BarcodesViewModel = viewModel()
) {
    BackHandler(onBack = onBackClick)
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("QR и штрих-коды", fontWeight = FontWeight.Bold)
                        Text(
                            "Лабораторная работа №4 • Помехозащищенность Рида-Соломона",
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
                        val report = if (state.selectedTab == 0) {
                            state.qrStressResult?.let { buildQrReport(it) } ?: ""
                        } else {
                            build1DReport(state.ean13Result, state.code128Result)
                        }
                        UiFeedbackUtils.copyToClipboard(
                            context = context,
                            text = report,
                            label = "barcodes_report",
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
                    text = { Text("1. QR-код и стресс-тест RS", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = state.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("2. Штрих-коды (EAN-13 / C128)", fontWeight = FontWeight.Bold) }
                )
            }

            when (state.selectedTab) {
                0 -> QrTabContent(state = state, viewModel = viewModel)
                1 -> Barcode1DTabContent(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun QrTabContent(
    state: BarcodesUiState,
    viewModel: BarcodesViewModel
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
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Генератор QR-кода с кодами Рида-Соломона", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = state.qrText,
                        onValueChange = { viewModel.setQrText(it) },
                        label = { Text("Текст или URL для кодирования") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Уровень коррекции ошибок (ECC Level):", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QrEccLevel.entries.forEach { level ->
                            FilterChip(
                                selected = state.qrEccLevel == level,
                                onClick = { viewModel.setEccLevel(level) },
                                label = { Text(level.title) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    HorizontalDivider()

                    Text("Симулятор помех и повреждений:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Импульсный шум (Salt & Pepper): ${(state.noisePercentage * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = state.noisePercentage.toFloat(),
                        onValueChange = { viewModel.setNoise(it.toDouble()) },
                        valueRange = 0f..0.40f,
                        steps = 8
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.scratchCorner,
                            onCheckedChange = { viewModel.setScratchCorner(it) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Стереть правый нижний угол (физический обрыв)")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Отрисованный QR-код с наложенными повреждениями", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                    state.qrMatrix?.let { mat ->
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .padding(8.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val s = mat.size
                                val cellSize = size.width / s
                                for (r in 0 until s) {
                                    for (c in 0 until s) {
                                        val isBlack = mat[r][c]
                                        drawRect(
                                            color = if (isBlack) Color.Black else Color.White,
                                            topLeft = Offset(c * cellSize, r * cellSize),
                                            size = Size(cellSize, cellSize)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        state.qrStressResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (res.isRecoveredSuccessfully) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (res.isRecoveredSuccessfully) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (res.isRecoveredSuccessfully) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (res.isRecoveredSuccessfully) "Рид — Соломон успешно восстановил данные!"
                                else "Превышен порог коррекции ошибок!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text("Повреждено модулей: ${res.damagedModules} из ${res.totalModules} (${"%.1f".format(res.damagePercentage)}%)")
                        Text("Теоретический предел уровня ${res.eccLevel.name}: до ${res.eccLevel.recoveryCapacity} повреждений")
                        Text("Восстановленный текст: \"${res.decodedText}\"", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun Barcode1DTabContent(
    state: BarcodesUiState,
    viewModel: BarcodesViewModel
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
                        Icon(Icons.Default.ViewWeek, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Линейные штрих-коды EAN-13 и Code 128", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = state.barcode1dInput,
                        onValueChange = { viewModel.set1DBarcodeInput(it) },
                        label = { Text("Входные данные (12 цифр для EAN-13 или текст для Code 128)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        state.ean13Result?.let { res ->
            item {
                Barcode1DCard(res)
            }
        }

        state.code128Result?.let { res ->
            item {
                Barcode1DCard(res)
            }
        }
    }
}

@Composable
private fun Barcode1DCard(res: Barcode1DResult) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Штрих-код ${res.barcodeType}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Итоговый код: ${res.formattedCode} (Контрольная сумма: ${res.checksum})", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(vertical = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = res.bitPattern.size
                    val barWidth = size.width / count
                    for (i in 0 until count) {
                        if (res.bitPattern[i] == 1) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(i * barWidth, 0f),
                                size = Size(barWidth, size.height)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildQrReport(res: QrStressTestResult): String {
    return """
        # Отчет по тестированию помехоустойчивости QR-кода
        Текст: "${res.originalText}"
        Уровень коррекции: ${res.eccLevel.title}
        Повреждено модулей: ${res.damagedModules} / ${res.totalModules} (${"%.1f".format(res.damagePercentage)}%)
        Предел коррекции: ${res.eccLevel.recoveryCapacity}
        Статус восстановления: ${if (res.isRecoveredSuccessfully) "Успешно восстановлен кодом Рида-Соломона" else "Сбой декодирования"}
        Декодированный текст: "${res.decodedText}"
    """.trimIndent()
}

private fun build1DReport(ean: Barcode1DResult?, c128: Barcode1DResult?): String {
    return """
        # Отчет по генерации штрих-кодов
        EAN-13: ${ean?.formattedCode} (Контрольная цифра: ${ean?.checksum})
        Code 128: ${c128?.formattedCode} (Контрольный символ: ${c128?.checksum})
    """.trimIndent()
}
