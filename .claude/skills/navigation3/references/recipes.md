# Navigation 3 recipes (1.2.x)

Code to copy and adapt. Taken from `github.com/android/nav3-recipes` at tag `1.2.0` and from the migration guide on developer.android.com. Recipe paths are under `app/src/main/java/com/example/nav3recipes/` unless noted. On `main` the recipes use 1.3 alpha, so read the `1.2.0` tag.

Contents: 1 Multi-stack state and Navigator, 2 NavDisplay in a Scaffold, 3 Dialog, 4 Bottom sheet, 5 ViewModel per entry, 6 Key arguments with Metro, 7 Sharing a ViewModel, 8 Conditional (login) navigation.

## 1. Multi-stack state and Navigator (recipe `multiplestacks`)

```kotlin
@Composable
fun rememberNavigationState(startRoute: NavKey, topLevelRoutes: Set<NavKey>): NavigationState {
    val topLevelRoute = rememberSerializable(
        startRoute, topLevelRoutes,
        serializer = MutableStateSerializer(NavKeySerializer())
    ) { mutableStateOf(startRoute) }

    val backStacks = topLevelRoutes.associateWith { key -> rememberNavBackStack(key) }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(startRoute, topLevelRoute, backStacks)
    }
}

class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    var topLevelRoute: NavKey by topLevelRoute

    @Composable
    fun toDecoratedEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
        val decorated = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                    rememberViewModelStoreNavEntryDecorator<NavKey>()
                ),
                entryProvider = entryProvider
            )
        }
        // The start tab is always under the current tab: Back exits through home.
        val inUse = if (topLevelRoute == startRoute) listOf(startRoute) else listOf(startRoute, topLevelRoute)
        return inUse.flatMap { decorated[it] ?: emptyList() }
    }
}

class Navigator(val state: NavigationState) {
    fun navigate(route: NavKey) {
        if (route in state.backStacks.keys) state.topLevelRoute = route      // switch tab
        else state.backStacks[state.topLevelRoute]?.add(route)               // push on the current tab
    }

    fun goBack() {
        val stack = state.backStacks[state.topLevelRoute] ?: error("No stack for ${state.topLevelRoute}")
        if (stack.last() == state.topLevelRoute) state.topLevelRoute = state.startRoute
        else stack.removeLastOrNull()
    }
}
```

Imports: `androidx.navigation3.runtime.{NavBackStack, NavEntry, NavKey, rememberDecoratedNavEntries, rememberNavBackStack, rememberSaveableStateHolderNavEntryDecorator}`, `androidx.navigation3.runtime.serialization.NavKeySerializer`, `androidx.savedstate.compose.serialization.serializers.MutableStateSerializer`, `androidx.compose.runtime.saveable.rememberSerializable`, `androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator`.

Notes for SwapCard:
- The recipe's `goBack` is the "Back on a tab root goes to the start tab" rule (SCR7 and SCR9 to SCR3). The rule for the start tab root (exit) is the library: with only one entry in the list, `NavDisplay` does not take Back and the system closes the app.
- The recipe has no clear and no tab-reset. Add `fun resetTo(root: NavKey)` that does `stack.clear(); stack.add(root)` for each stack, for log in and log out. Add the tab reset the same way if docs/navigation.md section 2 asks for it.
- The extra `reselectEvents` flow in the recipe is optional (scroll to top on re-tap). SwapCard has no such move, so leave it out.

## 2. NavDisplay in a Scaffold

```kotlin
val state = rememberNavigationState(startRoute = Feed, topLevelRoutes = setOf(Feed, MyListings, Profile))
val navigator = remember { Navigator(state) }
val provider = entryProvider<NavKey> { /* entry<...> per key */ }

Scaffold(bottomBar = {
    if (state.backStacks[state.topLevelRoute]?.last() in setOf(Feed, MyListings, Profile)) {
        NavigationBar { /* one NavigationBarItem per tab; onClick = { navigator.navigate(tabKey) } */ }
    }
}) { padding ->
    NavDisplay(
        entries = state.toDecoratedEntries(provider),
        onBack = { navigator.goBack() },
        modifier = Modifier.padding(padding)
    )
}
```

Selected tab: `key == state.topLevelRoute`. Single-stack form (logged-out part): `NavDisplay(backStack = stack, onBack = { stack.removeLastOrNull() }, entryProvider = entryProvider { ... })`.

## 3. Dialog destination (recipe `dialog`, library)

```kotlin
NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    sceneStrategies = remember { listOf(DialogSceneStrategy<NavKey>()) },
    entryProvider = entryProvider {
        entry<ConfirmDelete>(metadata = DialogSceneStrategy.dialog(DialogProperties(windowTitle = "Delete"))) { key ->
            ConfirmDeleteDialog(key.listingId)
        }
    }
)
```
Import `androidx.navigation3.scene.DialogSceneStrategy`. In the tab form, pass the same `sceneStrategies` to the `entries =` overload.

## 4. Bottom sheet destination (recipe `bottomsheet`, not in the library)

Copy `bottomsheet/BottomSheetSceneStrategy.kt` (92 lines) into the project. Its shape: `BottomSheetScene : OverlayScene<T>` renders the entry inside a `ModalBottomSheet(onDismissRequest = onBack)`; `BottomSheetSceneStrategy<T> : SceneStrategy<T>` with `override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>?` returns the scene when the last entry's metadata holds `BottomSheetKey` (a `NavMetadataKey<ModalBottomSheetProperties>`); the companion `bottomSheet(properties)` builds that metadata with `metadata { put(BottomSheetKey, properties) }`.

```kotlin
NavDisplay(
    backStack = backStack,
    sceneStrategies = remember { listOf(BottomSheetSceneStrategy<NavKey>()) },
    entryProvider = entryProvider {
        entry<Sort>(metadata = BottomSheetSceneStrategy.bottomSheet()) { SortSheet() }
    }
)
```
With both dialogs and sheets, list the overlay strategies first.

## 5. ViewModel per entry

Dependency: `androidx.lifecycle:lifecycle-viewmodel-navigation3`. Single stack:

```kotlin
NavDisplay(
    backStack = backStack,
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),   // keep the default first
        rememberViewModelStoreNavEntryDecorator()
    ),
    entryProvider = entryProvider { entry<Feed> { val vm = viewModel<FeedViewModel>() /* ... */ } }
)
```
In the tab form the two decorators are already in `toDecoratedEntries` (section 1).

## 6. Key arguments with Metro (the app's way, as in `EditListingViewModel`)

Not a library recipe: this is SwapCard's own code, shortened. It needs no dependency beyond Metro.

```kotlin
// the ViewModel: what the graph knows is a plain parameter, what only the entry knows is @Assisted
@Inject
class EditListingViewModel(
    @Assisted private val listingId: String,
    @Assisted private val savedState: SavedStateHandle,
    viewListing: ViewListingUseCase,
    private val editListing: EditListingUseCase
) : ViewModel() {
    @AssistedFactory
    fun interface Factory {
        fun create(listingId: String, savedState: SavedStateHandle): EditListingViewModel
    }
}

// di/AppGraph.kt
val editListingViewModelFactory: EditListingViewModel.Factory

// navigation/ListingEntries.kt: newViewModel is the factory's create, passed in through ViewModelFactories
@Composable
private fun EditListingEntry(
    newViewModel: (SavedStateHandle) -> EditListingViewModel,
    navigation: EditListingNavigation
) {
    val editListingViewModel = viewModel { newViewModel(createSavedStateHandle()) }
    // collect uiState and pass it to the screen, with navigation
}

entry<EditListing> { key ->
    EditListingEntry(
        newViewModel = { saved -> factories.newEditListingViewModel(key.listingId, saved) },
        navigation = EditListingNavigation(/* ... */)
    )
}
```
`@AssistedInject` needs Metro 0.6.7 or later.

## 7. Sharing a ViewModel between entries (recipe `sharedviewmodel`)

SwapCard does not use this: SCR5 and SCR6 share a draft in the data layer (docs/navigation.md section 1).

Copy `sharedviewmodel/SharedViewModelStoreNavEntryDecorator.kt` (121 lines). It provides `rememberSharedViewModelStoreNavEntryDecorator()`, `SharedViewModelStoreNavEntryDecorator.parent(contentKey)` for metadata and `LocalSharedViewModelStoreOwner`.

```kotlin
entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberSharedViewModelStoreNavEntryDecorator())

entry<Parent>(clazzContentKey = { it.toString() }) { val vm = viewModel<SharedViewModel>() /* owner */ }
entry<Child>(metadata = SharedViewModelStoreNavEntryDecorator.parent(Parent.toString())) {
    val vm = viewModel<SharedViewModel>(viewModelStoreOwner = LocalSharedViewModelStoreOwner.current)
}
```
Use `NavKey.toString()` as the parent id for `data object` keys, as the recipe's `toContentKey()` does. Read metadata with `import androidx.navigation3.runtime.get`. In the tab form, use this decorator in place of `rememberViewModelStoreNavEntryDecorator()`. The child lives above its parent, and the parent's store is cleared when the parent is popped.

## 8. Conditional (login) navigation (recipe `conditional`)

One stack, a sealed `ConditionalNavKey : NavKey` with `requiresLogin`, and a `Navigator` that redirects to `Login(redirectToKey)`. SwapCard does not use it: docs/navigation.md section 2 makes Login the start key and replaces the whole state on log in.
