package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CashSaleEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.AmountText
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LedgerCard
import com.example.ui.theme.LedgerTheme
import com.example.ui.theme.tabular
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.RecentEntry
import com.example.util.Formatters

@Composable
fun HomeScreen(
    shopName: String,
    summary: DashboardSummary,
    onToggleLanguage: () -> Unit,
    onQuickCashSale: () -> Unit,
    onQuickCredit: () -> Unit,
    onQuickPayment: () -> Unit,
    onQuickAddCustomer: () -> Unit,
    onViewAllCustomers: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onEditTransaction: (TransactionEntity, String) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onEditCashSale: (CashSaleEntity) -> Unit,
    onDeleteCashSale: (CashSaleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    var showSalesBreakdown by remember { mutableStateOf(true) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Shop Name & Quick Language Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shopName.ifBlank { strings.defaultShopName },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.offlineBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ledger.cardBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_language_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Translate,
                                contentDescription = strings.languageLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (strings.language == AppLanguage.BN) "EN" else "বাংলা",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Hero Card: Shop's Total Outstanding Due
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ledger.heroGradientStart, ledger.heroGradientEnd)
                            )
                        )
                        .clickable { onViewAllCustomers() }
                        .padding(20.dp)
                        .testTag("hero_total_due_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.totalOutstandingDue,
                                style = MaterialTheme.typography.titleSmall,
                                color = ledger.onHeroMuted
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = strings.dueCustomersCount(
                                        summary.dueCustomerCount
                                    ).let { raw ->
                                        if (strings.language == AppLanguage.BN) {
                                            Formatters.toBengaliDigits(raw)
                                        } else raw
                                    },
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = ledger.onHero,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        AmountText(
                            amount = summary.totalOutstandingDue,
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = ledger.onHero
                        )

                        if (summary.totalAdvance > 0.004) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${strings.totalAdvance}: ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ledger.onHeroMuted
                                )
                                AmountText(
                                    amount = summary.totalAdvance,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ledger.onHero
                                )
                            }
                        }
                    }
                }
            }

            // Today's Total Sales (with Cash vs Credit Breakdown)
            item {
                LedgerCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.todayTotalSale,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                AmountText(
                                    amount = summary.todayTotalSale,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { showSalesBreakdown = !showSalesBreakdown },
                                modifier = Modifier.testTag("toggle_sales_breakdown_button")
                            ) {
                                Icon(
                                    imageVector = if (showSalesBreakdown) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (showSalesBreakdown) strings.hideBreakdown else strings.showBreakdown,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showSalesBreakdown,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(Modifier.height(12.dp))
                                // Visual split bar comparing Cash vs Credit sale
                                val total = summary.todayTotalSale
                                val cashRatio = if (total > 0.0) (summary.todayCashSale / total).toFloat() else 0.5f
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    if (total > 0.0) {
                                        if (cashRatio > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(cashRatio.coerceAtLeast(0.02f))
                                                    .fillMaxSize()
                                                    .background(ledger.cash)
                                            )
                                        }
                                        val creditRatio = (1f - cashRatio)
                                        if (creditRatio > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(creditRatio.coerceAtLeast(0.02f))
                                                    .fillMaxSize()
                                                    .background(ledger.due)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BreakdownMetricTile(
                                        label = strings.cashSale,
                                        amount = summary.todayCashSale,
                                        accentColor = ledger.cash,
                                        containerColor = ledger.cashContainer,
                                        onClick = onQuickCashSale,
                                        modifier = Modifier.weight(1f)
                                    )
                                    BreakdownMetricTile(
                                        label = strings.creditSale,
                                        amount = summary.todayCreditSale,
                                        accentColor = ledger.due,
                                        containerColor = ledger.dueContainer,
                                        onClick = onQuickCredit,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Today's Total Collection Card
            item {
                LedgerCard(
                    containerColor = ledger.paidContainer.copy(alpha = 0.55f),
                    onClick = onQuickPayment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_collection_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ledger.paid.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    tint = ledger.paid,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.todayCollection,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ledger.onPaidContainer
                                )
                                AmountText(
                                    amount = summary.todayCollection,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ledger.paid
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ledger.paid
                        ) {
                            Text(
                                text = "+ ${strings.paidShort}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Column {
                    Text(
                        text = strings.quickActions,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionButton(
                            label = strings.addCashSale,
                            icon = Icons.Rounded.PointOfSale,
                            color = ledger.cash,
                            containerColor = ledger.cashContainer,
                            onClick = onQuickCashSale,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_cash_sale_button")
                        )
                        QuickActionButton(
                            label = strings.addCredit,
                            icon = Icons.Rounded.ArrowUpward,
                            color = ledger.due,
                            containerColor = ledger.dueContainer,
                            onClick = onQuickCredit,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_credit_button")
                        )
                        QuickActionButton(
                            label = strings.addPayment,
                            icon = Icons.Rounded.ArrowDownward,
                            color = ledger.paid,
                            containerColor = ledger.paidContainer,
                            onClick = onQuickPayment,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_payment_button")
                        )
                        QuickActionButton(
                            label = strings.addCustomer,
                            icon = Icons.Outlined.PersonAdd,
                            color = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            onClick = onQuickAddCustomer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_customer_button")
                        )
                    }
                }
            }

            // Recent Entries Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.recentEntries,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onViewAllCustomers,
                        modifier = Modifier.testTag("view_all_customers_button")
                    ) {
                        Text(strings.viewAll)
                    }
                }
            }

            if (summary.recentEntries.isEmpty()) {
                item {
                    LedgerCard(modifier = Modifier.fillMaxWidth()) {
                        EmptyStateView(
                            title = strings.noEntriesToday,
                            hint = strings.noEntriesTodayHint,
                            actionLabel = strings.addCashSale,
                            onAction = onQuickCashSale
                        )
                    }
                }
            } else {
                items(summary.recentEntries, key = { it.id }) { entry ->
                    RecentEntryRow(
                        entry = entry,
                        onOpenCustomer = onOpenCustomer,
                        onEditTransaction = onEditTransaction,
                        onDeleteTransaction = onDeleteTransaction,
                        onEditCashSale = onEditCashSale,
                        onDeleteCashSale = onDeleteCashSale
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakdownMetricTile(
    label: String,
    amount: Double,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor.copy(alpha = 0.65f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(4.dp))
            AmountText(
                amount = amount,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, LedgerTheme.colors.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentEntryRow(
    entry: RecentEntry,
    onOpenCustomer: (Long) -> Unit,
    onEditTransaction: (TransactionEntity, String) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onEditCashSale: (CashSaleEntity) -> Unit,
    onDeleteCashSale: (CashSaleEntity) -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val (title, subtitleNote, icon, accent, bg) = when (entry) {
        is RecentEntry.CustomerTx -> {
            val isCredit = entry.transaction.txType == TransactionType.CREDIT
            EntryVisual(
                title = entry.customerName,
                subtitle = entry.note.ifBlank { if (isCredit) strings.creditType else strings.paymentType },
                icon = if (isCredit) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                accent = if (isCredit) ledger.due else ledger.paid,
                bg = if (isCredit) ledger.dueContainer else ledger.paidContainer
            )
        }
        is RecentEntry.CashSale -> EntryVisual(
            title = strings.noCustomerCashLabel,
            subtitle = entry.note.ifBlank { strings.cashSale },
            icon = Icons.Rounded.Storefront,
            accent = ledger.cash,
            bg = ledger.cashContainer
        )
    }

    LedgerCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            when (entry) {
                is RecentEntry.CustomerTx -> onOpenCustomer(entry.transaction.customerId)
                is RecentEntry.CashSale -> onEditCashSale(entry.cashSale)
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$subtitleNote • ${
                        Formatters.formatDateTime(
                            entry.timestamp,
                            strings.language,
                            strings.todayLabel,
                            strings.yesterdayLabel
                        )
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            AmountText(
                amount = entry.amount,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = strings.edit,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(strings.edit) },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            when (entry) {
                                is RecentEntry.CustomerTx -> onEditTransaction(entry.transaction, entry.customerName)
                                is RecentEntry.CashSale -> onEditCashSale(entry.cashSale)
                            }
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.delete, color = ledger.due) },
                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ledger.due) },
                        onClick = {
                            menuExpanded = false
                            when (entry) {
                                is RecentEntry.CustomerTx -> onDeleteTransaction(entry.transaction)
                                is RecentEntry.CashSale -> onDeleteCashSale(entry.cashSale)
                            }
                        }
                    )
                }
            }
        }
    }
}

private data class EntryVisual(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val bg: Color
)
