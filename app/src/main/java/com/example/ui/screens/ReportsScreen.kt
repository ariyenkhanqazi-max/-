package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CashSaleEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.AmountText
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LedgerCard
import com.example.ui.theme.LedgerTheme
import com.example.ui.theme.tabular
import com.example.ui.viewmodel.DailyReportRow
import com.example.ui.viewmodel.ReportRange
import com.example.ui.viewmodel.ReportsUiState
import com.example.util.Formatters
import kotlin.math.abs

@Composable
fun ReportsScreen(
    state: ReportsUiState,
    onRangeChange: (ReportRange) -> Unit,
    onEditCashSale: (CashSaleEntity) -> Unit,
    onDeleteCashSale: (CashSaleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.reportsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Date range chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.range == ReportRange.DAYS_7,
                        onClick = { onRangeChange(ReportRange.DAYS_7) },
                        label = { Text(strings.range7Days) },
                        modifier = Modifier.testTag("report_range_7_chip")
                    )
                    FilterChip(
                        selected = state.range == ReportRange.DAYS_30,
                        onClick = { onRangeChange(ReportRange.DAYS_30) },
                        label = { Text(strings.range30Days) },
                        modifier = Modifier.testTag("report_range_30_chip")
                    )
                    FilterChip(
                        selected = state.range == ReportRange.ALL,
                        onClick = { onRangeChange(ReportRange.ALL) },
                        label = { Text(strings.rangeAll) },
                        modifier = Modifier.testTag("report_range_all_chip")
                    )
                }
            }

            // Summary KPI Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportSummaryCard(
                        title = strings.totalSales,
                        amount = state.totalSales,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    ReportSummaryCard(
                        title = strings.totalCollection,
                        amount = state.totalCollection,
                        accent = ledger.paid,
                        modifier = Modifier.weight(1f)
                    )
                    ReportSummaryCard(
                        title = strings.netDueAdded,
                        amount = abs(state.netDueAdded),
                        accent = if (state.netDueAdded > 0.004) ledger.due else ledger.paid,
                        prefix = when {
                            state.netDueAdded > 0.004 -> "+"
                            state.netDueAdded < -0.004 -> "-"
                            else -> ""
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (state.rows.isEmpty()) {
                item {
                    LedgerCard(modifier = Modifier.fillMaxWidth()) {
                        EmptyStateView(
                            title = strings.noReportsTitle,
                            hint = strings.noReportsHint
                        )
                    }
                }
            } else {
                // Visual Bar Chart: Sales vs Collection (last up to 7 active days)
                item {
                    val chartRows = remember(state.rows) { state.rows.take(7).reversed() }
                    LedgerCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.dailyChartTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    LegendDot(color = MaterialTheme.colorScheme.primary, label = strings.chartLegendSale)
                                    LegendDot(color = ledger.paid, label = strings.chartLegendCollection)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            SalesCollectionBarChart(
                                rows = chartRows,
                                salesColor = MaterialTheme.colorScheme.primary,
                                collectionColor = ledger.paid,
                                gridColor = ledger.cardBorder
                            )
                        }
                    }
                }

                // Daily Breakdown List
                item {
                    Text(
                        text = strings.dailyListTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(state.rows, key = { it.dayKey }) { row ->
                    DailyReportCard(
                        row = row,
                        onEditCashSale = onEditCashSale,
                        onDeleteCashSale = onDeleteCashSale
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportSummaryCard(
    title: String,
    amount: Double,
    accent: Color,
    prefix: String = "",
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    LedgerCard(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = prefix + Formatters.formatCompactCurrency(amount, strings.language),
                style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SalesCollectionBarChart(
    rows: List<DailyReportRow>,
    salesColor: Color,
    collectionColor: Color,
    gridColor: Color
) {
    val strings = LocalStrings.current
    val maxVal = remember(rows) {
        rows.maxOfOrNull { maxOf(it.totalSale, it.collection) }?.coerceAtLeast(100.0) ?: 100.0
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val w = size.width
            val h = size.height
            // Horizontal guide lines
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                val y = h * (1f - frac)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (rows.isEmpty()) return@Canvas
            val groupWidth = w / rows.size
            val barWidth = (groupWidth * 0.28f).coerceAtMost(20.dp.toPx())
            val gap = 4.dp.toPx()

            rows.forEachIndexed { idx, row ->
                val centerX = groupWidth * idx + groupWidth / 2f
                val saleH = ((row.totalSale / maxVal) * h).toFloat().coerceAtLeast(if (row.totalSale > 0) 4.dp.toPx() else 0f)
                val colH = ((row.collection / maxVal) * h).toFloat().coerceAtLeast(if (row.collection > 0) 4.dp.toPx() else 0f)

                if (saleH > 0f) {
                    drawRoundRect(
                        color = salesColor,
                        topLeft = Offset(centerX - barWidth - gap / 2f, h - saleH),
                        size = Size(barWidth, saleH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
                if (colH > 0f) {
                    drawRoundRect(
                        color = collectionColor,
                        topLeft = Offset(centerX + gap / 2f, h - colH),
                        size = Size(barWidth, colH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            rows.forEach { row ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Formatters.formatDayMonth(row.dayStartMillis, strings.language),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyReportCard(
    row: DailyReportRow,
    onEditCashSale: (CashSaleEntity) -> Unit,
    onDeleteCashSale: (CashSaleEntity) -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    var expanded by remember { mutableStateOf(false) }

    LedgerCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = row.cashSales.isNotEmpty()) { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = Formatters.formatDateLabel(
                            row.dayStartMillis,
                            strings.language,
                            strings.todayLabel,
                            strings.yesterdayLabel
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = Formatters.formatShortDate(row.dayStartMillis, strings.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.totalSales,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AmountText(
                            amount = row.totalSale,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (row.cashSales.isNotEmpty()) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DayMetricPill(
                    label = strings.cashSale,
                    amount = row.cashSale,
                    color = ledger.cash,
                    bg = ledger.cashContainer.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                )
                DayMetricPill(
                    label = strings.creditSale,
                    amount = row.creditSale,
                    color = ledger.due,
                    bg = ledger.dueContainer.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                )
                DayMetricPill(
                    label = strings.todayCollection.replace("আজকের ", "").replace("Today's ", ""),
                    amount = row.collection,
                    color = ledger.paid,
                    bg = ledger.paidContainer.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                )
            }

            AnimatedVisibility(visible = expanded && row.cashSales.isNotEmpty()) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = ledger.cardBorder)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.cashSalesList,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    row.cashSales.forEach { sale ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sale.note.ifBlank { strings.cashSale },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = Formatters.formatTime(sale.timestamp, strings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AmountText(
                                amount = sale.amount,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ledger.cash
                            )
                            IconButton(onClick = { onEditCashSale(sale) }) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = strings.edit,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteCashSale(sale) }) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = ledger.due,
                                    modifier = Modifier.size(18.dp)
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
private fun DayMetricPill(
    label: String,
    amount: Double,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        AmountText(
            amount = amount,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
