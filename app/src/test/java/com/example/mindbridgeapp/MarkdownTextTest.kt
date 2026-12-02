package com.example.mindbridgeapp

import androidx.compose.ui.graphics.Color
import com.example.mindbridgeapp.core.ui.text.parseInlineMarkdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MarkdownTextTest {

    @Test
    fun parseInlineMarkdown_stripsRawBoldItalicAndCodeMarkers() {
        val rendered = parseInlineMarkdown("Focus on **Normalization**, *indexing*, and `BCNF`.", Color.White).text
        assertEquals("Focus on Normalization, indexing, and BCNF.", rendered)
        assertFalse(rendered.contains("**"))
        assertFalse(rendered.contains("`"))
    }
}
