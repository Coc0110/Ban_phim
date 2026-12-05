package com.banphim.ime

import android.net.Uri
import android.view.inputmethod.EditorInfo
import androidx.core.view.inputmethod.EditorInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StickerCommitterTest {
    @Test
    fun `supportsPng returns true when editor accepts image png or wildcard`() {
        val infoPng = EditorInfo().apply {
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/png"))
        }
        val infoWild = EditorInfo().apply {
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/*"))
        }
        val infoNone = EditorInfo()

        assertTrue(StickerCommitter.supportsPng(infoPng))
        assertTrue(StickerCommitter.supportsPng(infoWild))
        assertFalse(StickerCommitter.supportsPng(infoNone))
    }

    @Test
    fun `preferredMimeType prefers webp over png when supported`() {
        val infoBoth = EditorInfo().apply {
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/png", "image/webp"))
        }
        val infoPngOnly = EditorInfo().apply {
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/png"))
        }
        val infoWild = EditorInfo().apply {
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/*"))
        }
        val infoNone = EditorInfo()

        assertEquals("image/webp", StickerCommitter.preferredMimeType(infoBoth))
        assertEquals("image/png", StickerCommitter.preferredMimeType(infoPngOnly))
        assertEquals("image/webp", StickerCommitter.preferredMimeType(infoWild))
        assertNull(StickerCommitter.preferredMimeType(infoNone))
    }

    @Test
    fun `preferredMimeType chooses webp for Messenger when supported`() {
        val messengerInfo = EditorInfo().apply {
            packageName = "com.facebook.orca"
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/png", "image/webp", "image/gif"))
        }
        assertEquals("image/webp", StickerCommitter.preferredMimeType(messengerInfo))
    }

    @Test
    fun `preferredMimeType chooses explicit sticker mime over plain webp`() {
        val info = EditorInfo().apply {
            packageName = "com.whatsapp"
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/webp", "image/webp.wasticker", "image/png"))
        }
        assertEquals("image/webp.wasticker", StickerCommitter.preferredMimeType(info))
    }

    @Test
    fun `preferredMimeType chooses gif for Instagram and TikTok when gif accepted`() {
        val instaBoth = EditorInfo().apply {
            packageName = "com.instagram.android"
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/webp", "image/png", "image/gif"))
        }
        val tiktokWild = EditorInfo().apply {
            packageName = "com.ss.android.ugc.trill"
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/*"))
        }
        val tiktokNoGif = EditorInfo().apply {
            packageName = "com.zhiliaoapp.musically"
            EditorInfoCompat.setContentMimeTypes(this, arrayOf("image/webp", "image/png"))
        }

        assertEquals("image/gif", StickerCommitter.preferredMimeType(instaBoth))
        assertEquals("image/gif", StickerCommitter.preferredMimeType(tiktokWild))
        assertEquals("image/webp", StickerCommitter.preferredMimeType(tiktokNoGif))
    }

    @Test
    fun `commitSticker returns false when inputConnection is null or unsupported`() {
        val uri = Uri.parse("content://com.banphim.fileprovider/stickers/test.png")
        assertFalse(StickerCommitter.commitSticker(null, EditorInfo(), uri, "image/png"))
    }
}
