package com.danielfitoussi.swapcard.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ListingRow(
    cardName: String,
    setAndVersion: String,
    condition: String,
    price: String,
    imageUrl: String,
    openToTrade: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFF3F3FD))
            .padding(12.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
        )
        Column(modifier = Modifier.absolutePadding(left = 16.dp)) {
            Text(
                text = cardName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.height(24.dp),
            )
            Text(text = setAndVersion, fontSize = 14.sp, color = Color.Gray)
            Text(text = "$condition · $price", fontSize = 14.sp)
            if (openToTrade) {
                Text(
                    text = "Open to trade",
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier
                        .background(Color(0xFFE8A317))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
