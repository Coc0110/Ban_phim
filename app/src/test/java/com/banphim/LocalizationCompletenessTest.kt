package com.banphim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocalizationCompletenessTest {

    private val expectedLocales = listOf(
        "values",
        "values-vi",
        "values-in",
        "values-th",
        "values-ms",
        "values-tl",
        "values-ja",
        "values-ko",
        "values-zh-rCN",
        "values-es",
        "values-pt-rBR",
        "values-hi"
    )

    private fun resDir(): File =
        listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }

    private fun parseStrings(file: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val map = linkedMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val node = nodes.item(i)
            val name = node.attributes.getNamedItem("name").nodeValue
            map[name] = node.textContent
        }
        return map
    }

    @Test
    fun `all 12 locales define every string key cleanly and default is English`() {
        val res = resDir()
        val baseFile = File(res, "values/strings.xml")
        assertTrue("Missing base strings.xml", baseFile.isFile)
        val baseStrings = parseStrings(baseFile)
        assertTrue("Base strings.xml should not be empty", baseStrings.isNotEmpty())

        val vietnamesePattern = Regex("[\\u00C0-\\u1EF9]")
        for ((key, value) in baseStrings) {
            assertFalse(
                "Default values/strings.xml key '$key' must be English, found non-ASCII diacritic: $value",
                vietnamesePattern.containsMatchIn(value)
            )
        }

        for (folder in expectedLocales) {
            val file = File(res, "$folder/strings.xml")
            assertTrue("Missing locale file: $folder/strings.xml", file.isFile)
            val localized = parseStrings(file)
            assertEquals("Key mismatch in $folder/strings.xml", baseStrings.keys, localized.keys)
            for ((key, value) in localized) {
                assertTrue("Blank string '$key' in $folder/strings.xml", value.isNotBlank())
            }
        }
    }
}
