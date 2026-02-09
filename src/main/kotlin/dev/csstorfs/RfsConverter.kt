package dev.csstorfs

/**
 * Shared conversion logic for transforming between CSS property declarations
 * and Bootstrap RFS `@include rfs()` mixin syntax.
 */
object RfsConverter {

    val CSS_PATTERN = Regex("""^(\s*)([\w-]+)\s*:\s*(.+?)\s*;?\s*$""")
    val RFS_PATTERN = Regex("""^(\s*)@include\s+rfs\((.+),\s*([\w-]+)\)\s*;?\s*$""")

    /**
     * Converts a single CSS property line to RFS @include syntax.
     * Returns the original line unchanged if:
     * - It doesn't match a CSS property pattern
     * - The property is not in [effectiveProperties] (when provided)
     */
    fun cssToRfs(line: String, effectiveProperties: Set<String>? = null): String {
        val match = CSS_PATTERN.matchEntire(line) ?: return line
        val (indent, property, values) = match.destructured
        if (effectiveProperties != null && property.lowercase() !in effectiveProperties) return line
        return "$indent@include rfs($values, $property);"
    }

    /**
     * Converts a single RFS @include line back to standard CSS syntax.
     * Returns the original line unchanged if it doesn't match the RFS pattern.
     */
    fun rfsToCss(line: String): String {
        val match = RFS_PATTERN.matchEntire(line) ?: return line
        val (indent, values, property) = match.destructured
        return "$indent$property: $values;"
    }

    /**
     * Returns true if any line in the given list contains RFS @include syntax.
     */
    fun containsRfs(lines: List<String>): Boolean {
        return lines.any { it.contains("@include rfs(") }
    }

    /**
     * Converts a CSS line to RFS, skipping lines that are already in RFS format.
     * Used by the file-level action where we only want one-way conversion.
     */
    fun cssToRfsSkippingExisting(line: String, effectiveProperties: Set<String>): String {
        if (RFS_PATTERN.matchEntire(line) != null) return line
        return cssToRfs(line, effectiveProperties)
    }
}
