package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class LedgerRepository(private val db: AppDatabase) {
    private val customerDao = db.customerDao()
    private val transactionDao = db.transactionDao()
    private val cashSaleDao = db.cashSaleDao()

    val customers: Flow<List<CustomerEntity>> = customerDao.observeAll()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val cashSales: Flow<List<CashSaleEntity>> = cashSaleDao.observeAll()

    fun observeCustomerTransactions(customerId: Long): Flow<List<TransactionEntity>> =
        transactionDao.observeForCustomer(customerId)

    suspend fun saveCustomer(customer: CustomerEntity): Long =
        if (customer.id == 0L) {
            customerDao.insert(customer)
        } else {
            customerDao.update(customer)
            customer.id
        }

    suspend fun deleteCustomer(customerId: Long) = customerDao.deleteById(customerId)

    suspend fun saveTransaction(transaction: TransactionEntity): Long =
        if (transaction.id == 0L) {
            transactionDao.insert(transaction)
        } else {
            transactionDao.update(transaction)
            transaction.id
        }

    suspend fun deleteTransaction(transactionId: Long) = transactionDao.deleteById(transactionId)

    suspend fun saveCashSale(sale: CashSaleEntity): Long =
        if (sale.id == 0L) {
            cashSaleDao.insert(sale)
        } else {
            cashSaleDao.update(sale)
            sale.id
        }

    suspend fun deleteCashSale(saleId: Long) = cashSaleDao.deleteById(saleId)

    suspend fun exportPayload(shopName: String, ownerPhone: String): BackupPayload =
        BackupPayload(
            shopName = shopName,
            ownerPhone = ownerPhone,
            customers = customerDao.getAllOnce(),
            transactions = transactionDao.getAllOnce(),
            cashSales = cashSaleDao.getAllOnce()
        )

    suspend fun restorePayload(payload: BackupPayload) {
        val validCustomerIds = payload.customers.map { it.id }.toSet()
        val safeTransactions = payload.transactions.filter { it.customerId in validCustomerIds }
        db.withTransaction {
            transactionDao.deleteAll()
            cashSaleDao.deleteAll()
            customerDao.deleteAll()
            if (payload.customers.isNotEmpty()) customerDao.insertAll(payload.customers)
            if (safeTransactions.isNotEmpty()) transactionDao.insertAll(safeTransactions)
            if (payload.cashSales.isNotEmpty()) cashSaleDao.insertAll(payload.cashSales)
        }
    }

    suspend fun clearAll() {
        db.withTransaction {
            transactionDao.deleteAll()
            cashSaleDao.deleteAll()
            customerDao.deleteAll()
        }
    }

    suspend fun seedSampleIfEmpty() {
        if (customerDao.count() == 0) {
            SampleDataSeeder.seed(db)
        }
    }

    suspend fun loadSampleData() {
        SampleDataSeeder.seed(db)
    }
}
