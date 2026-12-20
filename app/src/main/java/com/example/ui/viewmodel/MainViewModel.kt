package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppSettings
import com.example.data.BackupManager
import com.example.data.CashSaleEntity
import com.example.data.CustomerEntity
import com.example.data.CustomerWithBalance
import com.example.data.LedgerRepository
import com.example.data.LedgerTransactionWithBalance
import com.example.data.PreferencesManager
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.ui.theme.ThemeMode
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CustomerFilter { ALL, DUE, CLEARED }
enum class CustomerSort { HIGHEST_DUE, NAME }
enum class ReportRange(val days: Int?) { DAYS_7(7), DAYS_30(30), ALL(null) }
enum class NavTab { HOME, CUSTOMERS, REPORTS, SETTINGS }

sealed class RecentEntry {
    abstract val id: String
    abstract val timestamp: Long
    abstract val amount: Double
    abstract val note: String

    data class CustomerTx(
        val transaction: TransactionEntity,
        val customerName: String
    ) : RecentEntry() {
        override val id: String get() = "tx_${transaction.id}"
        override val timestamp: Long get() = transaction.timestamp
        override val amount: Double get() = transaction.amount
        override val note: String get() = transaction.note
    }

    data class CashSale(
        val cashSale: CashSaleEntity
    ) : RecentEntry() {
        override val id: String get() = "cash_${cashSale.id}"
        override val timestamp: Long get() = cashSale.timestamp
        override val amount: Double get() = cashSale.amount
        override val note: String get() = cashSale.note
    }
}

data class DashboardSummary(
    val totalOutstandingDue: Double = 0.0,
    val totalAdvance: Double = 0.0,
    val dueCustomerCount: Int = 0,
    val totalCustomerCount: Int = 0,
    val todayCashSale: Double = 0.0,
    val todayCreditSale: Double = 0.0,
    val todayTotalSale: Double = 0.0,
    val todayCollection: Double = 0.0,
    val recentEntries: List<RecentEntry> = emptyList()
)

data class DailyReportRow(
    val dayKey: String,
    val dayStartMillis: Long,
    val cashSale: Double,
    val creditSale: Double,
    val collection: Double,
    val cashSales: List<CashSaleEntity>,
    val creditCount: Int,
    val paymentCount: Int
) {
    val totalSale: Double get() = cashSale + creditSale
    val netDueAdded: Double get() = creditSale - collection
}

data class ReportsUiState(
    val range: ReportRange = ReportRange.DAYS_7,
    val rows: List<DailyReportRow> = emptyList(),
    val totalCashSale: Double = 0.0,
    val totalCreditSale: Double = 0.0,
    val totalSales: Double = 0.0,
    val totalCollection: Double = 0.0,
    val netDueAdded: Double = 0.0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = LedgerRepository(db)
    val prefs = PreferencesManager(application)

    val settings: StateFlow<AppSettings> = prefs.settings

    private val _selectedTab = MutableStateFlow(NavTab.HOME)
    val selectedTab: StateFlow<NavTab> = _selectedTab.asStateFlow()

    private val _selectedCustomerId = MutableStateFlow<Long?>(null)
    val selectedCustomerId: StateFlow<Long?> = _selectedCustomerId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _customerFilter = MutableStateFlow(CustomerFilter.ALL)
    val customerFilter: StateFlow<CustomerFilter> = _customerFilter.asStateFlow()

    private val _customerSort = MutableStateFlow(CustomerSort.HIGHEST_DUE)
    val customerSort: StateFlow<CustomerSort> = _customerSort.asStateFlow()

    private val _reportRange = MutableStateFlow(ReportRange.DAYS_7)
    val reportRange: StateFlow<ReportRange> = _reportRange.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val allCustomersWithBalance: StateFlow<List<CustomerWithBalance>> = combine(
        repository.customers,
        repository.transactions
    ) { customers, transactions ->
        val txByCustomer = transactions.groupBy { it.customerId }
        customers.map { customer ->
            val list = txByCustomer[customer.id].orEmpty()
            val totalCredit = list.filter { it.txType == TransactionType.CREDIT }.sumOf { it.amount }
            val totalPaid = list.filter { it.txType == TransactionType.PAYMENT }.sumOf { it.amount }
            val lastActivity = list.maxOfOrNull { it.timestamp } ?: customer.createdAt
            CustomerWithBalance(
                customer = customer,
                totalCredit = totalCredit,
                totalPaid = totalPaid,
                balance = totalCredit - totalPaid,
                lastActivityAt = lastActivity,
                transactionCount = list.size
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredCustomers: StateFlow<List<CustomerWithBalance>> = combine(
        allCustomersWithBalance,
        _searchQuery,
        _customerFilter,
        _customerSort
    ) { list, query, filter, sort ->
        val q = query.trim().lowercase()
        val digitsOnly = Formatters.cleanPhoneDigits(q)
        val filtered = list.filter { item ->
            val matchesFilter = when (filter) {
                CustomerFilter.ALL -> true
                CustomerFilter.DUE -> item.balance > 0.004
                CustomerFilter.CLEARED -> item.balance <= 0.004
            }
            val matchesQuery = if (q.isEmpty()) {
                true
            } else {
                item.customer.name.lowercase().contains(q) ||
                    item.customer.phone.lowercase().contains(q) ||
                    (digitsOnly.isNotEmpty() && Formatters.cleanPhoneDigits(item.customer.phone).contains(digitsOnly)) ||
                    item.customer.addressNote.lowercase().contains(q)
            }
            matchesFilter && matchesQuery
        }
        when (sort) {
            CustomerSort.HIGHEST_DUE -> filtered.sortedWith(
                compareByDescending<CustomerWithBalance> { it.balance }
                    .thenByDescending { it.lastActivityAt }
            )
            CustomerSort.NAME -> filtered.sortedBy { it.customer.name.lowercase() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        allCustomersWithBalance,
        repository.transactions,
        repository.cashSales
    ) { customers, transactions, cashSales ->
        val todayStart = Formatters.startOfDayMillis(System.currentTimeMillis())
        val customerMap = customers.associateBy({ it.customer.id }, { it.customer.name })

        val totalDue = customers.filter { it.balance > 0.004 }.sumOf { it.balance }
        val totalAdvance = customers.filter { it.balance < -0.004 }.sumOf { -it.balance }
        val dueCount = customers.count { it.balance > 0.004 }

        val todayCash = cashSales.filter { it.timestamp >= todayStart }.sumOf { it.amount }
        val todayCredit = transactions.filter {
            it.timestamp >= todayStart && it.txType == TransactionType.CREDIT
        }.sumOf { it.amount }
        val todayCollection = transactions.filter {
            it.timestamp >= todayStart && it.txType == TransactionType.PAYMENT
        }.sumOf { it.amount }

        val recent = buildList<RecentEntry> {
            transactions.take(20).forEach { tx ->
                add(RecentEntry.CustomerTx(tx, customerMap[tx.customerId] ?: "—"))
            }
            cashSales.take(20).forEach { cs ->
                add(RecentEntry.CashSale(cs))
            }
        }.sortedByDescending { it.timestamp }.take(15)

        DashboardSummary(
            totalOutstandingDue = totalDue,
            totalAdvance = totalAdvance,
            dueCustomerCount = dueCount,
            totalCustomerCount = customers.size,
            todayCashSale = todayCash,
            todayCreditSale = todayCredit,
            todayTotalSale = todayCash + todayCredit,
            todayCollection = todayCollection,
            recentEntries = recent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    val activeCustomerDetail: StateFlow<CustomerWithBalance?> = combine(
        allCustomersWithBalance,
        _selectedCustomerId
    ) { list, id ->
        if (id == null) null else list.find { it.customer.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeCustomerTransactions: StateFlow<List<LedgerTransactionWithBalance>> = combine(
        repository.transactions,
        _selectedCustomerId
    ) { allTx, id ->
        if (id == null) {
            emptyList()
        } else {
            val asc = allTx
                .filter { it.customerId == id }
                .sortedWith(compareBy<TransactionEntity> { it.timestamp }.thenBy { it.id })
            var running = 0.0
            val withBalance = asc.map { tx ->
                running += if (tx.txType == TransactionType.CREDIT) tx.amount else -tx.amount
                LedgerTransactionWithBalance(tx, running)
            }
            withBalance.reversed() // newest first in UI
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reportsState: StateFlow<ReportsUiState> = combine(
        repository.transactions,
        repository.cashSales,
        _reportRange
    ) { transactions, cashSales, range ->
        val todayStart = Formatters.startOfDayMillis(System.currentTimeMillis())
        val cutoffMillis = range.days?.let { days ->
            todayStart - (days - 1) * 86_400_000L
        }

        val txFiltered = if (cutoffMillis != null) {
            transactions.filter { it.timestamp >= cutoffMillis }
        } else transactions
        val cashFiltered = if (cutoffMillis != null) {
            cashSales.filter { it.timestamp >= cutoffMillis }
        } else cashSales

        val txByDay = txFiltered.groupBy { Formatters.dayKey(it.timestamp) }
        val cashByDay = cashFiltered.groupBy { Formatters.dayKey(it.timestamp) }
        val allKeys = (txByDay.keys + cashByDay.keys).toSortedSet(reverseOrder())

        val rows = allKeys.map { key ->
            val dayTx = txByDay[key].orEmpty()
            val dayCash = cashByDay[key].orEmpty().sortedByDescending { it.timestamp }
            val anyTs = dayTx.firstOrNull()?.timestamp ?: dayCash.first().timestamp
            val credit = dayTx.filter { it.txType == TransactionType.CREDIT }.sumOf { it.amount }
            val paid = dayTx.filter { it.txType == TransactionType.PAYMENT }.sumOf { it.amount }
            val cash = dayCash.sumOf { it.amount }
            DailyReportRow(
                dayKey = key,
                dayStartMillis = Formatters.startOfDayMillis(anyTs),
                cashSale = cash,
                creditSale = credit,
                collection = paid,
                cashSales = dayCash,
                creditCount = dayTx.count { it.txType == TransactionType.CREDIT },
                paymentCount = dayTx.count { it.txType == TransactionType.PAYMENT }
            )
        }

        val totalCash = rows.sumOf { it.cashSale }
        val totalCredit = rows.sumOf { it.creditSale }
        val totalPaid = rows.sumOf { it.collection }
        ReportsUiState(
            range = range,
            rows = rows,
            totalCashSale = totalCash,
            totalCreditSale = totalCredit,
            totalSales = totalCash + totalCredit,
            totalCollection = totalPaid,
            netDueAdded = totalCredit - totalPaid
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportsUiState())

    init {
        viewModelScope.launch {
            if (!prefs.hasSeeded) {
                repository.seedSampleIfEmpty()
                prefs.hasSeeded = true
            }
        }
    }

    private fun currentStrings() = stringsFor(settings.value.language)

    fun selectTab(tab: NavTab) {
        _selectedTab.value = tab
    }

    fun openCustomerDetail(customerId: Long) {
        _selectedCustomerId.value = customerId
    }

    fun closeCustomerDetail() {
        _selectedCustomerId.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCustomerFilter(filter: CustomerFilter) {
        _customerFilter.value = filter
    }

    fun setCustomerSort(sort: CustomerSort) {
        _customerSort.value = sort
    }

    fun setReportRange(range: ReportRange) {
        _reportRange.value = range
    }

    fun setLanguage(language: AppLanguage) {
        prefs.setLanguage(language)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode)
    }

    fun saveShopProfile(shopName: String, ownerPhone: String) {
        prefs.setShopProfile(shopName, ownerPhone)
        _messages.tryEmit(currentStrings().profileSaved)
    }

    fun saveCustomer(
        existing: CustomerEntity?,
        name: String,
        phone: String,
        addressNote: String,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val normalizedPhone = if (phone.isBlank()) "" else Formatters.normalizeBdPhoneForDisplay(phone)
            val entity = if (existing == null) {
                CustomerEntity(
                    name = name.trim(),
                    phone = normalizedPhone,
                    addressNote = addressNote.trim()
                )
            } else {
                existing.copy(
                    name = name.trim(),
                    phone = normalizedPhone,
                    addressNote = addressNote.trim()
                )
            }
            val savedId = repository.saveCustomer(entity)
            _messages.tryEmit(currentStrings().customerSaved)
            onSaved(savedId)
        }
    }

    fun deleteCustomer(customerId: Long) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
            if (_selectedCustomerId.value == customerId) {
                _selectedCustomerId.value = null
            }
            _messages.tryEmit(currentStrings().customerDeleted)
        }
    }

    fun saveTransaction(
        existing: TransactionEntity?,
        customerId: Long,
        type: TransactionType,
        amount: Double,
        note: String,
        timestamp: Long
    ) {
        viewModelScope.launch {
            val entity = if (existing == null) {
                TransactionEntity(
                    customerId = customerId,
                    type = type.name,
                    amount = amount,
                    note = note.trim(),
                    timestamp = timestamp
                )
            } else {
                existing.copy(
                    type = type.name,
                    amount = amount,
                    note = note.trim(),
                    timestamp = timestamp
                )
            }
            repository.saveTransaction(entity)
            _messages.tryEmit(currentStrings().entrySaved)
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(transactionId)
            _messages.tryEmit(currentStrings().entryDeleted)
        }
    }

    fun saveCashSale(existing: CashSaleEntity?, amount: Double, note: String, timestamp: Long) {
        viewModelScope.launch {
            val entity = if (existing == null) {
                CashSaleEntity(amount = amount, note = note.trim(), timestamp = timestamp)
            } else {
                existing.copy(amount = amount, note = note.trim(), timestamp = timestamp)
            }
            repository.saveCashSale(entity)
            _messages.tryEmit(currentStrings().entrySaved)
        }
    }

    fun deleteCashSale(saleId: Long) {
        viewModelScope.launch {
            repository.deleteCashSale(saleId)
            _messages.tryEmit(currentStrings().entryDeleted)
        }
    }

    fun exportJsonBackup(uri: Uri) {
        viewModelScope.launch {
            val s = currentStrings()
            runCatching {
                val payload = repository.exportPayload(settings.value.shopName, settings.value.ownerPhone)
                val json = BackupManager.toJson(payload)
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }.onSuccess {
                _messages.tryEmit(s.backupSuccess("JSON"))
            }.onFailure { err ->
                _messages.tryEmit(s.backupError(err.localizedMessage ?: "Export failed"))
            }
        }
    }

    fun restoreJsonBackup(uri: Uri) {
        viewModelScope.launch {
            val s = currentStrings()
            runCatching {
                val text = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Cannot open file")
                }
                val payload = BackupManager.fromJson(text)
                repository.restorePayload(payload)
                if (payload.shopName.isNotBlank()) {
                    prefs.setShopProfile(payload.shopName, payload.ownerPhone)
                }
                payload
            }.onSuccess { payload ->
                _messages.tryEmit(
                    s.restoreSuccess(
                        payload.customers.size,
                        payload.transactions.size,
                        payload.cashSales.size
                    )
                )
            }.onFailure { err ->
                _messages.tryEmit(s.backupError(err.localizedMessage ?: "Restore failed"))
            }
        }
    }

    fun exportCsvBackup(uri: Uri) {
        viewModelScope.launch {
            val s = currentStrings()
            runCatching {
                val payload = repository.exportPayload(settings.value.shopName, settings.value.ownerPhone)
                val csv = BackupManager.toCsv(payload)
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }.onSuccess {
                _messages.tryEmit(s.backupSuccess("CSV"))
            }.onFailure { err ->
                _messages.tryEmit(s.backupError(err.localizedMessage ?: "Export failed"))
            }
        }
    }

    fun importCsvBackup(uri: Uri) {
        viewModelScope.launch {
            val s = currentStrings()
            runCatching {
                val text = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Cannot open file")
                }
                val payload = BackupManager.fromCsv(text)
                repository.restorePayload(payload)
                payload
            }.onSuccess { payload ->
                _messages.tryEmit(
                    s.restoreSuccess(
                        payload.customers.size,
                        payload.transactions.size,
                        payload.cashSales.size
                    )
                )
            }.onFailure { err ->
                _messages.tryEmit(s.backupError(err.localizedMessage ?: "Import failed"))
            }
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            _messages.tryEmit(currentStrings().sampleLoaded)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
            _selectedCustomerId.value = null
            _messages.tryEmit(currentStrings().allDataCleared)
        }
    }
}
