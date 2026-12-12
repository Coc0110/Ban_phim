package com.banphim

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectConfigTest {
    @Test
    fun `package and provider constants match spec`() {
        assertEquals("com.cocghe.doodlekeyboard", BuildConfig.APPLICATION_ID)
        assertEquals("com.cocghe.doodlekeyboard.fileprovider", BuildConfig.APPLICATION_ID + ".fileprovider")
        assertEquals(4, BuildConfig.VERSION_CODE)
        assertEquals("1.0.2", BuildConfig.VERSION_NAME)
    }
}
