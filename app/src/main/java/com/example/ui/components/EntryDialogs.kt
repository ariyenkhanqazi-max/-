package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CashSaleEntity
import com.example.data.CustomerEntity
import com.example.data.CustomerWithBalance
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.LocalStrings
import com.example.ui.theme.LedgerTheme
import com.example.ui.theme.tabular
import com.example.util.Formatters
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormSheet(
    existing: CustomerEntity?,
    onSave: (name: String, phone: String, addressNote: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var addressNote by remember { mutableStateOf(existing?.addressNote.orEmpty()) }
    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = if (existing == null) strings.newCustomerTitle else strings.editCustomerTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (nameError) nameError = false
                },
                label = { Text(strings.nameLabel) },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text(strings.nameRequired) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_name_input")
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    if (phoneError) phoneError = false
                },
                label = { Text(strings.phoneLabel) },
                placeholder = { Text(strings.phoneHint) },
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                isError = phoneError,
                supportingText = if (phoneError) {
                    { Text(strings.phoneFormatError) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_phone_input")
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = addressNote,
                onValueChange = { addressNote = it },
                label = { Text(strings.noteAddressLabel) },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_note_input")
            )
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("customer_cancel_button")
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val validName = trimmedName.isNotEmpty()
                        val validPhone = Formatters.isValidBdPhone(phone)
                        nameError = !validName
                        phoneError = !validPhone
                        if (validName && validPhone) {
                            onSave(trimmedName, phone.trim(), addressNote.trim())
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("customer_save_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormSheet(
    customerName: String,
    initialType: TransactionType,
    existing: TransactionEntity?,
    onSave: (type: TransactionType, amount: Double, note: String, timestamp: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember { mutableStateOf(existing?.txType ?: initialType) }
    var amountText by remember { mutableStateOf(existing?.let { Formatters.formatAmountInput(it.amount) }.orEmpty()) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var timestamp by remember { mutableLongStateOf(existing?.timestamp ?: System.currentTimeMillis()) }
    var amountError by remember { mutableStateOf(false) }

    val accentColor = if (selectedType == TransactionType.CREDIT) ledger.due else ledger.paid
    val quickAmounts = listOf(100, 200, 500, 1000, 2000)
    val quickNotes = if (selectedType == TransactionType.CREDIT) {
        strings.quickNotesCredit
    } else {
        strings.quickNotesPayment
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = when {
                    existing != null && selectedType == TransactionType.CREDIT -> strings.editCreditTitle
                    existing != null && selectedType == TransactionType.PAYMENT -> strings.editPaymentTitle
                    selectedType == TransactionType.CREDIT -> strings.addCreditTitle
                    else -> strings.addPaymentTitle
                },
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor
            )
            Text(
                text = customerName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            // Type toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TypeSelectButton(
                    label = strings.gaveCreditBtn,
                    selected = selectedType == TransactionType.CREDIT,
                    color = ledger.due,
                    containerColor = ledger.dueContainer,
                    icon = Icons.Rounded.ArrowUpward,
                    onClick = { selectedType = TransactionType.CREDIT },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tx_type_credit_button")
                )
                TypeSelectButton(
                    label = strings.receivedPaymentBtn,
                    selected = selectedType == TransactionType.PAYMENT,
                    color = ledger.paid,
                    containerColor = ledger.paidContainer,
                    icon = Icons.Rounded.ArrowDownward,
                    onClick = { selectedType = TransactionType.PAYMENT },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tx_type_payment_button")
                )
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountText = filtered
                        if (amountError) amountError = false
                    }
                },
                label = { Text(strings.amountLabel) },
                prefix = {
                    Text(
                        "৳ ",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                },
                textStyle = MaterialTheme.typography.headlineSmall.tabular().copy(fontWeight = FontWeight.Bold),
                isError = amountError,
                supportingText = if (amountError) {
                    { Text(strings.amountRequired) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                quickAmounts.forEach { preset ->
                    FilterChip(
                        selected = amountText == preset.toString(),
                        onClick = {
                            amountText = preset.toString()
                            amountError = false
                        },
                        label = {
                            Text(
                                text = "৳${Formatters.formatInt(preset, strings.language)}",
                                style = MaterialTheme.typography.labelMedium.tabular()
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.noteLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_note_input")
            )

            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                quickNotes.forEach { preset ->
                    FilterChip(
                        selected = note == preset,
                        onClick = { note = preset },
                        label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            DatePickerRow(
                timestamp = timestamp,
                label = strings.dateLabel,
                onPick = {
                    pickDate(context, timestamp) { picked -> timestamp = picked }
                }
            )

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        val parsed = amountText.toDoubleOrNull()
                        if (parsed == null || parsed <= 0.0) {
                            amountError = true
                        } else {
                            onSave(selectedType, parsed, note.trim(), timestamp)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("tx_save_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CashSaleFormSheet(
    existing: CashSaleEntity?,
    onSave: (amount: Double, note: String, timestamp: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var amountText by remember { mutableStateOf(existing?.let { Formatters.formatAmountInput(it.amount) }.orEmpty()) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var timestamp by remember { mutableLongStateOf(existing?.timestamp ?: System.currentTimeMillis()) }
    var amountError by remember { mutableStateOf(false) }

    val quickAmounts = listOf(100, 250, 500, 1000, 2500, 5000)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ledger.cashContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = ledger.cash,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (existing == null) strings.addCashSaleTitle else strings.editCashSaleTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountText = filtered
                        if (amountError) amountError = false
                    }
                },
                label = { Text(strings.amountLabel) },
                prefix = {
                    Text(
                        "৳ ",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ledger.cash
                    )
                },
                textStyle = MaterialTheme.typography.headlineSmall.tabular().copy(fontWeight = FontWeight.Bold),
                isError = amountError,
                supportingText = if (amountError) {
                    { Text(strings.amountRequired) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_amount_input")
            )

            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                quickAmounts.forEach { preset ->
                    FilterChip(
                        selected = amountText == preset.toString(),
                        onClick = {
                            amountText = preset.toString()
                            amountError = false
                        },
                        label = {
                            Text(
                                text = "৳${Formatters.formatInt(preset, strings.language)}",
                                style = MaterialTheme.typography.labelMedium.tabular()
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.noteLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_note_input")
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                strings.quickNotesCash.forEach { preset ->
                    FilterChip(
                        selected = note == preset,
                        onClick = { note = preset },
                        label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            DatePickerRow(
                timestamp = timestamp,
                label = strings.dateLabel,
                onPick = { pickDate(context, timestamp) { timestamp = it } }
            )

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        val parsed = amountText.toDoubleOrNull()
                        if (parsed == null || parsed <= 0.0) {
                            amountError = true
                        } else {
                            onSave(parsed, note.trim(), timestamp)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ledger.cash,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("cash_save_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerPickerSheet(
    customers: List<CustomerWithBalance>,
    onPick: (CustomerWithBalance) -> Unit,
    onAddNewCustomer: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(customers, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) customers
        else customers.filter {
            it.customer.name.lowercase().contains(q) || it.customer.phone.contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.selectCustomerTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(
                    onClick = {
                        onDismiss()
                        onAddNewCustomer()
                    },
                    modifier = Modifier.testTag("picker_add_customer_button")
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.addCustomer)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = strings.noCustomersTitle,
                    hint = strings.noCustomersHint,
                    actionLabel = strings.addCustomer,
                    onAction = {
                        onDismiss()
                        onAddNewCustomer()
                    },
                    showIllustration = false
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    items(filtered, key = { it.customer.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPick(item)
                                    onDismiss()
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomerAvatar(name = item.customer.name, balance = item.balance, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.customer.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (item.customer.phone.isNotBlank()) {
                                    Text(
                                        text = Formatters.localizeDigits(item.customer.phone, strings.language),
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            AmountText(
                                amount = kotlin.math.abs(item.balance),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (item.balance > 0.004) LedgerTheme.colors.due else LedgerTheme.colors.paid
                            )
                        }
                        HorizontalDivider(color = LedgerTheme.colors.cardBorder)
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeSelectButton(
    label: String,
    selected: Boolean,
    color: Color,
    containerColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) containerColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, color) else null
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DatePickerRow(
    timestamp: Long,
    label: String,
    onPick: () -> Unit
) {
    val strings = LocalStrings.current
    Surface(
        onClick = onPick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("date_picker_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.CalendarToday,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = Formatters.formatDateLabel(timestamp, strings.language, strings.todayLabel, strings.yesterdayLabel),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun pickDate(context: android.content.Context, currentMillis: Long, onPicked: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = currentMillis }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val updated = Calendar.getInstance().apply {
                timeInMillis = currentMillis
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
            }
            onPicked(updated.timeInMillis)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}
