package com.banphim.ime

import android.view.MotionEvent
import android.view.View
import android.widget.ImageButton
import com.banphim.R
import com.banphim.drawing.BrushSizeSliderView
import com.banphim.drawing.ColorStripView
import com.banphim.drawing.DrawingView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
class DrawingKeyboardServiceTest {
    @Test
    fun `touching drawing view collapses all open sliders`() {
        val service = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root = service.onCreateInputView()

        val btnBg = root.findViewById<View>(R.id.btnBgColor)
        val stripBg = root.findViewById<ColorStripView>(R.id.stripBgColor)
        val btnBrush = root.findViewById<View>(R.id.btnBrushSize)
        val sliderBrush = root.findViewById<BrushSizeSliderView>(R.id.sliderBrushSize)
        val drawingView = root.findViewById<DrawingView>(R.id.drawingView)

        btnBg.performClick()
        assertEquals(View.VISIBLE, stripBg.visibility)

        drawingView.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 50f, 50f, 0))
        assertEquals(View.GONE, stripBg.visibility)

        btnBrush.performClick()
        assertEquals(View.VISIBLE, sliderBrush.visibility)

        drawingView.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 50f, 50f, 0))
        assertEquals(View.GONE, sliderBrush.visibility)
    }

    @Test
    fun `opening pen color closes brush size slider and vice versa`() {
        val service = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root = service.onCreateInputView()

        val btnBrush = root.findViewById<View>(R.id.btnBrushSize)
        val sliderBrush = root.findViewById<BrushSizeSliderView>(R.id.sliderBrushSize)
        val btnPen = root.findViewById<View>(R.id.btnPenColor)
        val stripPen = root.findViewById<ColorStripView>(R.id.stripPenColor)

        btnBrush.performClick()
        assertEquals(View.VISIBLE, sliderBrush.visibility)

        btnPen.performClick()
        assertEquals(View.GONE, sliderBrush.visibility)
        assertEquals(View.VISIBLE, stripPen.visibility)

        btnBrush.performClick()
        assertEquals(View.GONE, stripPen.visibility)
        assertEquals(View.VISIBLE, sliderBrush.visibility)
    }

    @Test
    fun `send on unsupported field preserves strokes and shows toast`() {
        val service = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root = service.onCreateInputView()

        val drawingView = root.findViewById<DrawingView>(R.id.drawingView)
        drawingView.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 10f, 10f, 0))
        drawingView.dispatchTouchEvent(MotionEvent.obtain(0, 10, MotionEvent.ACTION_UP, 30f, 30f, 0))
        assertEquals(1, drawingView.getStrokes().size)

        root.findViewById<View>(R.id.btnSend).performClick()

        assertEquals(1, drawingView.getStrokes().size)
        assertTrue(ShadowToast.shownToastCount() >= 1)
    }

    @Test
    fun `onEvaluateInputViewShown returns true and toolbar controls are present`() {
        val service = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root = service.onCreateInputView()
        assertTrue(service.onEvaluateInputViewShown())
        assertNotNull(root.findViewById<View>(R.id.btnBrushSize))
        assertNotNull(root.findViewById<View>(R.id.btnSend))
    }

    @Test
    fun `clear button is only visible when strokes exist`() {
        val service = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root = service.onCreateInputView()
        val btnClear = root.findViewById<ImageButton>(R.id.btnClear)
        val drawingView = root.findViewById<DrawingView>(R.id.drawingView)

        assertEquals(View.GONE, btnClear.visibility)

        drawingView.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 10f, 10f, 0))
        drawingView.dispatchTouchEvent(MotionEvent.obtain(0, 10, MotionEvent.ACTION_UP, 30f, 30f, 0))
        assertEquals(View.VISIBLE, btnClear.visibility)

        btnClear.performClick()
        assertEquals(View.GONE, btnClear.visibility)
    }

    @Test
    fun `selected pen and canvas colors persist across input view recreation`() {
        val service1 = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root1 = service1.onCreateInputView()
        val stripPen = root1.findViewById<ColorStripView>(R.id.stripPenColor)
        val stripBg = root1.findViewById<ColorStripView>(R.id.stripBgColor)

        stripPen.measure(200, 40)
        stripPen.layout(0, 0, 200, 40)
        stripPen.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 100f, 20f, 0))
        val chosenPen = stripPen.selectedColor

        stripBg.measure(40, 200)
        stripBg.layout(0, 0, 40, 200)
        stripBg.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 20f, 50f, 0))
        val chosenBg = stripBg.selectedColor

        val service2 = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root2 = service2.onCreateInputView()
        val drawingView2 = root2.findViewById<DrawingView>(R.id.drawingView)

        assertEquals(chosenPen, drawingView2.getPenColor())
        assertEquals(chosenBg, drawingView2.getCanvasColor())
    }

    @Test
    fun `switch keyboard button is visible, collapses popups, and handles click and long click`() {
        val service = Robolectric.buildService(DrawingKeyboardService::class.java).create().get()
        val root = service.onCreateInputView()

        val btnSwitch = root.findViewById<ImageButton>(R.id.btnSwitchKeyboard)
        val btnBrush = root.findViewById<View>(R.id.btnBrushSize)
        val sliderBrush = root.findViewById<BrushSizeSliderView>(R.id.sliderBrushSize)

        assertEquals(View.VISIBLE, btnSwitch.visibility)

        btnBrush.performClick()
        assertEquals(View.VISIBLE, sliderBrush.visibility)

        btnSwitch.performClick()
        assertEquals(View.GONE, sliderBrush.visibility)
        assertTrue(btnSwitch.performLongClick())
    }
}
