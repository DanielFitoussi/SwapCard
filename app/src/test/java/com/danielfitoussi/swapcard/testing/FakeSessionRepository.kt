package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.SessionRepository

const val FAKE_USER_ID = "me"

class FakeSessionRepository : SessionRepository {
    override fun currentUserId(): String = FAKE_USER_ID
}
