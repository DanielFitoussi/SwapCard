package com.danielfitoussi.swapcard.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class TypeAndShapeTest {
    // extra_: T8.4 is about screens having no hard-coded values; this checks the type scale itself.
    @Test
    fun extra_typography_matchesDesign() {
        // Unit tests run from app/. Columns: role, size, line height, weight.
        val row = Regex("""\| `(\w+)` \| (\d+) \| (\d+) \| (\d+) \|""")
        val rows = row.findAll(File("../docs/ux/DESIGN.md").readText()).toList()
        val styles = styles(Typography)
        assertEquals(rows.map { it.groupValues[1] }.toSet(), styles.keys)
        rows.forEach { match ->
            val (role, size, lineHeight, weight) = match.destructured
            val style = styles.getValue(role)
            assertEquals("$role size", size.toInt().sp, style.fontSize)
            assertEquals("$role line height", lineHeight.toInt().sp, style.lineHeight)
            assertEquals("$role weight", weight.toInt(), style.fontWeight?.weight)
        }
    }

    // extra_: no check id covers the corner radii.
    @Test
    fun extra_shapes_matchDesign() {
        val expected = listOf(4, 8, 12, 16, 28).map { RoundedCornerShape(it.dp) }
        val actual = with(Shapes) { listOf(extraSmall, small, medium, large, extraLarge) }
        assertEquals(expected, actual)
    }

    // extra_: no check id covers the spacing steps.
    @Test
    fun extra_spacing_matchesDesign() {
        val expected = listOf(4, 8, 12, 16, 24, 32).map { it.dp }
        val actual = with(Spacing()) { listOf(xs, s, m, l, xl, xxl) }
        assertEquals(expected, actual)
    }

    private fun styles(type: Typography): Map<String, TextStyle> = with(type) {
        mapOf(
            "displayLarge" to displayLarge,
            "displayMedium" to displayMedium,
            "displaySmall" to displaySmall,
            "headlineLarge" to headlineLarge,
            "headlineMedium" to headlineMedium,
            "headlineSmall" to headlineSmall,
            "titleLarge" to titleLarge,
            "titleMedium" to titleMedium,
            "titleSmall" to titleSmall,
            "bodyLarge" to bodyLarge,
            "bodyMedium" to bodyMedium,
            "bodySmall" to bodySmall,
            "labelLarge" to labelLarge,
            "labelMedium" to labelMedium,
            "labelSmall" to labelSmall
        )
    }
}
