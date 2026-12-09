package com.banphim

import android.content.Context
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import com.banphim.ime.KeyboardPanelController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsActivityTest {
    @Test
    fun `changing brush, grid, and outline settings persists`() {
        val activity = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()

        activity.findViewById<View>(R.id.brushPencil).performClick()
        activity.findViewById<SwitchCompat>(R.id.switchShowGrid).isChecked = false
        activity.findViewById<SwitchCompat>(R.id.switchStickerOutline).isChecked = false

        val prefs = activity.getSharedPreferences("banphim_prefs", Context.MODE_PRIVATE)
        assertEquals("PENCIL", prefs.getString("pen_style", "NORMAL"))
        assertFalse(prefs.getBoolean("show_grid", true))
        assertFalse(prefs.getBoolean("sticker_outline_enabled", true))
    }

    @Test
    fun `test keyboard hides switch-back button`() {
        val activity = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val btnSwitch = activity.findViewById<View>(R.id.btnSwitchKeyboard)
        assertEquals(View.GONE, btnSwitch.visibility)
    }

    @Test
    fun `send with background switch toggles tip and syncs with keyboard button`() {
        val activity = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val prefs = activity.getSharedPreferences("banphim_prefs", Context.MODE_PRIVATE)
        val switchSendBg = activity.findViewById<SwitchCompat>(R.id.switchSendWithBg)
        val tip = activity.findViewById<TextView>(R.id.tvTransparentTip)
        val btnToggleSendBg = activity.findViewById<View>(R.id.btnToggleSendBg)

        assertFalse(switchSendBg.isChecked)
        assertEquals(View.VISIBLE, tip.visibility)

        switchSendBg.isChecked = true
        assertTrue(prefs.getBoolean(KeyboardPanelController.PREF_SEND_WITH_BACKGROUND, false))
        assertEquals(View.GONE, tip.visibility)

        btnToggleSendBg.performClick()
        assertFalse(prefs.getBoolean(KeyboardPanelController.PREF_SEND_WITH_BACKGROUND, true))
        assertFalse(switchSendBg.isChecked)
        assertEquals(View.VISIBLE, tip.visibility)
    }
}
