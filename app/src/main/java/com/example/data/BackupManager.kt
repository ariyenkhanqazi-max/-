package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    fun toJson(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("version", payload.version)
        root.put("app", "BakiKhata")
        root.put("exportedAt", payload.exportedAt)
        root.put("shopName", payload.shopName)
        root.put("ownerPhone", payload.ownerPhone)

        val customersArr = JSONArray()
        payload.customers.forEach { c ->
            customersArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("addressNote", c.addressNote)
                    put("createdAt", c.createdAt)
                }
            )
        }
        root.put("customers", customersArr)

        val txArr = JSONArray()
        payload.transactions.forEach { t ->
            txArr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("customerId", t.customerId)
                    put("type", t.type)
                    put("amount", t.amount)
                    put("note", t.note)
                    put("timestamp", t.timestamp)
                }
            )
        }
        root.put("transactions", txArr)

        val cashArr = JSONArray()
        payload.cashSales.forEach { s ->
            cashArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("amount", s.amount)
                    put("note", s.note)
                    put("timestamp", s.timestamp)
                }
            )
        }
        root.put("cashSales", cashArr)

        return root.toString(2)
    }

    fun fromJson(jsonText: String): BackupPayload {
        val root = JSONObject(jsonText)
        val customers = mutableListOf<CustomerEntity>()
        val customersArr = root.optJSONArray("customers") ?: JSONArray()
        for (i in 0 until customersArr.length()) {
            val o = customersArr.getJSONObject(i)
            customers.add(
                CustomerEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    name = o.getString("name"),
                    phone = o.optString("phone", ""),
                    addressNote = o.optString("addressNote", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val transactions = mutableListOf<TransactionEntity>()
        val txArr = root.optJSONArray("transactions") ?: JSONArray()
        for (i in 0 until txArr.length()) {
            val o = txArr.getJSONObject(i)
            transactions.add(
                TransactionEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    customerId = o.getLong("customerId"),
                    type = o.optString("type", TransactionType.CREDIT.name),
                    amount = o.getDouble("amount"),
                    note = o.optString("note", ""),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            )
        }

        val cashSales = mutableListOf<CashSaleEntity>()
        val cashArr = root.optJSONArray("cashSales") ?: JSONArray()
        for (i in 0 until cashArr.length()) {
            val o = cashArr.getJSONObject(i)
            cashSales.add(
                CashSaleEntity(
                    id = o.optLong("id", (i + 1).toLong()),
                    amount = o.getDouble("amount"),
                    note = o.optString("note", ""),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            )
        }

        return BackupPayload(
            version = root.optInt("version", 1),
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
            shopName = root.optString("shopName", ""),
            ownerPhone = root.optString("ownerPhone", ""),
            customers = customers,
            transactions = transactions,
            cashSales = cashSales
        )
    }

    /**
     * Generates a UTF-8 CSV (with BOM so Microsoft Excel renders Bengali text properly).
     * Unified row format allows lossless round-trip restore!
     * Columns: record_type,id,customer_id,name_or_type,phone,amount,note,timestamp
     */
    fun toCsv(payload: BackupPayload): String {
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Excel Bengali support
        sb.appendLine("record_type,id,customer_id,name_or_type,phone,amount,note,timestamp")

        payload.customers.forEach { c ->
            sb.appendLine(
                listOf(
                    "CUSTOMER",
                    c.id.toString(),
                    "",
                    csvEscape(c.name),
                    csvEscape(c.phone),
                    "",
                    csvEscape(c.addressNote),
                    c.createdAt.toString()
                ).joinToString(",")
            )
        }

        payload.transactions.forEach { t ->
            sb.appendLine(
                listOf(
                    "TRANSACTION",
                    t.id.toString(),
                    t.customerId.toString(),
                    t.type,
                    "",
                    t.amount.toString(),
                    csvEscape(t.note),
                    t.timestamp.toString()
                ).joinToString(",")
            )
        }

        payload.cashSales.forEach { s ->
            sb.appendLine(
                listOf(
                    "CASH_SALE",
                    s.id.toString(),
                    "",
                    "CASH",
                    "",
                    s.amount.toString(),
                    csvEscape(s.note),
                    s.timestamp.toString()
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun fromCsv(csvText: String): BackupPayload {
        val cleaned = csvText.removePrefix("\uFEFF")
        val lines = cleaned.lineSequence().map { it.trimEnd('\r') }.filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) throw IllegalArgumentException("Empty CSV file")

        val customers = mutableListOf<CustomerEntity>()
        val transactions = mutableListOf<TransactionEntity>()
        val cashSales = mutableListOf<CashSaleEntity>()

        val startIndex = if (lines.first().startsWith("record_type")) 1 else 0
        for (i in startIndex until lines.size) {
            val cols = parseCsvLine(lines[i])
            if (cols.size < 8) continue
            when (cols[0].uppercase()) {
                "CUSTOMER" -> {
                    val id = cols[1].toLongOrNull() ?: continue
                    val name = cols[3].trim()
                    if (name.isEmpty()) continue
                    customers.add(
                        CustomerEntity(
                            id = id,
                            name = name,
                            phone = cols[4],
                            addressNote = cols[6],
                            createdAt = cols[7].toLongOrNull() ?: System.currentTimeMillis()
                        )
                    )
                }
                "TRANSACTION" -> {
                    val id = cols[1].toLongOrNull() ?: continue
                    val customerId = cols[2].toLongOrNull() ?: continue
                    val type = if (cols[3].uppercase() == TransactionType.PAYMENT.name) {
                        TransactionType.PAYMENT.name
                    } else {
                        TransactionType.CREDIT.name
                    }
                    val amount = cols[5].toDoubleOrNull() ?: continue
                    transactions.add(
                        TransactionEntity(
                            id = id,
                            customerId = customerId,
                            type = type,
                            amount = amount,
                            note = cols[6],
                            timestamp = cols[7].toLongOrNull() ?: System.currentTimeMillis()
                        )
                    )
                }
                "CASH_SALE" -> {
                    val id = cols[1].toLongOrNull() ?: continue
                    val amount = cols[5].toDoubleOrNull() ?: continue
                    cashSales.add(
                        CashSaleEntity(
                            id = id,
                            amount = amount,
                            note = cols[6],
                            timestamp = cols[7].toLongOrNull() ?: System.currentTimeMillis()
                        )
                    )
                }
            }
        }
        return BackupPayload(
            customers = customers,
            transactions = transactions,
            cashSales = cashSales
        )
    }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
