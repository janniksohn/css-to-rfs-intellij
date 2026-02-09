package dev.csstorfs

import org.junit.Assert.*
import org.junit.Test

class RfsConverterTest {

    // CSS to RFS conversion
    @Test
    fun `cssToRfs converts simple property`() {
        assertEquals(
            "  @include rfs(1.25rem, padding);",
            RfsConverter.cssToRfs("  padding: 1.25rem;")
        )
    }

    @Test
    fun `cssToRfs converts property with multiple values`() {
        assertEquals(
            "  @include rfs(10px 20px 30px, margin);",
            RfsConverter.cssToRfs("  margin: 10px 20px 30px;")
        )
    }

    @Test
    fun `cssToRfs preserves indentation`() {
        assertEquals(
            "    @include rfs(2rem, padding-top);",
            RfsConverter.cssToRfs("    padding-top: 2rem;")
        )
    }

    @Test
    fun `cssToRfs handles no indentation`() {
        assertEquals(
            "@include rfs(1rem, gap);",
            RfsConverter.cssToRfs("gap: 1rem;")
        )
    }

    @Test
    fun `cssToRfs handles tab indentation`() {
        assertEquals(
            "\t@include rfs(1rem, gap);",
            RfsConverter.cssToRfs("\tgap: 1rem;")
        )
    }

    @Test
    fun `cssToRfs handles line without semicolon`() {
        assertEquals(
            "  @include rfs(1rem, padding);",
            RfsConverter.cssToRfs("  padding: 1rem")
        )
    }

    @Test
    fun `cssToRfs returns non-matching line unchanged`() {
        val line = "  .my-class {"
        assertEquals(line, RfsConverter.cssToRfs(line))
    }

    @Test
    fun `cssToRfs returns empty line unchanged`() {
        assertEquals("", RfsConverter.cssToRfs(""))
    }

    @Test
    fun `cssToRfs returns comment line unchanged`() {
        val line = "  /* this is a comment */"
        assertEquals(line, RfsConverter.cssToRfs(line))
    }

    @Test
    fun `cssToRfs returns closing brace unchanged`() {
        assertEquals("}", RfsConverter.cssToRfs("}"))
    }

    // CSS to RFS with effective properties filter
    @Test
    fun `cssToRfs with filter converts matching property`() {
        val props = setOf("padding", "margin")
        assertEquals(
            "  @include rfs(1rem, padding);",
            RfsConverter.cssToRfs("  padding: 1rem;", props)
        )
    }

    @Test
    fun `cssToRfs with filter skips non-matching property`() {
        val props = setOf("padding", "margin")
        assertEquals(
            "  font-size: 1.25rem;",
            RfsConverter.cssToRfs("  font-size: 1.25rem;", props)
        )
    }

    @Test
    fun `cssToRfs with null filter converts all properties`() {
        assertEquals(
            "  @include rfs(1.25rem, font-size);",
            RfsConverter.cssToRfs("  font-size: 1.25rem;", null)
        )
    }

    @Test
    fun `cssToRfs with empty filter skips all properties`() {
        assertEquals(
            "  padding: 1rem;",
            RfsConverter.cssToRfs("  padding: 1rem;", emptySet())
        )
    }

    @Test
    fun `cssToRfs filter is case-insensitive`() {
        val props = setOf("padding-top")
        assertEquals(
            "  @include rfs(1rem, padding-top);",
            RfsConverter.cssToRfs("  padding-top: 1rem;", props)
        )
    }

    // RFS to CSS conversion
    @Test
    fun `rfsToCss converts simple rfs include`() {
        assertEquals(
            "  padding: 1.25rem;",
            RfsConverter.rfsToCss("  @include rfs(1.25rem, padding);")
        )
    }

    @Test
    fun `rfsToCss converts rfs with multiple values`() {
        assertEquals(
            "  margin: 10px 20px 30px;",
            RfsConverter.rfsToCss("  @include rfs(10px 20px 30px, margin);")
        )
    }

    @Test
    fun `rfsToCss preserves indentation`() {
        assertEquals(
            "    gap: 2rem;",
            RfsConverter.rfsToCss("    @include rfs(2rem, gap);")
        )
    }

    @Test
    fun `rfsToCss handles no semicolon`() {
        assertEquals(
            "  padding: 1rem;",
            RfsConverter.rfsToCss("  @include rfs(1rem, padding)")
        )
    }

    @Test
    fun `rfsToCss returns non-matching line unchanged`() {
        val line = "  color: red;"
        assertEquals(line, RfsConverter.rfsToCss(line))
    }

    @Test
    fun `rfsToCss returns empty line unchanged`() {
        assertEquals("", RfsConverter.rfsToCss(""))
    }

    // containsRfs detection
    @Test
    fun `containsRfs returns true when rfs present`() {
        val lines = listOf(
            "  padding: 1rem;",
            "  @include rfs(1.25rem, font-size);",
            "  margin: 0;"
        )
        assertTrue(RfsConverter.containsRfs(lines))
    }

    @Test
    fun `containsRfs returns false when no rfs present`() {
        val lines = listOf(
            "  padding: 1rem;",
            "  margin: 0;"
        )
        assertFalse(RfsConverter.containsRfs(lines))
    }

    @Test
    fun `containsRfs returns false for empty list`() {
        assertFalse(RfsConverter.containsRfs(emptyList()))
    }

    // cssToRfsSkippingExisting
    @Test
    fun `cssToRfsSkippingExisting converts css line`() {
        val props = setOf("padding")
        assertEquals(
            "  @include rfs(1rem, padding);",
            RfsConverter.cssToRfsSkippingExisting("  padding: 1rem;", props)
        )
    }

    @Test
    fun `cssToRfsSkippingExisting skips already-converted rfs line`() {
        val props = setOf("padding")
        val line = "  @include rfs(1rem, padding);"
        assertEquals(line, RfsConverter.cssToRfsSkippingExisting(line, props))
    }

    @Test
    fun `cssToRfsSkippingExisting skips non-matching property`() {
        val props = setOf("padding")
        val line = "  font-size: 1.25rem;"
        assertEquals(line, RfsConverter.cssToRfsSkippingExisting(line, props))
    }

    @Test
    fun `cssToRfsSkippingExisting passes through non-css lines`() {
        val props = setOf("padding")
        assertEquals("}", RfsConverter.cssToRfsSkippingExisting("}", props))
        assertEquals("", RfsConverter.cssToRfsSkippingExisting("", props))
        assertEquals("  .foo {", RfsConverter.cssToRfsSkippingExisting("  .foo {", props))
    }

    // Roundtrip tests
    @Test
    fun `roundtrip css to rfs and back`() {
        val original = "  padding: 1.25rem;"
        val rfs = RfsConverter.cssToRfs(original)
        val backToCss = RfsConverter.rfsToCss(rfs)
        assertEquals(original, backToCss)
    }

    @Test
    fun `roundtrip rfs to css and back`() {
        val original = "  @include rfs(10px 20px, margin);"
        val css = RfsConverter.rfsToCss(original)
        val backToRfs = RfsConverter.cssToRfs(css)
        assertEquals(original, backToRfs)
    }

    @Test
    fun `roundtrip preserves complex values`() {
        val original = "  padding: calc(1rem + 10px);"
        val rfs = RfsConverter.cssToRfs(original)
        assertEquals("  @include rfs(calc(1rem + 10px), padding);", rfs)
        val back = RfsConverter.rfsToCss(rfs)
        assertEquals(original, back)
    }

    // Edge cases
    @Test
    fun `handles property with hyphens`() {
        assertEquals(
            "  @include rfs(1rem, padding-inline-start);",
            RfsConverter.cssToRfs("  padding-inline-start: 1rem;")
        )
    }

    @Test
    fun `handles value with commas inside rfs`() {
        // RFS pattern should match the property after the last comma
        val line = "  @include rfs(clamp(1rem, 2vw, 3rem), padding);"
        val result = RfsConverter.rfsToCss(line)
        assertEquals("  padding: clamp(1rem, 2vw, 3rem);", result)
    }

    @Test
    fun `handles extra whitespace in css line`() {
        assertEquals(
            "  @include rfs(1rem, padding);",
            RfsConverter.cssToRfs("  padding  :  1rem  ;  ")
        )
    }

    @Test
    fun `multiline conversion preserves line structure`() {
        val input = listOf(
            "  padding: 1rem;",
            "  color: red;",
            "  margin: 2rem;"
        )
        val props = setOf("padding", "margin")
        val result = input.map { RfsConverter.cssToRfs(it, props) }
        assertEquals("  @include rfs(1rem, padding);", result[0])
        assertEquals("  color: red;", result[1])
        assertEquals("  @include rfs(2rem, margin);", result[2])
    }
}
