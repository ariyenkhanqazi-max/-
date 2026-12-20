package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomerWithBalance
import com.example.i18n.LocalStrings
import com.example.ui.components.AmountText
import com.example.ui.components.BalanceStatusPill
import com.example.ui.components.CustomerAvatar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LedgerCard
import com.example.ui.theme.LedgerTheme
import com.example.ui.theme.tabular
import com.example.ui.viewmodel.CustomerFilter
import com.example.ui.viewmodel.CustomerSort
import com.example.util.ContactIntents
import com.example.util.Formatters
import kotlin.math.abs

@Composable
fun CustomersScreen(
    customers: List<CustomerWithBalance>,
    totalCount: Int,
    searchQuery: String,
    filter: CustomerFilter,
    sort: CustomerSort,
    shopName: String,
    onSearchChange: (String) -> Unit,
    onFilterChange: (CustomerFilter) -> Unit,
    onSortToggle: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onAddCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = strings.navCustomers,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = Formatters.localizeDigits(strings.customerCountLabel(totalCount), strings.language),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = onSortToggle,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ledger.cardBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("customer_sort_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.SwapVert,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (sort == CustomerSort.HIGHEST_DUE) strings.sortByDue else strings.sortByName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Instant Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = strings.cancel)
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = ledger.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == CustomerFilter.ALL,
                    onClick = { onFilterChange(CustomerFilter.ALL) },
                    label = { Text(strings.filterAll) },
                    modifier = Modifier.testTag("filter_all_chip")
                )
                FilterChip(
                    selected = filter == CustomerFilter.DUE,
                    onClick = { onFilterChange(CustomerFilter.DUE) },
                    label = { Text(strings.filterDue) },
                    modifier = Modifier.testTag("filter_due_chip")
                )
                FilterChip(
                    selected = filter == CustomerFilter.CLEARED,
                    onClick = { onFilterChange(CustomerFilter.CLEARED) },
                    label = { Text(strings.filterCleared) },
                    modifier = Modifier.testTag("filter_cleared_chip")
                )
            }

            Spacer(Modifier.height(6.dp))

            if (customers.isEmpty()) {
                EmptyStateView(
                    title = strings.noCustomersTitle,
                    hint = if (searchQuery.isNotBlank()) strings.noSearchResult else strings.noCustomersHint,
                    actionLabel = if (searchQuery.isBlank()) strings.addCustomer else null,
                    onAction = if (searchQuery.isBlank()) onAddCustomer else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(customers, key = { it.customer.id }) { item ->
                        CustomerListCard(
                            item = item,
                            onClick = { onOpenCustomer(item.customer.id) },
                            onCall = { ContactIntents.dialCustomer(context, item.customer.phone, strings) },
                            onSms = {
                                val msg = if (item.balance > 0.004) {
                                    strings.reminderMessage(
                                        item.customer.name,
                                        Formatters.formatCurrency(item.balance, strings.language),
                                        shopName
                                    )
                                } else {
                                    strings.reminderMessageCleared(item.customer.name, shopName)
                                }
                                ContactIntents.smsReminder(context, item.customer.phone, msg, strings)
                            },
                            onWhatsApp = {
                                val msg = if (item.balance > 0.004) {
                                    strings.reminderMessage(
                                        item.customer.name,
                                        Formatters.formatCurrency(item.balance, strings.language),
                                        shopName
                                    )
                                } else {
                                    strings.reminderMessageCleared(item.customer.name, shopName)
                                }
                                ContactIntents.whatsAppReminder(context, item.customer.phone, msg, strings)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerListCard(
    item: CustomerWithBalance,
    onClick: () -> Unit,
    onCall: () -> Unit,
    onSms: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    val hasPhone = item.customer.phone.isNotBlank()
    val balanceColor = when {
        item.balance > 0.004 -> ledger.due
        else -> ledger.paid
    }

    LedgerCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_card_${item.customer.id}")
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomerAvatar(
                    name = item.customer.name,
                    balance = item.balance,
                    size = 46.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.customer.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasPhone) {
                        Text(
                            text = Formatters.localizeDigits(item.customer.phone, strings.language),
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    } else if (item.customer.addressNote.isNotBlank()) {
                        Text(
                            text = item.customer.addressNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(
                        amount = abs(item.balance),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = balanceColor
                    )
                    Spacer(Modifier.height(3.dp))
                    BalanceStatusPill(balance = item.balance)
                }
            }

            if (hasPhone) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Formatters.formatDateLabel(
                            item.lastActivityAt,
                            strings.language,
                            strings.todayLabel,
                            strings.yesterdayLabel
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCall) {
                            Icon(
                                Icons.Outlined.Phone,
                                contentDescription = strings.callCustomer,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onSms) {
                            Icon(
                                Icons.Outlined.Sms,
                                contentDescription = strings.smsReminder,
                                tint = ledger.cash,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onWhatsApp) {
                            Icon(
                                Icons.Outlined.Chat,
                                contentDescription = strings.whatsappReminder,
                                tint = ledger.whatsapp,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}
