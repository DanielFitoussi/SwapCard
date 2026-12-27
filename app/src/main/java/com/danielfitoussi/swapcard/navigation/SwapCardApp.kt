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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.auth.LoginEvent
import com.danielfitoussi.swapcard.auth.LoginScreen
import com.danielfitoussi.swapcard.auth.SignUpScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun SwapCardApp(factories: ViewModelFactories) {
    val state = rememberNavigationState()
    val navigator = remember(state) { Navigator(state) }
    val provider = entryProvider<NavKey> {
        loggedOutEntries(navigator)
        tabEntries(navigator, factories)
        listingEntries(navigator, factories)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (state.showsNavigationBar) {
                SwapCardNavigationBar(selected = state.currentTab, onSelect = navigator::navigate)
            }
        }
    ) { innerPadding ->
        NavDisplay(
            entries = state.toDecoratedEntries(provider),
            onBack = { navigator.goBack() },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}

private fun EntryProviderScope<NavKey>.loggedOutEntries(navigator: Navigator) {
    entry<Login> {
        LoginScreen(onEvent = { event ->
            when (event) {
                LoginEvent.LogIn -> navigator.showLoggedIn()
                LoginEvent.CreateAccount -> navigator.navigate(SignUp)
            }
        })
    }
    entry<SignUp> {
        SignUpScreen(onEvent = { navigator.showLoggedIn() })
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
