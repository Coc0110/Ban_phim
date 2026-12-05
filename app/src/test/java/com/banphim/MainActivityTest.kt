package com.banphim

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.ViewParent
import android.view.inputmethod.InputMethod
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ScrollView
import com.banphim.ui.GridPaperView
import com.banphim.ui.PillToggleView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @Test
    fun `main activity displays toggle, settings, guide buttons, grid paper, and no ad slot`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        assertNotNull(activity.findViewById<PillToggleView>(R.id.btnToggleKeyboard))
        assertNotNull(activity.findViewById<Button>(R.id.btnOpenSettings))
        val btnGuide = activity.findViewById<Button>(R.id.btnOpenGuide)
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
    fun `clicking guide button opens GuideActivity`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        activity.findViewById<Button>(R.id.btnOpenGuide).performClick()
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
}
