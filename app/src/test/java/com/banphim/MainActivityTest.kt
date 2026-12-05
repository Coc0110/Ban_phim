package com.banphim

import android.content.Intent
import android.graphics.Color
import android.widget.Button
import com.banphim.ui.GridPaperView
import com.banphim.ui.PillToggleView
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
class MainActivityTest {
    @Test
    fun `main activity displays toggle, settings, guide buttons, grid paper, and no ad slot`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        assertNotNull(activity.findViewById<PillToggleView>(R.id.btnToggleKeyboard))
        assertNotNull(activity.findViewById<Button>(R.id.btnOpenSettings))
        assertNotNull(activity.findViewById<Button>(R.id.btnOpenGuide))
        assertNotNull(activity.findViewById<GridPaperView>(R.id.gridPaperBg))
        val adId = activity.resources.getIdentifier("adBannerSlot", "id", activity.packageName)
        assertEquals(0, adId)
    }

    @Test
    fun `clicking guide button opens GuideActivity`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        activity.findViewById<Button>(R.id.btnOpenGuide).performClick()
        val nextIntent: Intent = Shadows.shadowOf(activity).nextStartedActivity
        assertEquals(GuideActivity::class.java.name, nextIntent.component?.className)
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
