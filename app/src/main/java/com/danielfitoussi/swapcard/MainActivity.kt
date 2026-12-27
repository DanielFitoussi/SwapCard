package com.danielfitoussi.swapcard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.danielfitoussi.swapcard.di.SwapCardApplication
import com.danielfitoussi.swapcard.navigation.SwapCardApp
import com.danielfitoussi.swapcard.navigation.ViewModelFactories
import com.danielfitoussi.swapcard.ui.theme.SwapCardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val graph = (application as SwapCardApplication).graph
        setContent {
            SwapCardTheme {
                SwapCardApp(
                    ViewModelFactories(
                        newSessionViewModel = { graph.sessionViewModel },
                        newLoginViewModel = { graph.loginViewModel },
                        newSignUpViewModel = { graph.signUpViewModel },
                        newFeedViewModel = { graph.feedViewModel },
                        newMyListingsViewModel = { graph.myListingsViewModel },
                        newProfileViewModel = { graph.profileViewModel },
                        newListingDetailsViewModel = { id -> graph.listingDetailsViewModelFactory.create(id) },
                        newEditListingViewModel = { id, saved -> graph.editListingViewModelFactory.create(id, saved) },
                        newPickCardViewModel = { saved -> graph.pickCardViewModelFactory.create(saved) },
                        newCreateListingViewModel = { saved -> graph.createListingViewModelFactory.create(saved) }
                    )
                )
            }
        }
    }
}
