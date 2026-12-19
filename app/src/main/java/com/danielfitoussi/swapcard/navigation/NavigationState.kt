package com.danielfitoussi.swapcard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer

// The logged-out stack, one stack per tab, the current tab and the logged-in flag.
class NavigationState(
    currentTab: MutableState<NavKey>,
    loggedIn: MutableState<Boolean>,
    val loggedOutStack: NavBackStack<NavKey>,
    val tabStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    var currentTab: NavKey by currentTab
    var isLoggedIn: Boolean by loggedIn

    val currentStack: NavBackStack<NavKey>
        get() = if (isLoggedIn) tabStacks.getValue(currentTab) else loggedOutStack

    // Only a tab's root screen has the navigation bar.
    val showsNavigationBar: Boolean
        get() = currentStack.last() in tabStacks.keys

    @Composable
    fun toDecoratedEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
        val loggedOut = decoratedEntries(loggedOutStack, entryProvider)
        val tabs = tabStacks.mapValues { (_, stack) -> decoratedEntries(stack, entryProvider) }
        // Feed stays under the other tabs, so Back on their root reaches the Navigator.
        return when {
            !isLoggedIn -> loggedOut
            currentTab == Feed -> tabs.getValue(Feed)
            else -> tabs.getValue(Feed) + tabs.getValue(currentTab)
        }
    }

    @Composable
    private fun decoratedEntries(
        stack: NavBackStack<NavKey>,
        entryProvider: (NavKey) -> NavEntry<NavKey>
    ): List<NavEntry<NavKey>> = rememberDecoratedNavEntries(
        backStack = stack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>()
        ),
        entryProvider = entryProvider
    )
}

@Composable
fun rememberNavigationState(): NavigationState {
    val currentTab = rememberSerializable(serializer = MutableStateSerializer(NavKeySerializer<NavKey>())) {
        mutableStateOf<NavKey>(Feed)
    }
    val loggedIn = rememberSaveable { mutableStateOf(false) }
    val loggedOutStack = rememberNavBackStack(Login)
    val tabStacks = TabKeys.associateWith { rememberNavBackStack(it) }
    return remember { NavigationState(currentTab, loggedIn, loggedOutStack, tabStacks) }
}
