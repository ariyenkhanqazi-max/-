package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.i18n.AppStrings

object ContactIntents {
    fun dialCustomer(context: Context, phone: String, strings: AppStrings) {
        val cleaned = Formatters.normalizeBdPhoneForDisplay(phone)
        if (cleaned.isBlank()) {
            Toast.makeText(context, strings.invalidPhone, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        launchSafe(context, intent, strings)
    }

    fun smsReminder(context: Context, phone: String, message: String, strings: AppStrings) {
        val cleaned = Formatters.normalizeBdPhoneForDisplay(phone)
        if (cleaned.isBlank()) {
            Toast.makeText(context, strings.invalidPhone, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$cleaned")).apply {
            putExtra("sms_body", message)
        }
        launchSafe(context, intent, strings)
    }

    fun whatsAppReminder(context: Context, phone: String, message: String, strings: AppStrings) {
        val waNumber = Formatters.formatForWhatsApp(phone)
        if (waNumber.isNullOrBlank()) {
            Toast.makeText(context, strings.invalidPhone, Toast.LENGTH_SHORT).show()
            return
        }
        val url = "https://wa.me/$waNumber?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, strings.noAppFound, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, strings.noAppFound, Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchSafe(context: Context, intent: Intent, strings: AppStrings) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, strings.noAppFound, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, strings.noAppFound, Toast.LENGTH_SHORT).show()
        }
    }
}
