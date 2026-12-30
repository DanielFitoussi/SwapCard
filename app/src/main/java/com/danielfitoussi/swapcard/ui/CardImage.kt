package com.danielfitoussi.swapcard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// The shape of TCGdex's card images, so an image fills its box.
const val CARD_ASPECT_RATIO = 600f / 825f

// The width of a list thumbnail in the wireframes.
private val ThumbnailWidth = 48.dp

// The official image of a card. Its box keeps one size: empty while loading, with a card icon when
// the image cannot be loaded or the card has none (EXPERIENCE.md, "Official card image").
@Composable
fun CardImage(imageUrl: String?, size: CardImageSize, description: String, modifier: Modifier = Modifier) {
    val address = size.addressOf(imageUrl)
    val emptyBox = MaterialTheme.colorScheme.surfaceVariant
    val icon = painterResource(R.drawable.ic_card_image)
    // Only the icon takes a theme colour, never the card's own picture.
    var showsIcon by remember(address) { mutableStateOf(address == null) }
    AsyncImage(
        model = address,
        contentDescription = description,
        modifier = modifier
            .aspectRatio(CARD_ASPECT_RATIO)
            .clip(MaterialTheme.shapes.medium)
            .background(emptyBox),
        placeholder = remember(emptyBox) { ColorPainter(emptyBox) },
        error = icon,
        fallback = icon,
        onSuccess = { showsIcon = false },
        onError = { showsIcon = true },
        colorFilter = if (showsIcon) ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant) else null
    )
}

// The small image in a list row.
@Composable
fun CardThumbnail(imageUrl: String?, cardName: String, modifier: Modifier = Modifier) {
    CardImage(imageUrl, CardImageSize.Low, description = cardName, modifier = modifier.width(ThumbnailWidth))
}

// A preview has no network, so it shows the icon.
@ThemePreviews
@Composable
private fun CardImagePreview() {
    PreviewSurface {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.l),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
        ) {
            CardThumbnail(imageUrl = null, cardName = "Charizard")
            CardImage(imageUrl = null, CardImageSize.High, description = "Charizard", modifier = Modifier.weight(1f))
        }
    }
}
