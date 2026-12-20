package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomerEntity
import com.example.data.CustomerWithBalance
import com.example.data.LedgerTransactionWithBalance
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.LocalStrings
import com.example.ui.components.AmountText
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LedgerCard
import com.example.ui.theme.LedgerTheme
import com.example.ui.theme.tabular
import com.example.util.ContactIntents
import com.example.util.Formatters
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    detail: CustomerWithBalance,
    transactions: List<LedgerTransactionWithBalance>,
    shopName: String,
    onBack: () -> Unit,
    onEditCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onAddCredit: () -> Unit,
    onAddPayment: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit
) {
    BackHandler { onBack() }

    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    val context = LocalContext.current
    var headerMenuExpanded by remember { mutableStateOf(false) }

    val isDue = detail.balance > 0.004
    val isAdvance = detail.balance < -0.004
    val balanceColor = if (isDue) ledger.due else ledger.paid
    val balanceBg = if (isDue) ledger.dueContainer else ledger.paidContainer
    val balanceTitle = when {
        isDue -> strings.currentDueLabel
        isAdvance -> strings.currentAdvanceLabel
        else -> strings.allClearedLabel
    }

    val reminderText = if (isDue) {
        strings.reminderMessage(
            detail.customer.name,
            Formatters.formatCurrency(detail.balance, strings.language),
            shopName
        )
    } else {
        strings.reminderMessageCleared(detail.customer.name, shopName)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = detail.customer.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (detail.customer.phone.isNotBlank()) {
                            Text(
                                text = Formatters.localizeDigits(detail.customer.phone, strings.language),
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { headerMenuExpanded = true },
                            modifier = Modifier.testTag("detail_more_button")
                        ) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = strings.editCustomer)
                        }
                        DropdownMenu(
                            expanded = headerMenuExpanded,
                            onDismissRequest = { headerMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.editCustomer) },
                                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                                onClick = {
                                    headerMenuExpanded = false
                                    onEditCustomer(detail.customer)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.deleteCustomer, color = ledger.due) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ledger.due)
                                },
                                onClick = {
                                    headerMenuExpanded = false
                                    onDeleteCustomer(detail.customer)
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, ledger.cardBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onAddCredit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ledger.due,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("detail_add_credit_button")
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.gaveCreditBtn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Button(
                            onClick = onAddPayment,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ledger.paid,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("detail_add_payment_button")
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.receivedPaymentBtn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Balance Summary Header Card
                item {
                    LedgerCard(
                        containerColor = balanceBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = balanceTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = balanceColor
                            )
                            Spacer(Modifier.height(4.dp))
                            AmountText(
                                amount = abs(detail.balance),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                color = balanceColor
                            )
                            if (detail.customer.addressNote.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = detail.customer.addressNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(
                                            text = strings.totalCreditLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        AmountText(
                                            amount = detail.totalCredit,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ledger.due
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(
                                            text = strings.totalPaidLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        AmountText(
                                            amount = detail.totalPaid,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ledger.paid
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Direct Call / SMS / WhatsApp Reminder Buttons
                if (detail.customer.phone.isNotBlank()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ContactShortcutButton(
                                label = strings.callCustomer,
                                icon = Icons.Outlined.Phone,
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = { ContactIntents.dialCustomer(context, detail.customer.phone, strings) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_call_button")
                            )
                            ContactShortcutButton(
                                label = strings.smsReminder,
                                icon = Icons.Outlined.Sms,
                                tint = ledger.cash,
                                onClick = { ContactIntents.smsReminder(context, detail.customer.phone, reminderText, strings) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_sms_button")
                            )
                            ContactShortcutButton(
                                label = strings.whatsappReminder,
                                icon = Icons.Outlined.Chat,
                                tint = ledger.whatsapp,
                                onClick = { ContactIntents.whatsAppReminder(context, detail.customer.phone, reminderText, strings) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_whatsapp_button")
                            )
                        }
                    }
                }

                // Ledger History Title
                item {
                    Text(
                        text = strings.transactionHistory,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (transactions.isEmpty()) {
                    item {
                        LedgerCard(modifier = Modifier.fillMaxWidth()) {
                            EmptyStateView(
                                title = strings.noTransactionsTitle,
                                hint = strings.noTransactionsHint,
                                showIllustration = false
                            )
                        }
                    }
                } else {
                    items(transactions, key = { it.transaction.id }) { row ->
                        TransactionLedgerRow(
                            row = row,
                            onEdit = { onEditTransaction(row.transaction) },
                            onDelete = { onDeleteTransaction(row.transaction) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactShortcutButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, LedgerTheme.colors.cardBorder),
        modifier = modifier.height(50.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TransactionLedgerRow(
    row: LedgerTransactionWithBalance,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    val tx = row.transaction
    val isCredit = tx.txType == TransactionType.CREDIT
    val accent = if (isCredit) ledger.due else ledger.paid
    val bg = if (isCredit) ledger.dueContainer else ledger.paidContainer
    var menuExpanded by remember { mutableStateOf(false) }

    LedgerCard(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = if (isCredit) strings.creditType else strings.paymentType,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.note.ifBlank { if (isCredit) strings.creditType else strings.paymentType },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = Formatters.formatDateTime(
                        tx.timestamp,
                        strings.language,
                        strings.todayLabel,
                        strings.yesterdayLabel
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${strings.runningBalance}: ${
                        Formatters.formatCurrency(abs(row.runningBalance), strings.language)
                    } (${
                        when {
                            row.runningBalance > 0.004 -> strings.statusDue
                            row.runningBalance < -0.004 -> strings.statusAdvance
                            else -> strings.statusCleared
                        }
                    })",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = if (row.runningBalance > 0.004) ledger.due else ledger.paid
                )
            }
            Spacer(Modifier.width(6.dp))
            AmountText(
                amount = tx.amount,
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
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.delete, color = ledger.due) },
                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ledger.due) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
