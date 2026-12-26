package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.SessionRepository

// The seller of the My listings samples.
internal const val SAMPLE_USER_ID = "sample-me"

// One fixed user until there is sign-in (step 5.1).
class InMemorySessionRepository : SessionRepository {
    override fun currentUserId(): String = SAMPLE_USER_ID
}
