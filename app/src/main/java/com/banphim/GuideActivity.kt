package com.banphim

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class GuideActivity : AppCompatActivity() {

    private lateinit var step1Status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guide)

        step1Status = findViewById(R.id.guideStep1Status)

        findViewById<View>(R.id.btnBackGuide).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnGuideEnableKeyboard).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        findViewById<Button>(R.id.btnGuideSwitchKeyboard).setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        }

        findViewById<Button>(R.id.btnGuideOpenSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshEnableStatus()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            refreshEnableStatus()
        }
    }

    private fun refreshEnableStatus() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        val isEnabled = imm?.enabledInputMethodList?.any { it.packageName == packageName } == true
        step1Status.setText(if (isEnabled) R.string.guide_status_enabled else R.string.guide_status_disabled)
        step1Status.setBackgroundResource(if (isEnabled) R.drawable.badge_done else R.drawable.badge_pending)
        val colorRes = if (isEnabled) R.color.status_done_text else R.color.status_pending_text
        step1Status.setTextColor(ContextCompat.getColor(this, colorRes))
    }
}
