package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.Calendar

@Database(
    entities = [CustomerEntity::class, TransactionEntity::class, CashSaleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao
    abstract fun cashSaleDao(): CashSaleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "baki_khata_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SampleDataSeeder {
    private fun daysAgo(days: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -days)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    suspend fun seed(db: AppDatabase) {
        val customerDao = db.customerDao()
        val txDao = db.transactionDao()
        val cashDao = db.cashSaleDao()

        val c1 = customerDao.insert(
            CustomerEntity(
                name = "মোঃ রহিম মিয়া",
                phone = "01711234567",
                addressNote = "মসজিদ রোড, বাসা ১২",
                createdAt = daysAgo(15, 9, 30)
            )
        )
        val c2 = customerDao.insert(
            CustomerEntity(
                name = "করিম স্টোর",
                phone = "01819876543",
                addressNote = "বাজার গলি, পাইকারি কাস্টমার",
                createdAt = daysAgo(20, 10, 0)
            )
        )
        val c3 = customerDao.insert(
            CustomerEntity(
                name = "সালমা বেগম",
                phone = "01912345098",
                addressNote = "পূর্ব পাড়া, স্কুল সংলগ্ন",
                createdAt = daysAgo(12, 11, 15)
            )
        )
        val c4 = customerDao.insert(
            CustomerEntity(
                name = "জসিম উদ্দিন",
                phone = "01678901234",
                addressNote = "রেলগেট মোড়, চা দোকান",
                createdAt = daysAgo(10, 8, 45)
            )
        )
        val c5 = customerDao.insert(
            CustomerEntity(
                name = "তানভীর আহমেদ",
                phone = "01521456789",
                addressNote = "নতুন বাজার, ৩য় তলা",
                createdAt = daysAgo(7, 17, 20)
            )
        )
        val c6 = customerDao.insert(
            CustomerEntity(
                name = "মর্জিনা খাতুন",
                phone = "01315678901",
                addressNote = "পশ্চিম পাড়া",
                createdAt = daysAgo(6, 12, 0)
            )
        )

        val transactions = listOf(
            // Rahim Mia — total due 1,450
            TransactionEntity(customerId = c1, type = TransactionType.CREDIT.name, amount = 1850.0, note = "মিনিকেট চাল ২৫ কেজি", timestamp = daysAgo(6, 10, 15)),
            TransactionEntity(customerId = c1, type = TransactionType.PAYMENT.name, amount = 1000.0, note = "নগদ জমা", timestamp = daysAgo(4, 18, 30)),
            TransactionEntity(customerId = c1, type = TransactionType.CREDIT.name, amount = 600.0, note = "সয়াবিন তেল ও ডাল", timestamp = daysAgo(0, 10, 45)),

            // Karim Store — total due 3,200
            TransactionEntity(customerId = c2, type = TransactionType.CREDIT.name, amount = 4500.0, note = "চিনি, আটা ও মসলা", timestamp = daysAgo(5, 11, 0)),
            TransactionEntity(customerId = c2, type = TransactionType.PAYMENT.name, amount = 2500.0, note = "বিকাশ পেমেন্ট", timestamp = daysAgo(2, 16, 10)),
            TransactionEntity(customerId = c2, type = TransactionType.CREDIT.name, amount = 1200.0, note = "বিস্কুট ও চা পাতা", timestamp = daysAgo(1, 14, 20)),

            // Salma Begum — cleared (0)
            TransactionEntity(customerId = c3, type = TransactionType.CREDIT.name, amount = 950.0, note = "সাপ্তাহিক মুদি বাজার", timestamp = daysAgo(4, 9, 50)),
            TransactionEntity(customerId = c3, type = TransactionType.PAYMENT.name, amount = 950.0, note = "বকেয়া পরিশোধ", timestamp = daysAgo(0, 11, 20)),

            // Jasim Uddin — total due 780
            TransactionEntity(customerId = c4, type = TransactionType.CREDIT.name, amount = 1280.0, note = "দুধ, চিনি ও চা পাতা", timestamp = daysAgo(3, 8, 15)),
            TransactionEntity(customerId = c4, type = TransactionType.PAYMENT.name, amount = 500.0, note = "কিস্তি জমা", timestamp = daysAgo(1, 19, 0)),

            // Tanvir Ahmed — advance (-200)
            TransactionEntity(customerId = c5, type = TransactionType.CREDIT.name, amount = 800.0, note = "ডাল ও তেল", timestamp = daysAgo(3, 17, 40)),
            TransactionEntity(customerId = c5, type = TransactionType.PAYMENT.name, amount = 1000.0, note = "অগ্রিম সহ জমা", timestamp = daysAgo(0, 9, 15)),

            // Morjina Khatun — total due 420
            TransactionEntity(customerId = c6, type = TransactionType.CREDIT.name, amount = 420.0, note = "আটা ও লবণ", timestamp = daysAgo(2, 13, 5))
        )
        txDao.insertAll(transactions)

        val cashSales = listOf(
            CashSaleEntity(amount = 3450.0, note = "সকালের বিক্রি", timestamp = daysAgo(6, 13, 0)),
            CashSaleEntity(amount = 2900.0, note = "মোট ক্যাশ", timestamp = daysAgo(5, 21, 0)),
            CashSaleEntity(amount = 4150.0, note = "মোট ক্যাশ", timestamp = daysAgo(4, 21, 15)),
            CashSaleEntity(amount = 3800.0, note = "মোট ক্যাশ", timestamp = daysAgo(3, 20, 45)),
            CashSaleEntity(amount = 5200.0, note = "মোট ক্যাশ", timestamp = daysAgo(2, 21, 30)),
            CashSaleEntity(amount = 4650.0, note = "মোট ক্যাশ", timestamp = daysAgo(1, 21, 10)),
            CashSaleEntity(amount = 2150.0, note = "সকালের বিক্রি", timestamp = daysAgo(0, 11, 50)),
            CashSaleEntity(amount = 1480.0, note = "দুপুরের বিক্রি", timestamp = daysAgo(0, 13, 25))
        )
        cashDao.insertAll(cashSales)
    }
}
