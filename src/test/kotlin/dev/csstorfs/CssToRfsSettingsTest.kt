package dev.csstorfs

import org.junit.Assert.*
import org.junit.Test

class CssToRfsSettingsTest {

    @Test
    fun `default properties include all padding variants`() {
        val defaults = CssToRfsSettings.DEFAULT_PROPERTIES
        assertTrue(defaults.contains("padding"))
        assertTrue(defaults.contains("padding-top"))
        assertTrue(defaults.contains("padding-right"))
        assertTrue(defaults.contains("padding-bottom"))
        assertTrue(defaults.contains("padding-left"))
        assertTrue(defaults.contains("padding-inline"))
        assertTrue(defaults.contains("padding-inline-start"))
        assertTrue(defaults.contains("padding-inline-end"))
        assertTrue(defaults.contains("padding-block"))
        assertTrue(defaults.contains("padding-block-start"))
        assertTrue(defaults.contains("padding-block-end"))
    }

    @Test
    fun `default properties include all margin variants`() {
        val defaults = CssToRfsSettings.DEFAULT_PROPERTIES
        assertTrue(defaults.contains("margin"))
        assertTrue(defaults.contains("margin-top"))
        assertTrue(defaults.contains("margin-right"))
        assertTrue(defaults.contains("margin-bottom"))
        assertTrue(defaults.contains("margin-left"))
        assertTrue(defaults.contains("margin-inline"))
        assertTrue(defaults.contains("margin-inline-start"))
        assertTrue(defaults.contains("margin-inline-end"))
        assertTrue(defaults.contains("margin-block"))
        assertTrue(defaults.contains("margin-block-start"))
        assertTrue(defaults.contains("margin-block-end"))
    }

    @Test
    fun `default properties include gap variants`() {
        val defaults = CssToRfsSettings.DEFAULT_PROPERTIES
        assertTrue(defaults.contains("gap"))
        assertTrue(defaults.contains("row-gap"))
        assertTrue(defaults.contains("column-gap"))
    }

    @Test
    fun `default properties do not include non-spacing properties`() {
        val defaults = CssToRfsSettings.DEFAULT_PROPERTIES
        assertFalse(defaults.contains("font-size"))
        assertFalse(defaults.contains("width"))
        assertFalse(defaults.contains("height"))
        assertFalse(defaults.contains("color"))
        assertFalse(defaults.contains("border"))
    }

    @Test
    fun `state defaults to empty lists`() {
        val state = CssToRfsSettings.State()
        assertTrue(state.additionalProperties.isEmpty())
        assertTrue(state.excludedProperties.isEmpty())
    }

    @Test
    fun `getEffectiveProperties returns defaults when no customization`() {
        val settings = CssToRfsSettings()
        val effective = settings.getEffectiveProperties()
        assertEquals(CssToRfsSettings.DEFAULT_PROPERTIES, effective)
    }

    @Test
    fun `getEffectiveProperties includes additional properties`() {
        val settings = CssToRfsSettings()
        settings.additionalProperties = listOf("font-size", "width")
        val effective = settings.getEffectiveProperties()
        assertTrue(effective.contains("font-size"))
        assertTrue(effective.contains("width"))
        // Defaults still present
        assertTrue(effective.contains("padding"))
        assertTrue(effective.contains("margin"))
    }

    @Test
    fun `getEffectiveProperties excludes excluded properties`() {
        val settings = CssToRfsSettings()
        settings.excludedProperties = listOf("gap", "row-gap")
        val effective = settings.getEffectiveProperties()
        assertFalse(effective.contains("gap"))
        assertFalse(effective.contains("row-gap"))
        // Other defaults still present
        assertTrue(effective.contains("padding"))
        assertTrue(effective.contains("column-gap"))
    }

    @Test
    fun `getEffectiveProperties handles both additional and excluded`() {
        val settings = CssToRfsSettings()
        settings.additionalProperties = listOf("font-size")
        settings.excludedProperties = listOf("padding", "margin")
        val effective = settings.getEffectiveProperties()
        assertTrue(effective.contains("font-size"))
        assertFalse(effective.contains("padding"))
        assertFalse(effective.contains("margin"))
        // Sub-variants still present
        assertTrue(effective.contains("padding-top"))
        assertTrue(effective.contains("margin-top"))
    }

    @Test
    fun `getEffectiveProperties trims and lowercases additional`() {
        val settings = CssToRfsSettings()
        settings.additionalProperties = listOf("  Font-Size  ", "WIDTH")
        val effective = settings.getEffectiveProperties()
        assertTrue(effective.contains("font-size"))
        assertTrue(effective.contains("width"))
    }

    @Test
    fun `getEffectiveProperties trims and lowercases excluded`() {
        val settings = CssToRfsSettings()
        settings.excludedProperties = listOf("  GAP  ", " Row-Gap ")
        val effective = settings.getEffectiveProperties()
        assertFalse(effective.contains("gap"))
        assertFalse(effective.contains("row-gap"))
    }

    @Test
    fun `getEffectiveProperties ignores blank entries`() {
        val settings = CssToRfsSettings()
        settings.additionalProperties = listOf("", "  ", "font-size")
        settings.excludedProperties = listOf("", "  ", "gap")
        val effective = settings.getEffectiveProperties()
        assertTrue(effective.contains("font-size"))
        assertFalse(effective.contains("gap"))
        // Blank strings should not be in the set
        assertFalse(effective.contains(""))
    }

    @Test
    fun `excluding an additional property cancels it out`() {
        val settings = CssToRfsSettings()
        settings.additionalProperties = listOf("font-size")
        settings.excludedProperties = listOf("font-size")
        val effective = settings.getEffectiveProperties()
        assertFalse(effective.contains("font-size"))
    }

    @Test
    fun `loadState replaces current state`() {
        val settings = CssToRfsSettings()
        val newState = CssToRfsSettings.State(
            additionalProperties = mutableListOf("font-size"),
            excludedProperties = mutableListOf("gap")
        )
        settings.loadState(newState)
        assertEquals(listOf("font-size"), settings.additionalProperties)
        assertEquals(listOf("gap"), settings.excludedProperties)
    }

    @Test
    fun `getState returns current state`() {
        val settings = CssToRfsSettings()
        settings.additionalProperties = listOf("font-size")
        settings.excludedProperties = listOf("gap")
        val state = settings.state
        assertEquals(listOf("font-size"), state.additionalProperties)
        assertEquals(listOf("gap"), state.excludedProperties)
    }
}
