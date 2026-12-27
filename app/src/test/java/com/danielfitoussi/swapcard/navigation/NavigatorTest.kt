package com.danielfitoussi.swapcard.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {

    private val state = NavigationState(
        currentTab = mutableStateOf<NavKey>(Feed),
        loggedIn = mutableStateOf(false),
        loggedOutStack = NavBackStack<NavKey>(Login),
        tabStacks = TabKeys.associateWith { NavBackStack(it) }
    )
    private val navigator = Navigator(state)

    private fun logInAndOpen(vararg keys: NavKey) {
        navigator.showLoggedIn()
        keys.forEach(navigator::navigate)
    }

    private fun assertStack(vararg keys: NavKey) {
        assertEquals(keys.toList(), state.currentStack.toList())
    }

    private fun assertAllTabsAtRoot() {
        state.tabStacks.forEach { (root, stack) -> assertEquals(listOf(root), stack.toList()) }
    }

    @Test
    fun extra_logIn_leavesOnlyFeed() {
        navigator.showLoggedIn()

        assertStack(Feed)
        assertEquals(listOf<NavKey>(Login), state.loggedOutStack.toList())
        assertAllTabsAtRoot()
    }

    @Test
    fun extra_signUp_leavesOnlyFeed() {
        navigator.navigate(SignUp)

        navigator.showLoggedIn()

        assertStack(Feed)
        assertEquals(listOf<NavKey>(Login), state.loggedOutStack.toList())
    }

    @Test
    fun c4_1_logOut_showsOnlyLogin() {
        logInAndOpen(Profile)

        navigator.showLoggedOut()

        assertStack(Login)
        assertFalse(state.showsNavigationBar)
    }

    @Test
    fun c4_2_backAfterLogOut_showsNoListing() {
        logInAndOpen(ListingDetails("a"))
        navigator.showLoggedOut()

        navigator.goBack()

        assertStack(Login)
        assertAllTabsAtRoot()
    }

    @Test
    fun t3_1_openListing_keepsItsId() {
        logInAndOpen(ListingDetails("abc123"))

        assertEquals(ListingDetails("abc123"), state.currentStack.last())
    }

    @Test
    fun extra_backOnSignUp_showsLogin() {
        navigator.navigate(SignUp)

        navigator.goBack()

        assertStack(Login)
    }

    @Test
    fun extra_backOnLogin_changesNothing() {
        navigator.goBack()

        assertStack(Login)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun extra_backOnFeed_changesNothing() {
        logInAndOpen()

        navigator.goBack()

        assertStack(Feed)
        assertTrue(state.isLoggedIn)
    }

    @Test
    fun extra_backOnListingDetails_showsOpener() {
        logInAndOpen(MyListings, ListingDetails("a"))

        navigator.goBack()

        assertStack(MyListings)
    }

    @Test
    fun extra_backOnCreateListing_showsOpener() {
        logInAndOpen(CreateListing)

        navigator.goBack()

        assertStack(Feed)
    }

    @Test
    fun extra_backOnPickCard_showsCreateListing() {
        logInAndOpen(CreateListing, PickCard)

        navigator.goBack()

        assertStack(Feed, CreateListing)
    }

    // What happens after "Use this card".
    @Test
    fun extra_useCard_closesPickCard() {
        logInAndOpen(CreateListing, PickCard)

        navigator.close(PickCard)

        assertStack(Feed, CreateListing)
    }

    @Test
    fun extra_backOnEditListing_showsOpener() {
        logInAndOpen(MyListings, ListingDetails("a"), EditListing("a"))

        navigator.goBack()

        assertStack(MyListings, ListingDetails("a"))
    }

    @Test
    fun c6_1_closeEdit_fromDetails_showsDetails() {
        logInAndOpen(MyListings, ListingDetails("a"), EditListing("a"))

        navigator.close(EditListing("a"))

        assertStack(MyListings, ListingDetails("a"))
    }

    @Test
    fun c6_1_closeEdit_fromMyListings_showsMyListings() {
        logInAndOpen(MyListings, EditListing("a"))

        navigator.close(EditListing("a"))

        assertStack(MyListings)
    }

    @Test
    fun extra_closeEditTwice_popsOnce() {
        logInAndOpen(MyListings, ListingDetails("a"), EditListing("a"))

        navigator.close(EditListing("a"))
        navigator.close(EditListing("a"))

        assertStack(MyListings, ListingDetails("a"))
    }

    @Test
    fun extra_backOnMyListings_showsFeed() {
        logInAndOpen(MyListings)

        navigator.goBack()

        assertEquals(Feed, state.currentTab)
        assertStack(Feed)
    }

    @Test
    fun extra_backOnProfile_showsFeed() {
        logInAndOpen(Profile)

        navigator.goBack()

        assertEquals(Feed, state.currentTab)
        assertStack(Feed)
    }

    @Test
    fun extra_switchTab_resetsTheTabLeft() {
        logInAndOpen(ListingDetails("a"))

        navigator.navigate(MyListings)

        assertStack(MyListings)
        assertAllTabsAtRoot()
    }

    @Test
    fun extra_navigationBar_showsOnlyOnTabRoots() {
        logInAndOpen()
        assertTrue(state.showsNavigationBar)

        navigator.navigate(CreateListing)

        assertFalse(state.showsNavigationBar)
    }

    @Test
    fun extra_publishFromFeed_landsOnMyListingsRoot() {
        logInAndOpen(CreateListing)

        navigator.showMyListings()

        assertEquals(MyListings, state.currentTab)
        assertStack(MyListings)
        assertAllTabsAtRoot()
    }

    @Test
    fun extra_publishFromMyListings_landsOnMyListingsRoot() {
        logInAndOpen(MyListings, CreateListing)

        navigator.showMyListings()

        assertStack(MyListings)
        assertAllTabsAtRoot()
    }

    // What happens after a delete on the details screen.
    @Test
    fun c7_1_showMyListingsFromDetails_leavesOneRoot_backShowsFeed() {
        logInAndOpen(MyListings, ListingDetails("a"))

        navigator.showMyListings()

        assertStack(MyListings)
        assertAllTabsAtRoot()
        navigator.goBack()
        assertStack(Feed)
    }

    @Test
    fun extra_followSignedIn_showsFeed() {
        navigator.navigate(SignUp)

        navigator.follow(signedIn = true)

        assertTrue(state.isLoggedIn)
        assertStack(Feed)
    }

    @Test
    fun c4_2_followSignOut_backShowsNoListing() {
        logInAndOpen(ListingDetails("a"))

        navigator.follow(signedIn = false)
        navigator.goBack()

        assertStack(Login)
        assertAllTabsAtRoot()
    }

    // What a rotation does: the same value again.
    @Test
    fun extra_followSameValue_keepsStacks() {
        navigator.navigate(SignUp)
        navigator.follow(signedIn = false)
        assertStack(Login, SignUp)

        logInAndOpen(MyListings, EditListing("a"))
        navigator.follow(signedIn = true)

        assertStack(MyListings, EditListing("a"))
    }

    @Test
    fun extra_sessionEnd_showsOnlyLogin() {
        logInAndOpen(MyListings, EditListing("a"))

        navigator.showLoggedOut()

        assertStack(Login)
        assertEquals(Feed, state.currentTab)
        assertAllTabsAtRoot()
    }
}
