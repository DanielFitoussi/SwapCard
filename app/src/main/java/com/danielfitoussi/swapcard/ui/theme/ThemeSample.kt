package com.danielfitoussi.swapcard.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R

// A temporary screen that shows the theme. Step 3.2 replaces it.
@Composable
fun ThemeSample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xl)
    ) {
        ColorSamples()
        TypeSamples()
        ShapeSamples()
    }
}

@Composable
private fun ColorSamples() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
        Swatch(R.string.theme_sample_primary, colors.primary, colors.onPrimary)
        Swatch(R.string.theme_sample_primary_container, colors.primaryContainer, colors.onPrimaryContainer)
        Swatch(R.string.theme_sample_secondary_container, colors.secondaryContainer, colors.onSecondaryContainer)
        Swatch(R.string.theme_sample_tertiary_container, colors.tertiaryContainer, colors.onTertiaryContainer)
        Swatch(R.string.theme_sample_error_container, colors.errorContainer, colors.onErrorContainer)
        Swatch(R.string.theme_sample_surface_container, colors.surfaceContainer, colors.onSurface)
    }
}

@Composable
private fun TypeSamples() {
    val type = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
        TypeSample(R.string.theme_sample_headline_small, type.headlineSmall)
        TypeSample(R.string.theme_sample_title_large, type.titleLarge)
        TypeSample(R.string.theme_sample_title_medium, type.titleMedium)
        TypeSample(R.string.theme_sample_body_large, type.bodyLarge)
        TypeSample(R.string.theme_sample_body_medium, type.bodyMedium)
        TypeSample(R.string.theme_sample_label_large, type.labelLarge)
    }
}

@Composable
private fun ShapeSamples() {
    val shapes = MaterialTheme.shapes
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
        ShapeSample(R.string.theme_sample_shape_extra_small, shapes.extraSmall)
        ShapeSample(R.string.theme_sample_shape_small, shapes.small)
        ShapeSample(R.string.theme_sample_shape_medium, shapes.medium)
        ShapeSample(R.string.theme_sample_shape_large, shapes.large)
        ShapeSample(R.string.theme_sample_shape_extra_large, shapes.extraLarge)
    }
}

@ThemePreviews
@Composable
private fun ThemeSamplePreview() {
    SamplePreview { ThemeSample() }
}

@ThemePreviews
@Composable
private fun ColorSamplesPreview() {
    SamplePreview { ColorSamples() }
}

@ThemePreviews
@Composable
private fun TypeSamplesPreview() {
    SamplePreview { TypeSamples() }
}

@ThemePreviews
@Composable
private fun ShapeSamplesPreview() {
    SamplePreview { ShapeSamples() }
}
