package com.example.util

import com.example.i18n.AppLanguage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object Formatters {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(bnDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun localizeDigits(input: String, language: AppLanguage): String =
        if (language == AppLanguage.BN) toBengaliDigits(input) else input

    fun formatInt(value: Int, language: AppLanguage): String =
        localizeDigits(value.toString(), language)

    /** Formats amount using BD/South Asian digit grouping (e.g., 1,25,000) with ৳ prefix. */
    fun formatCurrency(amount: Double, language: AppLanguage, includeSign: Boolean = false): String {
        val absVal = abs(amount)
        val isWhole = abs(absVal - absVal.roundToLong()) < 0.005
        val rawNumber = if (isWhole) {
            groupSouthAsian(absVal.roundToLong())
        } else {
            val wholePart = absVal.toLong()
            val fracPart = ((absVal - wholePart) * 100).roundToLong().toString().padStart(2, '0')
            "${groupSouthAsian(wholePart)}.$fracPart"
        }
        val signPrefix = when {
            includeSign && amount > 0.004 -> "+"
            includeSign && amount < -0.004 -> "-"
            !includeSign && amount < -0.004 -> "-"
            else -> ""
        }
        return "${signPrefix}৳ ${localizeDigits(rawNumber, language)}"
    }

    fun formatCompactCurrency(amount: Double, language: AppLanguage): String {
        val absVal = abs(amount)
        val formatted = when {
            absVal >= 100_000 -> String.format(Locale.US, "%.1fL", absVal / 100_000.0).replace(".0L", "L")
            absVal >= 1_000 -> String.format(Locale.US, "%.1fk", absVal / 1_000.0).replace(".0k", "k")
            else -> absVal.roundToLong().toString()
        }
        return "৳${localizeDigits(formatted, language)}"
    }

    private fun groupSouthAsian(number: Long): String {
        val str = abs(number).toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        var rest = str.dropLast(3)
        val groups = mutableListOf<String>()
        while (rest.length > 2) {
            groups.add(rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) groups.add(rest)
        return groups.reversed().joinToString(",") + "," + lastThree
    }

    fun startOfDayMillis(timeMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun dayKey(timeMillis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(timeMillis))
    }

    fun formatDateLabel(timeMillis: Long, language: AppLanguage, todayLabel: String, yesterdayLabel: String): String {
        val targetStart = startOfDayMillis(timeMillis)
        val todayStart = startOfDayMillis(System.currentTimeMillis())
        val diffDays = ((todayStart - targetStart) / 86_400_000L).toInt()
        return when (diffDays) {
            0 -> todayLabel
            1 -> yesterdayLabel
            else -> formatShortDate(timeMillis, language)
        }
    }

    fun formatShortDate(timeMillis: Long, language: AppLanguage): String {
        val locale = Locale.US
        val pattern = if (language == AppLanguage.BN) "dd MMM, yyyy" else "dd MMM yyyy"
        val formatted = SimpleDateFormat(pattern, locale).format(Date(timeMillis))
        val bnMonths = mapOf(
            "Jan" to "জানু", "Feb" to "ফেব্রু", "Mar" to "মার্চ",
            "Apr" to "এপ্রিল", "May" to "মে", "Jun" to "জুন",
            "Jul" to "জুলাই", "Aug" to "আগস্ট", "Sep" to "সেপ্টে",
            "Oct" to "অক্টো", "Nov" to "নভে", "Dec" to "ডিসে"
        )
        return if (language == AppLanguage.BN) {
            var out = formatted
            bnMonths.forEach { (en, bn) -> out = out.replace(en, bn) }
            toBengaliDigits(out)
        } else {
            formatted
        }
    }

    fun formatDayMonth(timeMillis: Long, language: AppLanguage): String {
        val raw = SimpleDateFormat("d/M", Locale.US).format(Date(timeMillis))
        return localizeDigits(raw, language)
    }

    fun formatTime(timeMillis: Long, language: AppLanguage): String {
        val raw = SimpleDateFormat("hh:mm a", Locale.US).format(Date(timeMillis))
        return if (language == AppLanguage.BN) {
            val localized = raw
                .replace("AM", "সকাল")
                .replace("PM", "বিকাল/রাত")
                .let {
                    val hour = SimpleDateFormat("HH", Locale.US).format(Date(timeMillis)).toInt()
                    val period = when (hour) {
                        in 0..5 -> "রাত"
                        in 6..11 -> "সকাল"
                        in 12..15 -> "দুপুর"
                        in 16..18 -> "বিকাল"
                        else -> "রাত"
                    }
                    SimpleDateFormat("hh:mm", Locale.US).format(Date(timeMillis)) + " " + period
                }
            toBengaliDigits(localized)
        } else {
            raw
        }
    }

    fun formatDateTime(timeMillis: Long, language: AppLanguage, todayLabel: String, yesterdayLabel: String): String {
        return "${formatDateLabel(timeMillis, language, todayLabel, yesterdayLabel)} • ${formatTime(timeMillis, language)}"
    }

    /** Strips non-digits and checks BD mobile formats like 01XXXXXXXXX or +8801XXXXXXXXX. */
    fun cleanPhoneDigits(input: String): String =
        input.filter { it.isDigit() }

    fun normalizeBdPhoneForDisplay(input: String): String {
        val digits = cleanPhoneDigits(input)
        return when {
            digits.startsWith("8801") && digits.length == 13 -> "0" + digits.substring(3)
            digits.startsWith("880") && digits.length == 13 -> digits.substring(2)
            else -> digits
        }
    }

    fun isValidBdPhone(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return true // Phone is optional
        val normalized = normalizeBdPhoneForDisplay(trimmed)
        return Regex("^01[3-9]\\d{8}$").matches(normalized)
    }

    fun formatForWhatsApp(input: String): String? {
        val normalized = normalizeBdPhoneForDisplay(input)
        if (normalized.isBlank()) return null
        return when {
            normalized.startsWith("01") && normalized.length == 11 -> "88$normalized"
            normalized.startsWith("8801") && normalized.length == 13 -> normalized
            normalized.length >= 10 -> normalized
            else -> null
        }
    }

    fun formatAmountInput(amount: Double): String {
        val isWhole = abs(amount - amount.roundToLong()) < 0.005
        return if (isWhole) amount.roundToLong().toString() else String.format(Locale.US, "%.2f", amount)
    }
}
