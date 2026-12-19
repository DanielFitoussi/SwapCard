package com.danielfitoussi.swapcard.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.File

class ColorSchemeTest {
    @Test
    fun t8_1_lightScheme_matchesExport() {
        assertMatchesExport("light", LightColorScheme)
    }

    @Test
    fun t8_1_darkScheme_matchesExport() {
        assertMatchesExport("dark", DarkColorScheme)
    }

    private fun assertMatchesExport(name: String, scheme: ColorScheme) {
        // shadow is in the export, but ColorScheme has no slot for it.
        val expected = exportedRoles(name) - "shadow"
        val actual = roles(scheme).mapValues { (_, color) -> color.toHex() }
        assertEquals(expected.toSortedMap(), actual.toSortedMap())
    }

    // Unit tests run from app/.
    private fun exportedRoles(name: String): Map<String, String> {
        val json = File("../docs/ux/material-theme.json").readText()
        val block = Regex(""""$name"\s*:\s*\{([^}]*)\}""").find(json)
        assertNotNull("no \"$name\" scheme in the export", block)
        return Regex(""""(\w+)"\s*:\s*"(#[0-9A-Fa-f]{6})"""")
            .findAll(block?.groupValues?.get(1).orEmpty())
            .associate { it.groupValues[1] to it.groupValues[2].uppercase() }
    }

    private fun Color.toHex() = "#%06X".format(toArgb() and 0xFFFFFF)

    private fun roles(scheme: ColorScheme): Map<String, Color> =
        accentRoles(scheme) + fixedRoles(scheme) + surfaceRoles(scheme)

    private fun accentRoles(scheme: ColorScheme) = with(scheme) {
        mapOf(
            "primary" to primary,
            "onPrimary" to onPrimary,
            "primaryContainer" to primaryContainer,
            "onPrimaryContainer" to onPrimaryContainer,
            "inversePrimary" to inversePrimary,
            "secondary" to secondary,
            "onSecondary" to onSecondary,
            "secondaryContainer" to secondaryContainer,
            "onSecondaryContainer" to onSecondaryContainer,
            "tertiary" to tertiary,
            "onTertiary" to onTertiary,
            "tertiaryContainer" to tertiaryContainer,
            "onTertiaryContainer" to onTertiaryContainer,
            "error" to error,
            "onError" to onError,
            "errorContainer" to errorContainer,
            "onErrorContainer" to onErrorContainer
        )
    }

    private fun fixedRoles(scheme: ColorScheme) = with(scheme) {
        mapOf(
            "primaryFixed" to primaryFixed,
            "primaryFixedDim" to primaryFixedDim,
            "onPrimaryFixed" to onPrimaryFixed,
            "onPrimaryFixedVariant" to onPrimaryFixedVariant,
            "secondaryFixed" to secondaryFixed,
            "secondaryFixedDim" to secondaryFixedDim,
            "onSecondaryFixed" to onSecondaryFixed,
            "onSecondaryFixedVariant" to onSecondaryFixedVariant,
            "tertiaryFixed" to tertiaryFixed,
            "tertiaryFixedDim" to tertiaryFixedDim,
            "onTertiaryFixed" to onTertiaryFixed,
            "onTertiaryFixedVariant" to onTertiaryFixedVariant
        )
    }

    private fun surfaceRoles(scheme: ColorScheme) = with(scheme) {
        mapOf(
            "background" to background,
            "onBackground" to onBackground,
            "surface" to surface,
            "onSurface" to onSurface,
            "surfaceVariant" to surfaceVariant,
            "onSurfaceVariant" to onSurfaceVariant,
            "surfaceTint" to surfaceTint,
            "inverseSurface" to inverseSurface,
            "inverseOnSurface" to inverseOnSurface,
            "outline" to outline,
            "outlineVariant" to outlineVariant,
            "scrim" to scrim,
            "surfaceDim" to surfaceDim,
            "surfaceBright" to surfaceBright,
            "surfaceContainerLowest" to surfaceContainerLowest,
            "surfaceContainerLow" to surfaceContainerLow,
            "surfaceContainer" to surfaceContainer,
            "surfaceContainerHigh" to surfaceContainerHigh,
            "surfaceContainerHighest" to surfaceContainerHighest
        )
    }
}
