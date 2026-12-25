---
name: navigation3
description: How to write Jetpack Navigation 3 (androidx.navigation3, 1.2.x) code in SwapCard - @Serializable NavKey keys with ids, rememberNavBackStack, NavDisplay with entryProvider, one back stack per bottom-bar tab, dialog and bottom-sheet destinations, per-entry ViewModels, and a Navigation Compose to Navigation 3 table. Use this skill whenever the task touches navigation in any way - adding or changing a screen's key, wiring NavDisplay, the NavigationState or Navigator classes, bottom navigation bar tabs, back handling, passing listingId to a screen or ViewModel, a dialog or sheet as a destination, or moving code off NavHost / NavController / navigate() / popBackStack() - even if the user never says "Navigation 3". Which keys, stacks and back rules SwapCard has is decided in docs/navigation.md; this skill only says how to write them with the library.
---

# navigation3

How to write Navigation 3 code that compiles against 1.2.x and behaves as `docs/navigation.md` says. Sources: the Navigation 3 guide on developer.android.com and the `android/nav3-recipes` repo at tag `1.2.0`.

## Read first

1. `docs/navigation.md`: the keys (section 1), the tabs and stacks (section 2), every move (section 3) and every back rule (section 4). Do not re-plan these here, and do not copy them into code comments. If the code needs a screen, a move or a back rule that the file lacks, ask the user. Do not invent one. When you stop to ask, do not sketch the key or entry code you would write; the answer may change it.
2. `docs/standards.md` for MVVM, one ViewModel and one UiState per screen.
3. `references/recipes.md` in this skill for the code to copy: multi-stack state, dialog, bottom sheet, ViewModel scoping and sharing, Metro arguments.

Library facts below come from the sources, and `docs/navigation.md` section 5 was corrected against them. If the two ever differ, the library source wins and you tell the user.

## Ground rules

- The only library is Navigation 3. Never `androidx.navigation:navigation-compose`, `NavController`, `NavHost`, `NavGraphBuilder`, `rememberNavController` (CLAUDE.md "Never").
- Versions live only in `gradle/libs.versions.toml`. Latest 1.2 is 1.2.2. Never use 1.3 alpha APIs (`predictivePopTransformSpec`, dynamic features), because the course and the app are on 1.2.x.
- Modules, no versions here: `androidx.navigation3:navigation3-runtime`, `androidx.navigation3:navigation3-ui`, `androidx.lifecycle:lifecycle-viewmodel-navigation3` (the ViewModel add-on, 1.2 guide pairs it with lifecycle 2.11.x), plus the kotlinx-serialization Gradle plugin and `kotlinx-serialization-core`. `compileSdk` must be 36 or higher.
- Strings shown to the user come from string resources, never from a key.

## Keys

```kotlin
@Serializable data object Feed : NavKey
@Serializable data class ListingDetails(val listingId: String) : NavKey
```

- A key is a plain value that names a screen. It implements `androidx.navigation3.runtime.NavKey` and carries `@Serializable`. Both are needed: `rememberNavBackStack` refuses to work without them, and they are what lets the stack survive process death.
- Use `data object` for keys with no arguments. `data` gives a readable `toString()`, and the default `NavEntry.contentKey` is built from `toString()` plus the class, so two plain `object`s still work but log as `Feed@1a2b`.
- Put only ids and other small primitives in a key (T3.1: the listing id only). A key is saved to disk; a card, a price or a flag does not belong in it.
- The screen's ViewModel loads the object by that id through its repository and exposes it in the screen's UiState.
- Read arguments from the key, which the entry lambda receives: `entry<ListingDetails> { key -> ... key.listingId }`. There is no `toRoute()` and no `SavedStateHandle` route arguments.
- Optional typing: `sealed interface AppKey : NavKey`, then keys extend `AppKey`. `rememberNavBackStack` then returns `NavBackStack<NavKey>`; keep the typed stack with `rememberSerializable(serializer = serializer()) { NavBackStack(...) }` (see the "Remember a back stack with subtypes of NavKey" snippet in the save-state guide). SwapCard does not need it. Skip it unless a task asks.

## Back stack

`rememberNavBackStack(Start)` returns a `NavBackStack<NavKey>`. It is a snapshot-state list that survives configuration change and process death, and you own it:

- push: `backStack.add(key)`
- pop: `backStack.removeLastOrNull()`
- clear and set a new root: `backStack.clear(); backStack.add(Root)`. Keep the same instance. You cannot assign a new list to a `val` that `rememberNavBackStack` returned, and rebuilding the instance loses the saved state. "Clear" in docs/navigation.md means this, not a new list.
- replace the top: `removeLastOrNull(); add(key)`
- a screen never touches the stack. It calls a lambda (`onOpenListing(id)`), and the one `Navigator` class from `references/recipes.md` changes the stack (UDF, standards SL1, A2).
- Never change the stack while composing. A call like `navigator.navigate(...)` or `backStack.add(...)` directly in a composable's body runs on every recomposition. Change the stack only in an event lambda (`onClick`) or, for a state that forces a move (for example a listing that is gone), in a `LaunchedEffect` keyed on that state.
- Guard against double taps: wrap click handlers that navigate in `dropUnlessResumed { ... }` (`androidx.lifecycle.compose`), as the recipes do.

## NavDisplay and entryProvider

There are two `NavDisplay` overloads. SwapCard uses one `NavDisplay` with `entries` for both the logged-out stack and the tabs (docs/navigation.md section 5). The other overload is only for an app with a single stack:

- One stack (the logged-out part): `NavDisplay(backStack = stack, onBack = { stack.removeLastOrNull() }, entryProvider = entryProvider { ... })`.
- Several stacks (the tabs): `NavDisplay(entries = state.toDecoratedEntries(entryProvider), onBack = { navigator.goBack() })`. There is no `entryProvider` parameter here, because the entries are already built. The `entryProvider` goes into `rememberDecoratedNavEntries` for each stack, as docs/navigation.md section 5 says.

```kotlin
val entryProvider = entryProvider<NavKey> {
    entry<Feed> { FeedScreen(onOpenListing = { navigator.navigate(ListingDetails(it)) }) }
    entry<ListingDetails> { key -> ListingDetailsScreen(key.listingId) }
}
```

- `entryProvider { entry<T> { } }` throws on an unknown key, which is what you want. The hand-written `when (key)` form with `NavEntry(key) { }` also compiles, and then needs an `else` branch.
- `onBack` is called after the user's back gesture finishes. It must change the stack. If it does nothing, Back does nothing.
- `NavDisplay` only handles Back when there is a screen to go back to. In the tab recipe the start tab's stack is always kept under the current tab's, so Back on another tab's root still reaches `onBack`, and Back on the start tab's root leaves the app.
- Entry decorators: if you pass your own `entryDecorators`, the list replaces the default. Always start it with `rememberSaveableStateHolderNavEntryDecorator()`, or screen state (scroll, text fields) is lost.
- The `Scaffold` and its bar sit outside `NavDisplay`. Show the bar by testing the top key, as docs/navigation.md section 2 says.

## One back stack per tab

Use the recipe `multiplestacks` (copied in `references/recipes.md`): `rememberNavigationState(startRoute, topLevelRoutes)` creates `rememberNavBackStack(root)` per tab and keeps the selected tab in `rememberSerializable(..., serializer = MutableStateSerializer(NavKeySerializer()))`. Do not change `rememberSerializable` to `rememberSaveable`: the migration guide says so explicitly. `NavKeySerializer` is what saves the key. A tab's root key is also the key that selects the tab.

Where SwapCard differs from the recipe (stacks, which screens reset on tab switch, log out clearing everything) comes from docs/navigation.md sections 2 to 4. Change the `Navigator`, never the library classes.

If the same key value could sit on two stacks at once (for example `ListingDetails("a")` on Feed and on My listings), their default `contentKey` is the same and the saved-state holder can throw on duplicate keys. docs/navigation.md avoids this by resetting a tab to its root when the user leaves it. Keep that rule, or give the entry a `clazzContentKey` that includes the tab.

## ViewModels per entry

- `viewModel()` inside an entry is scoped to the Activity, not to the entry, unless `rememberViewModelStoreNavEntryDecorator()` is in `entryDecorators`. With the decorator, the ViewModel is created when the entry joins its stack and cleared when it is popped. Without it, a ViewModel for `ListingDetails("a")` is reused for `ListingDetails("b")`.
- Passing the key to a ViewModel: with Metro, use `assistedMetroViewModel<VM, VM.Factory> { create(key) }` inside the entry, provided `LocalMetroViewModelFactory` (recipe `metroapp/.../passingarguments/viewmodels/metro`). The Metro setup (`@AssistedInject`, `@AssistedFactory`, `@ManualViewModelAssistedFactoryKey`, `@ContributesIntoMap`) is in `references/recipes.md`. Check it against what the course showed, because CLAUDE.md says to use only what was taught.
- SwapCard does not share a ViewModel between entries. SCR5 and SCR6 each have their own, and the chosen card and version go through the create-listing draft in the data layer (docs/navigation.md section 1). For other apps: the library cannot share one between entries, and the recipe `sharedviewmodel` does it with its own decorator.
- One-time results between screens: Navigation 3 has `ResultEventBus` (1.2), but SwapCard sends the "published" message through the repository (docs/navigation.md section 1). Do not add the bus.

## Dialogs and sheets as destinations

docs/navigation.md section 1 says SwapCard's dialogs and the version choice are states of their screen, not entries. Follow that. Use the entries below only when the user says a dialog or sheet should be a destination.

- Dialog, in the library: `entry<Confirm>(metadata = DialogSceneStrategy.dialog(DialogProperties())) { ... }` and `NavDisplay(sceneStrategies = remember { listOf(DialogSceneStrategy<NavKey>()) }, ...)`. Import `androidx.navigation3.scene.DialogSceneStrategy`. The dialog is an overlay: the screen below stays composed, Back pops the dialog, and the entry below drops to STARTED while it shows.
- Bottom sheet: `BottomSheetSceneStrategy` is not in the library. Copy it from the `bottomsheet` recipe (`references/recipes.md`), then `sceneStrategies = listOf(bottomSheetStrategy)` and `metadata = BottomSheetSceneStrategy.bottomSheet()`. Put overlay strategies before any non-overlay strategy.
- A dialog or sheet key goes on the stack of the screen that opened it, so it takes part in that tab's back rules.

## Navigation Compose to Navigation 3

| Navigation Compose | Navigation 3 |
|---|---|
| `NavHost(navController, startDestination)` | `NavDisplay(backStack or entries, onBack, entryProvider)`; the start is the first key in the stack |
| `NavController`, `rememberNavController()` | no controller. `rememberNavBackStack(...)` and, for tabs, `NavigationState` plus `Navigator` |
| `composable<T> { entry -> }` | `entry<T> { key -> }` |
| `entry.toRoute<T>().id` | `key.id` (the lambda parameter) |
| `dialog<T> { }` | `entry<T>(metadata = DialogSceneStrategy.dialog()) { }` plus `sceneStrategies` |
| `bottomSheet<T>` (accompanist) | copy `BottomSheetSceneStrategy`, `BottomSheetSceneStrategy.bottomSheet()` |
| `navigation<Base>(start) { }` | nothing. Delete the base route; the tab's root key names its stack |
| `navController.navigate(route)` | `backStack.add(key)` or `navigator.navigate(key)` |
| `popBackStack()` | `backStack.removeLastOrNull()` or `navigator.goBack()` |
| `popUpTo(x) { inclusive = true }` | list operations: `removeAll`, or `clear()` then `add(root)`. No single call |
| `launchSingleTop` | check `backStack.lastOrNull() != key` before `add` |
| `currentBackStackEntryAsState()` | `state.backStacks[state.topLevelRoute].last()` |
| `destination.hierarchy.any { it.hasRoute(...) }` for the selected tab | `key == state.topLevelRoute` |
| `NavBackStackEntry` as `LifecycleOwner`, ViewModel scope | `LocalLifecycleOwner.current` inside the entry, and `rememberViewModelStoreNavEntryDecorator()` |
| `previousBackStackEntry.savedStateHandle` result | In SwapCard, a value held as state in a repository and read into the UiState (docs/decisions/0006). No `ResultEventBus`, no repository event |
| `navDeepLink { }` | `UriDeepLinkMatcher` (SwapCard has no deep links) |
| Route type is `@Serializable` only | also `: NavKey` |

## Check your work

CLAUDE.md "Done means": `.\gradlew.bat assembleDebug`, run it on the emulator, tests pass. For navigation, also tap each move you touched in the table of docs/navigation.md section 3, and press Back on each screen in section 4. Rotate the device on a screen with a ListingDetails key, and check that the screen and its ViewModel state stay.
