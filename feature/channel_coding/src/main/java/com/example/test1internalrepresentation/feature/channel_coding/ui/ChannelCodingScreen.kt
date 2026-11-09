package com.example.test1internalrepresentation.feature.channel_coding.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Polymer
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.test1internalrepresentation.core.ui.util.UiFeedbackUtils
import com.example.test1internalrepresentation.feature.channel_coding.domain.CyclicCodeAnalysisResult
import com.example.test1internalrepresentation.feature.channel_coding.domain.GroupCodeAnalysisResult
import com.example.test1internalrepresentation.feature.channel_coding.domain.ReedSolomonResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelCodingScreen(
    onBackClick: () -> Unit,
    viewModel: ChannelCodingViewModel = viewModel()
) {
    BackHandler(onBack = onBackClick)
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Помехоустойчивое кодирование", fontWeight = FontWeight.Bold)
                        Text(
                            "Лабораторная работа №3 • Блочные, циклические и RS-коды",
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
                            0 -> state.groupCodeResult?.let { buildGroupCodeReport(it) } ?: ""
                            1 -> state.cyclicResult?.let { buildCyclicCodeReport(it) } ?: ""
                            else -> state.rsResult?.let { buildRsReport(it) } ?: ""
                        }
                        UiFeedbackUtils.copyToClipboard(
                            context = context,
                            text = report,
                            label = "channel_coding_report",
                            toastMessage = "Решение скопировано в буфер обмена"
                        )
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Скопировать решение")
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
                    text = { Text("1. Групповой (9,5)", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = state.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("2. Циклический", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = state.selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    text = { Text("3. Рид — Соломон", fontWeight = FontWeight.Bold) }
                )
            }

            when (state.selectedTab) {
                0 -> GroupCodeTabContent(state = state, viewModel = viewModel)
                1 -> CyclicCodeTabContent(state = state, viewModel = viewModel)
                2 -> ReedSolomonTabContent(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun GroupCodeTabContent(
    state: ChannelCodingUiState,
    viewModel: ChannelCodingViewModel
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
                    Text("Выбор варианта из методички", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Text("Вариант матрицы проверок P (Таблица 2.1, 1..18):", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..18).forEach { num ->
                            FilterChip(
                                selected = state.groupParityVariant == num,
                                onClick = { viewModel.setGroupParityVariant(num) },
                                label = { Text("Вар. $num") },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    Text("Вариант кодовой комбинации (Таблица 2.2, 0..9):", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (0..9).forEach { num ->
                            FilterChip(
                                selected = state.groupDataVariant == num,
                                onClick = { viewModel.setGroupDataVariant(num) },
                                label = { Text("Вар. $num") },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !state.isCombination2,
                            onClick = { viewModel.setCombination(false) },
                            label = { Text("Комбинация 1") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = state.isCombination2,
                            onClick = { viewModel.setCombination(true) },
                            label = { Text("Комбинация 2") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        state.groupCodeResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("1. Контрольные соотношения (c₁..c₄)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        res.parityFormulas.forEach { f ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = f,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        Text("Информационная часть a: ${res.infoBits.joinToString("")}₂", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("Правильный кодовый вектор C: ${res.correctCodeword.joinToString("")}₂", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (res.hasError) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (res.hasError) Icons.Default.Error else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (res.hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("2. Синдромное декодирование и исправление", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Text("Принятая комбинация R: ${res.receivedWord.joinToString("")}₂", fontFamily = FontFamily.Monospace)
                        Text("Синдром ошибки S = R · Hᵀ: ${res.syndrome.joinToString("")}₂", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)

                        if (res.hasError) {
                            if (res.errorBitIndex != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.errorContainer
                                ) {
                                    Text(
                                        text = "Обнаружена однократная ошибка в разряде №${res.errorBitIndex} (столбец совпал с синдромом)",
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Text(
                                    text = "Исправленный код: ${res.correctedWord?.joinToString("")}₂",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Text("Синдром S указывает на многократную нелокализуемую ошибку.", color = MaterialTheme.colorScheme.error)
                            }
                        } else {
                            Text("Ошибок не обнаружено. Кодовая комбинация верна.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (res.doubleErrorExamples.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("3. Примеры двухкратных ошибок с тем же синдромом", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "По требованию методички: демонстрация двух двухкратных ошибок, приводящих к точно такому же контрольному синдрому S = ${res.syndrome.joinToString("")}:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            res.doubleErrorExamples.forEach { (_, desc) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(desc, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CyclicCodeTabContent(
    state: ChannelCodingUiState,
    viewModel: ChannelCodingViewModel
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
                    Text("Выбор варианта циклического кода (Таблица 2.3)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (0..9).forEach { num ->
                            FilterChip(
                                selected = state.cyclicVariant == num,
                                onClick = { viewModel.setCyclicVariant(num) },
                                label = { Text("Вар. $num") },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }

        state.cyclicResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Polymer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Параметры циклического кода", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Text("Образующий многочлен K(x): ${res.generatorPoly.joinToString("")}₂", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("Информационная часть F(x): ${res.infoBits.joinToString("")}₂", fontFamily = FontFamily.Monospace)
                        Text("Остаток от деления R(x): ${res.remainderBits.joinToString("")}₂", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
                        Text("Сформированный код C(x): ${res.encodedCodeword.joinToString("")}₂", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                        HorizontalDivider()

                        Text("Принятая комбинация R_rec(x): ${res.receivedWord.joinToString("")}₂", fontFamily = FontFamily.Monospace)
                        Text("Синдром (остаток деления): ${res.syndromeBits.joinToString("")}₂", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)

                        if (res.hasError) {
                            Text(
                                "Обнаружена ошибка в позиции №${res.errorPosition ?: "не локализована"}",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                            res.correctedWord?.let {
                                Text("Исправленный код: ${it.joinToString("")}₂", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text("Синдром равен 0. Ошибок нет.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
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
                        Text("Пошаговое деление столбиком в GF(2)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = res.divisionStepsText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReedSolomonTabContent(
    state: ChannelCodingUiState,
    viewModel: ChannelCodingViewModel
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
                        Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Код Рида — Соломона GF(256)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = state.rsInputText,
                        onValueChange = { viewModel.setRsInputText(it) },
                        label = { Text("Исходное текстовое сообщение") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Количество вносимых искажений байт: ${state.rsErrorCount} (max t = 2)", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = state.rsErrorCount.toFloat(),
                        onValueChange = { viewModel.setRsErrorCount(it.toInt()) },
                        valueRange = 0f..4f,
                        steps = 3
                    )
                }
            }
        }

        state.rsResult?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (res.isSuccess) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (res.isSuccess) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (res.isSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (res.isSuccess) "Успешное исправление кодом Рида-Соломона!" else "Превышена исправляющая способность t",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text("Исходные байты: ${res.originalBytes.joinToString(" ") { "%02X".format(it) }}", fontFamily = FontFamily.Monospace)
                        Text("Проверочные байты ECC: ${res.eccBytes.joinToString(" ") { "%02X".format(it) }}", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
                        Text("Искаженное слово: ${res.corruptedCodeword.joinToString(" ") { "%02X".format(it) }}", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.error)
                        Text("Локализованные ошибки: ${res.detectedErrorPositions.joinToString(", ") { "индекс $it" }}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)

                        val restoredStr = res.correctedBytes.map { it.toChar() }.joinToString("")
                        Text("Восстановленный текст: \"$restoredStr\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

private fun buildGroupCodeReport(res: GroupCodeAnalysisResult): String {
    return """
        # Отчет по групповому коду (9, 5)
        Вариант: ${res.variantNumber}
        Контрольные соотношения:
        ${res.parityFormulas.joinToString("\n")}
        
        Информационная часть a: ${res.infoBits.joinToString("")}
        Правильное кодовое слово C: ${res.correctCodeword.joinToString("")}
        Принятое слово R: ${res.receivedWord.joinToString("")}
        Синдром S = R * H^T: ${res.syndrome.joinToString("")}
        Результат: ${if (res.hasError) "Ошибка в разряде №${res.errorBitIndex}" else "Ошибок нет"}
        Исправленный код: ${res.correctedWord?.joinToString("") ?: "Нет"}
        
        Примеры двухкратных ошибок с тем же синдромом:
        ${res.doubleErrorExamples.joinToString("\n") { it.second }}
    """.trimIndent()
}

private fun buildCyclicCodeReport(res: CyclicCodeAnalysisResult): String {
    return """
        # Отчет по циклическому коду
        Вариант: ${res.variantNumber}
        Образующий многочлен K(x): ${res.generatorPoly.joinToString("")}
        Информационный многочлен F(x): ${res.infoBits.joinToString("")}
        Остаток R(x): ${res.remainderBits.joinToString("")}
        Кодовое слово C(x): ${res.encodedCodeword.joinToString("")}
        Принятое слово: ${res.receivedWord.joinToString("")}
        Синдром: ${res.syndromeBits.joinToString("")}
        Результат: ${if (res.hasError) "Ошибка в позиции ${res.errorPosition}" else "Ошибок нет"}
    """.trimIndent()
}

private fun buildRsReport(res: ReedSolomonResult): String {
    return """
        # Отчет по коду Рида — Соломона GF(256)
        Исходные байты: ${res.originalBytes.joinToString(" ") { "%02X".format(it) }}
        ECC: ${res.eccBytes.joinToString(" ") { "%02X".format(it) }}
        Искаженные позиции: ${res.injectedErrorPositions.joinToString(", ")}
        Локализованные ошибки: ${res.detectedErrorPositions.joinToString(", ")}
        Статус: ${if (res.isSuccess) "Успешно исправлено" else "Сбой"}
    """.trimIndent()
}
