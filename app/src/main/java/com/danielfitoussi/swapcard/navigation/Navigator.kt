package com.danielfitoussi.swapcard.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

// The only class that changes the back stacks. The back rules are docs/navigation.md section 4.
class Navigator(private val state: NavigationState) {

    // A tab's key switches to that tab; any other key is pushed on the current stack.
    fun navigate(key: NavKey) {
        if (key in state.tabStacks) switchTab(key) else state.currentStack.add(key)
    }

    fun goBack() {
        val stack = state.currentStack
        if (stack.size > 1) {
            stack.removeLastOrNull()
        } else if (state.isLoggedIn) {
            switchTab(Feed)
        }
    }

    // Pops a screen that is done, for example after a save. Nothing happens once it is no longer on top.
    fun close(key: NavKey) {
        if (state.currentStack.lastOrNull() == key) goBack()
    }

    // The session is the truth and this brings the stacks into line with it. When they already agree, for
    // example after a rotation, nothing changes.
    fun follow(signedIn: Boolean) {
        if (signedIn == state.isLoggedIn) return
        if (signedIn) showLoggedIn() else showLoggedOut()
    }

    // After log in or sign up.
    fun showLoggedIn() {
        resetAll()
        state.isLoggedIn = true
    }

    // After log out, or when the session ends.
    fun showLoggedOut() {
        resetAll()
        state.isLoggedIn = false
    }

    // Lands on the My listings root with the screens above it gone, for example after publishing.
    fun showMyListings() {
        state.currentStack.resetToRoot()
        switchTab(MyListings)
    }

    // The tab that is left goes back to its root.
    private fun switchTab(tab: NavKey) {
        if (tab == state.currentTab) return
        state.currentStack.resetToRoot()
        state.currentTab = tab
    }

    private fun resetAll() {
        state.loggedOutStack.resetToRoot()
        state.tabStacks.values.forEach { it.resetToRoot() }
        state.currentTab = Feed
    }

    private fun NavBackStack<NavKey>.resetToRoot() {
        while (size > 1) removeLastOrNull()
    }
}
