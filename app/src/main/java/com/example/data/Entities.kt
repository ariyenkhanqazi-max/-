package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TransactionType {
    CREDIT,   // বাকি নিলো (Customer owes shop more)
    PAYMENT   // টাকা দিলো (Customer paid shop)
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val addressNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId"), Index("timestamp")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val type: String, // "CREDIT" or "PAYMENT"
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    val txType: TransactionType
        get() = if (type == TransactionType.PAYMENT.name) TransactionType.PAYMENT else TransactionType.CREDIT
}

@Entity(
    tableName = "cash_sales",
    indices = [Index("timestamp")]
)
data class CashSaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class CustomerWithBalance(
    val customer: CustomerEntity,
    val totalCredit: Double,
    val totalPaid: Double,
    val balance: Double, // positive = due (বাকি), 0 = cleared, negative = advance (অগ্রিম)
    val lastActivityAt: Long,
    val transactionCount: Int
)

data class LedgerTransactionWithBalance(
    val transaction: TransactionEntity,
    val runningBalance: Double
)

data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val shopName: String = "",
    val ownerPhone: String = "",
    val customers: List<CustomerEntity>,
    val transactions: List<TransactionEntity>,
    val cashSales: List<CashSaleEntity>
)
