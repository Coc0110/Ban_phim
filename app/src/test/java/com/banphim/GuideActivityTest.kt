package com.banphim

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.provider.Settings
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.banphim.ui.GridPaperView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class GuideActivityTest {

    @Test
    fun `guide activity renders all step controls and status badge`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        assertNotNull(activity.findViewById<GridPaperView>(R.id.guideGridPaperBg))
        assertNotNull(activity.findViewById<ImageButton>(R.id.btnBackGuide))
        assertNotNull(activity.findViewById<TextView>(R.id.guideStep1Status))
        assertNotNull(activity.findViewById<Button>(R.id.btnGuideEnableKeyboard))
        assertNotNull(activity.findViewById<ImageView>(R.id.imgGuideSwitchKeyboard))
        assertNotNull(activity.findViewById<ImageView>(R.id.imgGuideBackKeyboard))
        assertNotNull(activity.findViewById<Button>(R.id.btnGuideSwitchKeyboard))
        assertNotNull(activity.findViewById<Button>(R.id.btnGuideOpenSettings))

        val status = activity.findViewById<TextView>(R.id.guideStep1Status)
        assertEquals(activity.getString(R.string.guide_status_disabled), status.text.toString())
    }

    @Test
    fun `step 1 status updates on resume and window focus when keyboard enabled`() {
        val controller = Robolectric.buildActivity(GuideActivity::class.java).setup()
        val activity = controller.get()
        val status = activity.findViewById<TextView>(R.id.guideStep1Status)
        assertEquals(activity.getString(R.string.guide_status_disabled), status.text.toString())

        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val imi = InputMethodInfo(activity.packageName, "com.banphim.ime.DrawingKeyboardService", "Doodle Keyboard", "com.banphim.MainActivity")
        Shadows.shadowOf(imm).setEnabledInputMethodInfoList(listOf(imi))

        controller.resume()
        assertEquals(activity.getString(R.string.guide_status_enabled), status.text.toString())

        Shadows.shadowOf(imm).setEnabledInputMethodInfoList(emptyList())
        activity.onWindowFocusChanged(true)
        assertEquals(activity.getString(R.string.guide_status_disabled), status.text.toString())
    }

    @Test
    fun `null InputMethodManager shows disabled status and ignores switch tap safely`() {
        val controller = Robolectric.buildActivity(GuideActivity::class.java).setup()
        val activity = controller.get()
        Shadows.shadowOf(activity.application).setSystemService(Context.INPUT_METHOD_SERVICE, null)

        controller.resume()
        val status = activity.findViewById<TextView>(R.id.guideStep1Status)
        assertEquals(activity.getString(R.string.guide_status_disabled), status.text.toString())
        activity.findViewById<Button>(R.id.btnGuideSwitchKeyboard).performClick()
    }

    @Test
    fun `clicking back button finishes guide activity`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        activity.findViewById<ImageButton>(R.id.btnBackGuide).performClick()
        assertTrue(activity.isFinishing)
    }

    @Test
    fun `clicking step 1 action opens input method settings`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        activity.findViewById<Button>(R.id.btnGuideEnableKeyboard).performClick()
        val intent = Shadows.shadowOf(activity).nextStartedActivity
        assertEquals(Settings.ACTION_INPUT_METHOD_SETTINGS, intent.action)
    }

    @Test
    fun `clicking step 3 action opens SettingsActivity`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        activity.findViewById<Button>(R.id.btnGuideOpenSettings).performClick()
        val intent = Shadows.shadowOf(activity).nextStartedActivity
        assertEquals(SettingsActivity::class.java.name, intent.component?.className)
    }

    @Test
    fun `clicking privacy policy link opens privacy policy url`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        activity.findViewById<TextView>(R.id.btnGuidePrivacyPolicy).performClick()
        val intent = Shadows.shadowOf(activity).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("https://coc0110.github.io/Ban_phim/privacy-policy.html", intent.data.toString())
    }

    @Test
    fun `clicking switch keyboard button executes safely`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        activity.findViewById<Button>(R.id.btnGuideSwitchKeyboard).performClick()
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `light mode uses warm cream paper`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        val paper = activity.findViewById<GridPaperView>(R.id.guideGridPaperBg)
        assertEquals(Color.parseColor("#FBF6E9"), paper.paperColor)
    }

    @Test
    @Config(qualifiers = "night")
    fun `dark mode uses dark paper`() {
        val activity = Robolectric.buildActivity(GuideActivity::class.java).setup().get()
        val paper = activity.findViewById<GridPaperView>(R.id.guideGridPaperBg)
        assertEquals(Color.parseColor("#141518"), paper.paperColor)
    }
}
