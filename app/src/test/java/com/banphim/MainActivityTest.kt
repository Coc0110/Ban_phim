package com.banphim

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewParent
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.banphim.ui.GridPaperView
import com.banphim.ui.PillToggleView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {

    @After
    fun resetAppLocales() {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
    }

    @Test
    fun `main activity displays toggle, settings, guide buttons, grid paper, and no ad slot`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        assertNotNull(activity.findViewById<PillToggleView>(R.id.btnToggleKeyboard))
        assertNotNull(activity.findViewById<View>(R.id.btnOpenSettings))
        val btnGuide = activity.findViewById<View>(R.id.btnOpenGuide)
        assertNotNull(btnGuide)
        assertNotNull(activity.findViewById<Button>(R.id.btnLanguage))
        assertNotNull(activity.findViewById<GridPaperView>(R.id.gridPaperBg))
        val adId = activity.resources.getIdentifier("adBannerSlot", "id", activity.packageName)
        assertEquals(0, adId)

        var parent: ViewParent? = btnGuide.parent
        var insideScrollView = false
        while (parent != null) {
            if (parent is ScrollView) {
                insideScrollView = true
                break
            }
            parent = parent.parent
        }
        assertTrue("btnOpenGuide must be inside a ScrollView for landscape/small screens", insideScrollView)
    }

    @Test
    fun `toggle reflects enabled IME state on resume and window focus`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val toggle = activity.findViewById<PillToggleView>(R.id.btnToggleKeyboard)
        assertFalse(toggle.isOn)

        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val imi = InputMethodInfo(activity.packageName, "com.banphim.ime.DrawingKeyboardService", "Doodle Keyboard", "com.banphim.MainActivity")
        Shadows.shadowOf(imm).setEnabledInputMethodInfoList(listOf(imi))

        controller.resume()
        assertTrue(toggle.isOn)

        Shadows.shadowOf(imm).setEnabledInputMethodInfoList(emptyList())
        activity.onWindowFocusChanged(true)
        assertFalse(toggle.isOn)
    }

    @Test
    fun `returning from keyboard settings delays toggle transition by 500ms`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val toggle = activity.findViewById<PillToggleView>(R.id.btnToggleKeyboard)
        assertFalse(toggle.isOn)

        toggle.performClick()
        controller.pause()
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val imi = InputMethodInfo(activity.packageName, "com.banphim.ime.DrawingKeyboardService", "Doodle Keyboard", "com.banphim.MainActivity")
        Shadows.shadowOf(imm).setEnabledInputMethodInfoList(listOf(imi))

        controller.resume()
        assertFalse("Toggle should wait 500ms before animating on return", toggle.isOn)

        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(450))
        assertFalse(toggle.isOn)

        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        assertTrue(toggle.isOn)
    }

    @Test
    fun `clicking guide button opens GuideActivity`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        activity.findViewById<View>(R.id.btnOpenGuide).performClick()
        val nextIntent: Intent = Shadows.shadowOf(activity).nextStartedActivity
        assertEquals(GuideActivity::class.java.name, nextIntent.component?.className)
    }

    @Test
    fun `clicking language button opens language picker dialog with all 12 languages`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        activity.findViewById<Button>(R.id.btnLanguage).performClick()
        val dialog = ShadowDialog.getLatestDialog() as androidx.appcompat.app.AlertDialog
        assertTrue(dialog.isShowing)
        assertEquals(13, dialog.listView.count)
    }

    @Test
    fun `language button shows globe for system default and country flag for custom locale`() {
        val defaultActivity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val btnDefault = defaultActivity.findViewById<Button>(R.id.btnLanguage)
        assertNotNull(btnDefault.compoundDrawablesRelative[0])

        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("vi"))
        val viActivity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val btnVi = viActivity.findViewById<Button>(R.id.btnLanguage)
        assertNull(btnVi.compoundDrawablesRelative[0])
        assertEquals("🇻🇳 VI", btnVi.text.toString())
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `light mode uses warm cream paper and dark grid lines`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val paper = activity.findViewById<GridPaperView>(R.id.gridPaperBg)
        assertEquals(Color.parseColor("#FBF6E9"), paper.paperColor)
        assertEquals(0, Color.red(paper.gridLineColor))
        assertTrue(Color.alpha(paper.gridLineColor) > 0)
    }

    @Test
    @Config(qualifiers = "night")
    fun `dark mode uses dark paper and yellow grid lines`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val paper = activity.findViewById<GridPaperView>(R.id.gridPaperBg)
        assertEquals(Color.parseColor("#141518"), paper.paperColor)
        assertTrue(Color.red(paper.gridLineColor) > 200 && Color.green(paper.gridLineColor) > 180)
    }

    @Test
    @Config(qualifiers = "night")
    fun `guide button keeps high-contrast white label on vibrant pill in dark mode`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val btnGuide = activity.findViewById<android.view.ViewGroup>(R.id.btnOpenGuide)
        val label = (0 until btnGuide.childCount)
            .map { btnGuide.getChildAt(it) }
            .filterIsInstance<android.widget.TextView>()
            .single()
        assertEquals(Color.WHITE, label.currentTextColor)
        assertTrue(btnGuide.background is android.graphics.drawable.GradientDrawable)
    }
}
