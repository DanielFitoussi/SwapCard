package com.danielfitoussi.swapcard.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun SwapCardApp(factories: ViewModelFactories) {
    val state = rememberNavigationState()
    val navigator = remember(state) { Navigator(state) }
    val sessionViewModel = viewModel { factories.newSessionViewModel() }
    val signedIn by sessionViewModel.isSignedIn.collectAsStateWithLifecycle()
    LaunchedEffect(signedIn) { navigator.follow(signedIn) }
    val provider = entryProvider<NavKey> {
        loggedOutEntries(navigator, factories)
        tabEntries(navigator, factories)
        listingEntries(navigator, factories)
    }

    // After process death the saved stacks can say logged in while nobody is, and after a log out they say so
    // until follow() has run. Until they agree with the session, neither a screen nor the bar is drawn (M1).
    val agreesWithSession = state.isLoggedIn == signedIn

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (agreesWithSession && state.showsNavigationBar) {
                SwapCardNavigationBar(selected = state.currentTab, onSelect = navigator::navigate)
            }
        }
    ) { innerPadding ->
        val entries = state.toDecoratedEntries(provider)
        if (agreesWithSession) {
            NavDisplay(
                entries = entries,
                onBack = { navigator.goBack() },
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            )
        }
    }
}

private data class TabItem(val key: NavKey, @param:StringRes val label: Int, @param:DrawableRes val icon: Int)

private val TabItems = listOf(
    TabItem(Feed, R.string.nav_listings, R.drawable.ic_listings),
    TabItem(MyListings, R.string.nav_my_listings, R.drawable.ic_my_listings),
    TabItem(Profile, R.string.nav_profile, R.drawable.ic_profile)
)

@Composable
private fun SwapCardNavigationBar(selected: NavKey, onSelect: (NavKey) -> Unit) {
    NavigationBar {
        TabItems.forEach { item ->
            NavigationBarItem(
                selected = item.key == selected,
                onClick = { onSelect(item.key) },
                // The label under the icon names the item.
                icon = { Icon(painter = painterResource(item.icon), contentDescription = null) },
                label = { Text(text = stringResource(item.label)) }
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SwapCardNavigationBarPreview() {
    PreviewSurface { SwapCardNavigationBar(selected = Feed, onSelect = {}) }
}
