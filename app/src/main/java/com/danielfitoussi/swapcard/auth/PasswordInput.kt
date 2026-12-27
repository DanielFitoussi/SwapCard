package com.danielfitoussi.swapcard.auth

import com.danielfitoussi.swapcard.domain.Password

// What the password field shows. isNew tells autofill that a password is being made, not typed again.
class PasswordInput(val value: Password, val isEnabled: Boolean, val isNew: Boolean)
