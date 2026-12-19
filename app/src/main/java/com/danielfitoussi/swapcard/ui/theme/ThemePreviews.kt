package com.danielfitoussi.swapcard.ui.theme

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Font 200%", showBackground = true, fontScale = 2f)
@Preview(name = "Small phone", showBackground = true, widthDp = 320)
@Preview(name = "Tablet", showBackground = true, device = Devices.TABLET)
annotation class ThemePreviews
