package com.danielfitoussi.swapcard.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import com.danielfitoussi.swapcard.R

// The parts of ThemeSample. Step 3.2 replaces them with it.
@Composable
internal fun Swatch(@StringRes label: Int, container: Color, content: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = container,
        contentColor = content
    ) {
        Text(text = stringResource(label), modifier = Modifier.padding(MaterialTheme.spacing.m))
    }
}

@Composable
internal fun TypeSample(@StringRes label: Int, style: TextStyle) {
    Text(text = stringResource(label), style = style)
}

@Composable
internal fun ShapeSample(@StringRes label: Int, shape: Shape) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Text(text = stringResource(label), modifier = Modifier.padding(MaterialTheme.spacing.l))
    }
}

// Dynamic color is off in the previews, so that they show our own schemes.
@Composable
internal fun SamplePreview(content: @Composable () -> Unit) {
    SwapCardTheme(dynamicColor = false) {
        Surface(content = content)
    }
}

@ThemePreviews
@Composable
private fun SwatchPreview() {
    SamplePreview {
        Swatch(
            R.string.theme_sample_primary,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onPrimary
        )
    }
}

@ThemePreviews
@Composable
private fun TypeSamplePreview() {
    SamplePreview { TypeSample(R.string.theme_sample_body_large, MaterialTheme.typography.bodyLarge) }
}

@ThemePreviews
@Composable
private fun ShapeSamplePreview() {
    SamplePreview { ShapeSample(R.string.theme_sample_shape_medium, MaterialTheme.shapes.medium) }
}
