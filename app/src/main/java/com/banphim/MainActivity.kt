package com.banphim

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.banphim.ui.PillToggleView

class MainActivity : AppCompatActivity() {

    private data class LanguageOption(
        val tag: String,
        val label: String,
        val badge: String,
        val flag: String
    )

    private val languageOptions = listOf(
        LanguageOption("en", "English", "EN", "🇺🇸"),
        LanguageOption("vi", "Tiếng Việt", "VI", "🇻🇳"),
        LanguageOption("id", "Bahasa Indonesia", "ID", "🇮🇩"),
        LanguageOption("th", "ไทย", "TH", "🇹🇭"),
        LanguageOption("ms", "Bahasa Melayu", "MS", "🇲🇾"),
        LanguageOption("tl", "Filipino", "FIL", "🇵🇭"),
        LanguageOption("ja", "日本語", "JA", "🇯🇵"),
        LanguageOption("ko", "한국어", "KO", "🇰🇷"),
        LanguageOption("zh-CN", "简体中文", "中文", "🇨🇳"),
        LanguageOption("es", "Español", "ES", "🇪🇸"),
        LanguageOption("pt-BR", "Português (Brasil)", "PT", "🇧🇷"),
        LanguageOption("hi", "हिन्दी", "HI", "🇮🇳")
    )

    private lateinit var btnToggleKeyboard: PillToggleView
    private lateinit var btnLanguage: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnToggleKeyboard = findViewById(R.id.btnToggleKeyboard)
        btnToggleKeyboard.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        findViewById<View>(R.id.btnOpenSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<View>(R.id.btnOpenGuide).setOnClickListener {
            startActivity(Intent(this, GuideActivity::class.java))
        }

        btnLanguage = findViewById(R.id.btnLanguage)
        refreshLanguageBadge()
        btnLanguage.setOnClickListener { showLanguagePicker() }
    }

    override fun onResume() {
        super.onResume()
        refreshKeyboardStatus()
        refreshLanguageBadge()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            refreshKeyboardStatus()
        }
    }

    private fun refreshKeyboardStatus() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        val isEnabled = imm?.enabledInputMethodList?.any { it.packageName == packageName } == true
        btnToggleKeyboard.setOn(isEnabled)
    }

    private fun currentLanguageTag(): String {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        if (!appLocales.isEmpty) {
            return appLocales.toLanguageTags()
        }
        return ""
    }

    private fun refreshLanguageBadge() {
        val activeTag = currentLanguageTag()
        if (activeTag.isEmpty()) {
            val sysLocale = resources.configuration.locales[0]
            val idx = matchOptionIndex(sysLocale.toLanguageTag()).coerceAtLeast(0)
            btnLanguage.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_language, 0, 0, 0)
            btnLanguage.text = languageOptions[idx].badge
        } else {
            val idx = matchOptionIndex(activeTag).coerceAtLeast(0)
            val option = languageOptions[idx]
            btnLanguage.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
            btnLanguage.text = "${option.flag} ${option.badge}"
        }
    }

    private fun matchOptionIndex(tag: String): Int {
        val normalized = tag.lowercase()
        val exact = languageOptions.indexOfFirst { it.tag.lowercase() == normalized }
        if (exact >= 0) return exact
        val lang = normalized.substringBefore('-')
        val mapped = when (lang) {
            "in" -> "id"
            "fil" -> "tl"
            "zh" -> "zh-cn"
            "pt" -> "pt-br"
            else -> lang
        }
        return languageOptions.indexOfFirst {
            it.tag.lowercase() == mapped || it.tag.lowercase().substringBefore('-') == mapped
        }
    }

    private fun showLanguagePicker() {
        val labels = arrayOf("🌐 ${getString(R.string.language_system_default)}") +
            languageOptions.map { "${it.flag} ${it.label}" }.toTypedArray()
        val activeTag = currentLanguageTag()
        val checkedIndex = if (activeTag.isEmpty()) 0 else (matchOptionIndex(activeTag) + 1).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(R.string.btn_language)
            .setSingleChoiceItems(labels, checkedIndex) { dialog, which ->
                val locales = if (which == 0) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    val chosen = languageOptions[which - 1]
                    val tag = if (chosen.tag == "tl") "tl,fil" else chosen.tag
                    LocaleListCompat.forLanguageTags(tag)
                }
                dialog.dismiss()
                AppCompatDelegate.setApplicationLocales(locales)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
