package com.example.test1internalrepresentation.feature.coding.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.test1internalrepresentation.core.domain.util.formatDecimal
import com.example.test1internalrepresentation.core.ui.util.UiFeedbackUtils
import com.example.test1internalrepresentation.feature.coding.domain.CodingAnalysis
import com.example.test1internalrepresentation.feature.coding.ui.components.ComparisonCardsSection
import com.example.test1internalrepresentation.feature.coding.ui.components.EntropyOverviewCard
import com.example.test1internalrepresentation.feature.coding.ui.components.MetricsExplanationCard
import com.example.test1internalrepresentation.feature.coding.ui.components.ReportConclusionCard
import com.example.test1internalrepresentation.feature.coding.ui.components.TableHeader
import com.example.test1internalrepresentation.feature.coding.ui.components.TableRow

enum class TableSortOption(val title: String) {
    PROBABILITY_DESC("По вероятности ↓"),
    SYMBOL_ASC("По символу A-Z"),
    HUFFMAN_LEN_ASC("По длине кода ↑")
}

private data class TableRowData(
    val symbol: String,
    val probability: Double,
    val sfCode: String,
    val hufCode: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    analysis: CodingAnalysis,
    onBackClick: () -> Unit
) {
    BackHandler(onBack = onBackClick)
    val context = LocalContext.current
    var isExplanationExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf(TableSortOption.PROBABILITY_DESC) }

    val hufMap = remember(analysis) {
        analysis.huffman.codes.associateBy { it.symbol }
    }

    val allRows = remember(analysis, hufMap) {
        analysis.shannonFano.codes.map { sfItem ->
            val huf = hufMap[sfItem.symbol]?.code ?: ""
            TableRowData(
                symbol = sfItem.symbol,
                probability = sfItem.probability,
                sfCode = sfItem.code,
                hufCode = huf
            )
        }
    }

    val filteredRows = remember(allRows, searchQuery, sortOption) {
        val filtered = if (searchQuery.isBlank()) {
            allRows
        } else {
            val q = searchQuery.trim().lowercase()
            allRows.filter {
                it.symbol.lowercase().contains(q) ||
                        it.sfCode.contains(q) ||
                        it.hufCode.contains(q)
            }
        }

        when (sortOption) {
            TableSortOption.PROBABILITY_DESC -> filtered.sortedByDescending { it.probability }
            TableSortOption.SYMBOL_ASC -> filtered.sortedBy { it.symbol }
            TableSortOption.HUFFMAN_LEN_ASC -> filtered.sortedBy { it.hufCode.length }
        }
    }

    fun buildFullReport(): String {
        val sb = StringBuilder()
        sb.appendLine("# Отчет по кодированию информации (Хаффман и Шеннон-Фано)")
        sb.appendLine("Энтропия источника H: ${analysis.entropy.formatDecimal(3)} бит/симв.")
        sb.appendLine("Максимальная энтропия H_max: ${analysis.maxEntropy.formatDecimal(3)} бит/симв.")
        sb.appendLine()
        sb.appendLine("## Метод Хаффмана")
        sb.appendLine("- Средняя длина L_ср: ${analysis.huffman.averageLength.formatDecimal(3)} бит/симв.")
        sb.appendLine("- Коэффициент сжатия K_сс: ${analysis.huffman.compressionRatio.formatDecimal(3)}")
        sb.appendLine("- Относительная эффективность K_оэ: ${analysis.huffman.relativeEfficiency.formatDecimal(3)}")
        sb.appendLine()
        sb.appendLine("## Метод Шеннона — Фано")
        sb.appendLine("- Средняя длина L_ср: ${analysis.shannonFano.averageLength.formatDecimal(3)} бит/симв.")
        sb.appendLine("- Коэффициент сжатия K_сс: ${analysis.shannonFano.compressionRatio.formatDecimal(3)}")
        sb.appendLine("- Относительная эффективность K_оэ: ${analysis.shannonFano.relativeEfficiency.formatDecimal(3)}")
        sb.appendLine()
        sb.appendLine("## Таблица кодовых слов")
        sb.appendLine("| Символ | P(a) | Шеннон-Фано | Хаффман |")
        sb.appendLine("|---|---|---|---|")
        allRows.forEach { row ->
            sb.appendLine("| ${row.symbol} | ${row.probability.formatDecimal(3)} | ${row.sfCode} | ${row.hufCode} |")
        }
        return sb.toString()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Результаты кодирования",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        UiFeedbackUtils.copyToClipboard(
                            context = context,
                            text = buildFullReport(),
                            label = "coding_report",
                            toastMessage = "Полный отчет скопирован в буфер обмена"
                        )
                    }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Скопировать отчет",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    IconButton(onClick = { isExplanationExpanded = !isExplanationExpanded }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Справка по формулам",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EntropyOverviewCard(analysis = analysis)
            }

            item {
                MetricsExplanationCard(
                    isExpanded = isExplanationExpanded,
                    onToggleExpand = { isExplanationExpanded = !isExplanationExpanded }
                )
            }

            item {
                Text(
                    text = "Сравнение алгоритмов сжатия",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                ComparisonCardsSection(analysis = analysis)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Таблица кодовых слов (${filteredRows.size} из ${allRows.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Поиск по символу или двоичному коду...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Очистить поиск",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TableSortOption.entries.forEach { option ->
                            val isSelected = sortOption == option
                            FilterChip(
                                selected = isSelected,
                                onClick = { sortOption = option },
                                label = {
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            }

            item {
                TableHeader()
            }

            itemsIndexed(
                items = filteredRows,
                key = { index, item -> "${item.symbol}_$index" }
            ) { index, item ->
                TableRow(
                    index = index,
                    symbol = item.symbol,
                    prob = item.probability.formatDecimal(3),
                    sfCode = item.sfCode,
                    hufCode = item.hufCode
                )
            }

            item {
                ReportConclusionCard()
            }
        }
    }
}
