package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CashSaleEntity
import com.example.data.CustomerEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.components.CashSaleFormSheet
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.CustomerFormSheet
import com.example.ui.components.CustomerPickerSheet
import com.example.ui.components.TransactionFormSheet
import com.example.ui.screens.CustomerDetailScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BakiKhataTheme
import com.example.ui.theme.LedgerTheme
import com.example.ui.viewmodel.CustomerSort
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NavTab
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val strings = remember(settings.language) { stringsFor(settings.language) }

            BakiKhataTheme(themeMode = settings.themeMode) {
                CompositionLocalProvider(LocalStrings provides strings) {
                    BakiKhataApp(viewModel = viewModel)
                }
            }
        }
    }
}

private data class TxSheetState(
    val customerId: Long,
    val customerName: String,
    val initialType: TransactionType,
    val existing: TransactionEntity? = null
)

private sealed class DeleteTarget {
    data class Customer(val entity: CustomerEntity) : DeleteTarget()
    data class Transaction(val entity: TransactionEntity) : DeleteTarget()
    data class CashSale(val entity: CashSaleEntity) : DeleteTarget()
    data object ClearAll : DeleteTarget()
    data class RestoreJson(val uri: Uri) : DeleteTarget()
    data class ImportCsv(val uri: Uri) : DeleteTarget()
}

@Composable
private fun BakiKhataApp(viewModel: MainViewModel) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomersWithBalance.collectAsStateWithLifecycle()
    val filteredCustomers by viewModel.filteredCustomers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val customerFilter by viewModel.customerFilter.collectAsStateWithLifecycle()
    val customerSort by viewModel.customerSort.collectAsStateWithLifecycle()
    val activeDetail by viewModel.activeCustomerDetail.collectAsStateWithLifecycle()
    val activeDetailTransactions by viewModel.activeCustomerTransactions.collectAsStateWithLifecycle()
    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Modal sheets & dialogs state
    var fabExpanded by remember { mutableStateOf(false) }
    var showCustomerForm by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showPickerForType by remember { mutableStateOf<TransactionType?>(null) }
    var txSheetState by remember { mutableStateOf<TxSheetState?>(null) }
    var showCashSaleForm by remember { mutableStateOf(false) }
    var editingCashSale by remember { mutableStateOf<CashSaleEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }

    // SAF Launchers for JSON & CSV Backup / Restore (zero storage permissions)
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportJsonBackup(uri)
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) deleteTarget = DeleteTarget.RestoreJson(uri)
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.exportCsvBackup(uri)
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) deleteTarget = DeleteTarget.ImportCsv(uri)
    }

    val dateStamp = remember {
        SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
    }

    // Customer Detail Sub-Screen
    val detailSnapshot = activeDetail
    if (detailSnapshot != null) {
        CustomerDetailScreen(
            detail = detailSnapshot,
            transactions = activeDetailTransactions,
            shopName = settings.shopName,
            onBack = { viewModel.closeCustomerDetail() },
            onEditCustomer = { cust ->
                editingCustomer = cust
                showCustomerForm = true
            },
            onDeleteCustomer = { cust -> deleteTarget = DeleteTarget.Customer(cust) },
            onAddCredit = {
                txSheetState = TxSheetState(
                    customerId = detailSnapshot.customer.id,
                    customerName = detailSnapshot.customer.name,
                    initialType = TransactionType.CREDIT
                )
            },
            onAddPayment = {
                txSheetState = TxSheetState(
                    customerId = detailSnapshot.customer.id,
                    customerName = detailSnapshot.customer.name,
                    initialType = TransactionType.PAYMENT
                )
            },
            onEditTransaction = { tx ->
                txSheetState = TxSheetState(
                    customerId = detailSnapshot.customer.id,
                    customerName = detailSnapshot.customer.name,
                    initialType = tx.txType,
                    existing = tx
                )
            },
            onDeleteTransaction = { tx -> deleteTarget = DeleteTarget.Transaction(tx) }
        )
    } else {
        // Main Tabbed Shell (Adaptive: NavigationRail on wide screens, NavigationBar on phones)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp
            val navItems = listOf(
                NavItem(NavTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
                NavItem(NavTab.CUSTOMERS, strings.navCustomers, Icons.Rounded.People, Icons.Outlined.People),
                NavItem(NavTab.REPORTS, strings.navReports, Icons.Rounded.Assessment, Icons.Outlined.Assessment),
                NavItem(NavTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Spacer(Modifier.weight(1f))
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    fabExpanded = false
                                    viewModel.selectTab(item.tab)
                                },
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.statusBars,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            fabExpanded = false
                                            viewModel.selectTab(item.tab)
                                        },
                                        icon = {
                                            Icon(
                                                if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                item.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        if (selectedTab != NavTab.SETTINGS) {
                            ExpandableLedgerFab(
                                expanded = fabExpanded,
                                onToggle = { fabExpanded = !fabExpanded },
                                onNewCredit = {
                                    fabExpanded = false
                                    showPickerForType = TransactionType.CREDIT
                                },
                                onNewCashSale = {
                                    fabExpanded = false
                                    editingCashSale = null
                                    showCashSaleForm = true
                                },
                                onNewCustomer = {
                                    fabExpanded = false
                                    editingCustomer = null
                                    showCustomerForm = true
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content"
                        ) { tab ->
                            when (tab) {
                                NavTab.HOME -> HomeScreen(
                                    shopName = settings.shopName,
                                    summary = dashboardSummary,
                                    onToggleLanguage = {
                                        val next = if (settings.language == AppLanguage.BN) {
                                            AppLanguage.EN
                                        } else {
                                            AppLanguage.BN
                                        }
                                        viewModel.setLanguage(next)
                                    },
                                    onQuickCashSale = {
                                        editingCashSale = null
                                        showCashSaleForm = true
                                    },
                                    onQuickCredit = { showPickerForType = TransactionType.CREDIT },
                                    onQuickPayment = { showPickerForType = TransactionType.PAYMENT },
                                    onQuickAddCustomer = {
                                        editingCustomer = null
                                        showCustomerForm = true
                                    },
                                    onViewAllCustomers = { viewModel.selectTab(NavTab.CUSTOMERS) },
                                    onOpenCustomer = { id -> viewModel.openCustomerDetail(id) },
                                    onEditTransaction = { tx, name ->
                                        txSheetState = TxSheetState(
                                            customerId = tx.customerId,
                                            customerName = name,
                                            initialType = tx.txType,
                                            existing = tx
                                        )
                                    },
                                    onDeleteTransaction = { tx -> deleteTarget = DeleteTarget.Transaction(tx) },
                                    onEditCashSale = { sale ->
                                        editingCashSale = sale
                                        showCashSaleForm = true
                                    },
                                    onDeleteCashSale = { sale -> deleteTarget = DeleteTarget.CashSale(sale) }
                                )

                                NavTab.CUSTOMERS -> CustomersScreen(
                                    customers = filteredCustomers,
                                    totalCount = allCustomers.size,
                                    searchQuery = searchQuery,
                                    filter = customerFilter,
                                    sort = customerSort,
                                    shopName = settings.shopName,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onFilterChange = viewModel::setCustomerFilter,
                                    onSortToggle = {
                                        val next = if (customerSort == CustomerSort.HIGHEST_DUE) {
                                            CustomerSort.NAME
                                        } else {
                                            CustomerSort.HIGHEST_DUE
                                        }
                                        viewModel.setCustomerSort(next)
                                    },
                                    onOpenCustomer = { id -> viewModel.openCustomerDetail(id) },
                                    onAddCustomer = {
                                        editingCustomer = null
                                        showCustomerForm = true
                                    }
                                )

                                NavTab.REPORTS -> ReportsScreen(
                                    state = reportsState,
                                    onRangeChange = viewModel::setReportRange,
                                    onEditCashSale = { sale ->
                                        editingCashSale = sale
                                        showCashSaleForm = true
                                    },
                                    onDeleteCashSale = { sale -> deleteTarget = DeleteTarget.CashSale(sale) }
                                )

                                NavTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    onSaveShopProfile = viewModel::saveShopProfile,
                                    onLanguageChange = viewModel::setLanguage,
                                    onThemeChange = viewModel::setThemeMode,
                                    onExportJson = { exportJsonLauncher.launch("baki_khata_backup_$dateStamp.json") },
                                    onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                                    onExportCsv = { exportCsvLauncher.launch("baki_khata_backup_$dateStamp.csv") },
                                    onImportCsv = { importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/*", "*/*")) },
                                    onLoadSampleData = viewModel::loadSampleData,
                                    onClearAllData = { deleteTarget = DeleteTarget.ClearAll }
                                )
                            }
                        }

                        // Subtle scrim when FAB menu is expanded
                        if (fabExpanded) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .clickable { fabExpanded = false }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Sheets & Dialogs (shared cleanly across screens)
    if (showCustomerForm) {
        CustomerFormSheet(
            existing = editingCustomer,
            onSave = { name, phone, address ->
                val isNew = editingCustomer == null
                viewModel.saveCustomer(editingCustomer, name, phone, address) { savedId ->
                    if (isNew && showPickerForType == null && activeDetail == null) {
                        viewModel.openCustomerDetail(savedId)
                    }
                }
            },
            onDismiss = {
                showCustomerForm = false
                editingCustomer = null
            }
        )
    }

    showPickerForType?.let { type ->
        CustomerPickerSheet(
            customers = allCustomers,
            onPick = { picked ->
                txSheetState = TxSheetState(
                    customerId = picked.customer.id,
                    customerName = picked.customer.name,
                    initialType = type
                )
            },
            onAddNewCustomer = {
                editingCustomer = null
                showCustomerForm = true
            },
            onDismiss = { showPickerForType = null }
        )
    }

    txSheetState?.let { state ->
        TransactionFormSheet(
            customerName = state.customerName,
            initialType = state.initialType,
            existing = state.existing,
            onSave = { type, amount, note, timestamp ->
                viewModel.saveTransaction(
                    existing = state.existing,
                    customerId = state.customerId,
                    type = type,
                    amount = amount,
                    note = note,
                    timestamp = timestamp
                )
            },
            onDismiss = { txSheetState = null }
        )
    }

    if (showCashSaleForm) {
        CashSaleFormSheet(
            existing = editingCashSale,
            onSave = { amount, note, timestamp ->
                viewModel.saveCashSale(editingCashSale, amount, note, timestamp)
            },
            onDismiss = {
                showCashSaleForm = false
                editingCashSale = null
            }
        )
    }

    deleteTarget?.let { target ->
        val (message, confirmLabel, onConfirm) = when (target) {
            is DeleteTarget.Customer -> Triple(
                strings.confirmDeleteCustomerMsg(target.entity.name),
                strings.delete
            ) { viewModel.deleteCustomer(target.entity.id) }
            is DeleteTarget.Transaction -> Triple(
                strings.confirmDeleteTxnMsg,
                strings.delete
            ) { viewModel.deleteTransaction(target.entity.id) }
            is DeleteTarget.CashSale -> Triple(
                strings.confirmDeleteCashSaleMsg,
                strings.delete
            ) { viewModel.deleteCashSale(target.entity.id) }
            DeleteTarget.ClearAll -> Triple(
                strings.confirmClearAllMsg,
                strings.delete
            ) { viewModel.clearAllData() }
            is DeleteTarget.RestoreJson -> Triple(
                strings.confirmRestoreMsg,
                strings.save
            ) { viewModel.restoreJsonBackup(target.uri) }
            is DeleteTarget.ImportCsv -> Triple(
                strings.confirmRestoreMsg,
                strings.save
            ) { viewModel.importCsvBackup(target.uri) }
        }
        ConfirmDeleteDialog(
            title = if (target is DeleteTarget.RestoreJson || target is DeleteTarget.ImportCsv) {
                strings.backupSection
            } else {
                strings.confirmDeleteTitle
            },
            message = message,
            confirmText = confirmLabel,
            onConfirm = onConfirm,
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun ExpandableLedgerFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onNewCredit: () -> Unit,
    onNewCashSale: () -> Unit,
    onNewCustomer: () -> Unit
) {
    val strings = LocalStrings.current
    val ledger = LedgerTheme.colors

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInVertically { it / 2 } + scaleIn(),
            exit = fadeOut() + slideOutVertically { it / 2 } + scaleOut()
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FabMenuItem(
                    label = strings.fabNewCustomer,
                    icon = Icons.Outlined.PersonAdd,
                    color = MaterialTheme.colorScheme.primary,
                    container = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onNewCustomer,
                    tag = "fab_new_customer"
                )
                FabMenuItem(
                    label = strings.fabNewCashSale,
                    icon = Icons.Rounded.PointOfSale,
                    color = ledger.cash,
                    container = ledger.cashContainer,
                    onClick = onNewCashSale,
                    tag = "fab_new_cash_sale"
                )
                FabMenuItem(
                    label = strings.fabNewCredit,
                    icon = Icons.Rounded.ArrowUpward,
                    color = ledger.due,
                    container = ledger.dueContainer,
                    onClick = onNewCredit,
                    tag = "fab_new_credit"
                )
            }
        }

        FloatingActionButton(
            onClick = onToggle,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.testTag("main_fab")
        ) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.Add,
                contentDescription = strings.fabMenuDesc,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun FabMenuItem(
    label: String,
    icon: ImageVector,
    color: Color,
    container: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        SmallFloatingActionButton(
            onClick = onClick,
            containerColor = container,
            contentColor = color,
            modifier = Modifier.testTag(tag)
        ) {
            Icon(icon, contentDescription = label)
        }
    }
}

private data class NavItem(
    val tab: NavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
