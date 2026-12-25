package com.danielfitoussi.swapcard.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.MessageCard
import com.danielfitoussi.swapcard.ui.theme.spacing

// DESIGN.md gives pictures a shape and a colour, but no size.
private val PictureSize = 96.dp

// A placeholder until a picture can be picked and stored. It only shows, so it is not clickable.
@Composable
internal fun ProfilePicture(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.profile_picture_description)
    Surface(
        modifier = modifier
            .size(PictureSize)
            .semantics {
                contentDescription = description
                role = Role.Image
            },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {}
}

// A message above the form, which stays usable.
@Composable
internal fun InlineError(text: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.m)
        )
    }
}

@Composable
internal fun ProfileLoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCard(modifier, colors) {
        Text(text = stringResource(R.string.profile_load_error), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}
