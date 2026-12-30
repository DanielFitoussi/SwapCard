package com.danielfitoussi.swapcard.di

import com.danielfitoussi.swapcard.auth.LoginViewModel
import com.danielfitoussi.swapcard.auth.SessionViewModel
import com.danielfitoussi.swapcard.auth.SignUpViewModel
import com.danielfitoussi.swapcard.createlisting.CreateListingViewModel
import com.danielfitoussi.swapcard.data.CardRepositoryImpl
import com.danielfitoussi.swapcard.data.InMemoryChosenCardStore
import com.danielfitoussi.swapcard.data.InMemoryListingRepository
import com.danielfitoussi.swapcard.data.InMemoryProfileNames
import com.danielfitoussi.swapcard.data.InMemoryProfileRepository
import com.danielfitoussi.swapcard.data.InMemorySessionRepository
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

    // The app's one HTTP client (D1).
    @Provides
    @SingleIn(AppScope::class)
    fun provideHttpClient(): HttpClient = appHttpClient(Android.create())

    @Provides
    @SingleIn(AppScope::class)
    fun provideCardRepository(client: HttpClient): CardRepository = CardRepositoryImpl(TcgdexApi(client))

    @Provides
    @SingleIn(AppScope::class)
    fun provideChosenCardStore(): ChosenCardStore = InMemoryChosenCardStore()

    @Provides
    @SingleIn(AppScope::class)
    fun provideSessionRepository(names: InMemoryProfileNames): SessionRepository = InMemorySessionRepository(names)

    @Provides
    @SingleIn(AppScope::class)
    fun provideListingRepository(session: SessionRepository): ListingRepository = InMemoryListingRepository(session)

    @Provides
    @SingleIn(AppScope::class)
    fun provideProfileRepository(names: InMemoryProfileNames, session: SessionRepository): ProfileRepository =
        InMemoryProfileRepository(names, session)
}
