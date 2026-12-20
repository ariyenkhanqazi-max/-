package com.example.data

import android.content.Context
import com.example.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val shopName: String = "বিসমিল্লাহ স্টোর",
    val ownerPhone: String = ""
)

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("baki_khata_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun readSettings(): AppSettings {
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.BN.code)
        val lang = if (langCode == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.BN
        val themeStr = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val theme = ThemeMode.entries.find { it.name == themeStr } ?: ThemeMode.SYSTEM
        val defaultName = if (lang == AppLanguage.BN) "বিসমিল্লাহ স্টোর" else "Bismillah Store"
        val shopName = prefs.getString(KEY_SHOP_NAME, defaultName) ?: defaultName
        val ownerPhone = prefs.getString(KEY_OWNER_PHONE, "") ?: ""
        return AppSettings(
            language = lang,
            themeMode = theme,
            shopName = shopName,
            ownerPhone = ownerPhone
        )
    }

    var hasSeeded: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEDED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_HAS_SEEDED, value).apply()
        }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    fun setThemeMode(themeMode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, themeMode.name).apply()
        _settings.value = _settings.value.copy(themeMode = themeMode)
    }

    fun setShopProfile(shopName: String, ownerPhone: String) {
        val cleanName = shopName.trim().ifEmpty {
            if (_settings.value.language == AppLanguage.BN) "বিসমিল্লাহ স্টোর" else "Bismillah Store"
        }
        val cleanPhone = ownerPhone.trim()
        prefs.edit()
            .putString(KEY_SHOP_NAME, cleanName)
            .putString(KEY_OWNER_PHONE, cleanPhone)
            .apply()
        _settings.value = _settings.value.copy(shopName = cleanName, ownerPhone = cleanPhone)
    }

    companion object {
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_SHOP_NAME = "shop_name"
        private const val KEY_OWNER_PHONE = "owner_phone"
        private const val KEY_HAS_SEEDED = "has_seeded_sample_v1"
    }
}
