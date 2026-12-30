package com.danielfitoussi.swapcard.di

import android.content.Context
import coil3.ImageLoader
import com.danielfitoussi.swapcard.auth.LoginViewModel
import com.danielfitoussi.swapcard.auth.SessionViewModel
import com.danielfitoussi.swapcard.auth.SignUpViewModel
import com.danielfitoussi.swapcard.createlisting.CreateListingViewModel
import com.danielfitoussi.swapcard.data.CardRepositoryImpl
import com.danielfitoussi.swapcard.data.InMemoryChosenCardStore
import com.danielfitoussi.swapcard.data.InMemorySessionRepository
import com.danielfitoussi.swapcard.data.ListingRepositoryImpl
import com.danielfitoussi.swapcard.data.ProfileRepositoryImpl
import com.danielfitoussi.swapcard.data.local.SwapCardDatabase
import com.danielfitoussi.swapcard.data.local.swapCardDatabase
import com.danielfitoussi.swapcard.data.remote.TcgdexApi
import com.danielfitoussi.swapcard.data.remote.appHttpClient
import com.danielfitoussi.swapcard.domain.CardRepository
import com.danielfitoussi.swapcard.domain.ChosenCardStore
import com.danielfitoussi.swapcard.domain.ListingRepository
import com.danielfitoussi.swapcard.domain.ProfileRepository
import com.danielfitoussi.swapcard.domain.SessionRepository
import com.danielfitoussi.swapcard.editlisting.EditListingViewModel
import com.danielfitoussi.swapcard.feed.FeedViewModel
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsViewModel
import com.danielfitoussi.swapcard.mylistings.MyListingsViewModel
import com.danielfitoussi.swapcard.pickcard.PickCardViewModel
import com.danielfitoussi.swapcard.profile.ProfileViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android

@DependencyGraph(AppScope::class)
interface AppGraph {
    // A new instance on each read; the navigation entry keeps it.
    val sessionViewModel: SessionViewModel
    val loginViewModel: LoginViewModel
    val signUpViewModel: SignUpViewModel
    val feedViewModel: FeedViewModel
    val myListingsViewModel: MyListingsViewModel
    val profileViewModel: ProfileViewModel

    // The details ViewModel also needs the id from its navigation key.
    val listingDetailsViewModelFactory: ListingDetailsViewModel.Factory

    // The edit ViewModel needs the id and the saved state of its navigation entry.
    val editListingViewModelFactory: EditListingViewModel.Factory

    // The pick card ViewModel needs the saved state of its navigation entry.
    val pickCardViewModelFactory: PickCardViewModel.Factory

    // The create ViewModel needs the saved state of its navigation entry.
    val createListingViewModelFactory: CreateListingViewModel.Factory

    // SwapCardApplication hands it to Coil, so every image uses this one.
    val imageLoader: ImageLoader

    // The app's one image loader (D1), with Coil's own memory and disk cache.
    @Provides
    @SingleIn(AppScope::class)
    fun provideImageLoader(context: Context): ImageLoader = ImageLoader(context)

    // The app's one HTTP client (D1).
    @Provides
    @SingleIn(AppScope::class)
    fun provideHttpClient(): HttpClient = appHttpClient(Android.create())

    // The app's one Room database (D1).
    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(context: Context): SwapCardDatabase = swapCardDatabase(context)

    @Provides
    @SingleIn(AppScope::class)
    fun provideCardRepository(client: HttpClient): CardRepository = CardRepositoryImpl(TcgdexApi(client))

    @Provides
    @SingleIn(AppScope::class)
    fun provideChosenCardStore(): ChosenCardStore = InMemoryChosenCardStore()

    @Provides
    @SingleIn(AppScope::class)
    fun provideSessionRepository(database: SwapCardDatabase): SessionRepository =
        InMemorySessionRepository(database.profileDao())

    @Provides
    @SingleIn(AppScope::class)
    fun provideListingRepository(database: SwapCardDatabase, session: SessionRepository): ListingRepository =
        ListingRepositoryImpl(database.listingDao(), session)

    @Provides
    @SingleIn(AppScope::class)
    fun provideProfileRepository(database: SwapCardDatabase, session: SessionRepository): ProfileRepository =
        ProfileRepositoryImpl(database.profileDao(), session)

    @DependencyGraph.Factory
    fun interface Factory {
        // The application's Context, never an Activity's: the graph lives as long as the process.
        fun create(@Provides context: Context): AppGraph
    }
}
