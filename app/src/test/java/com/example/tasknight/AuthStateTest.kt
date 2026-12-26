package com.example.tasknight

import com.example.tasknight.domain.models.User
import com.example.tasknight.presentation.auth.AuthState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class AuthStateTest {
    @Test
    fun completedAuthenticationClearsUserAndCredentials() {
        val authenticated = AuthState(
            user = User(id = "synthetic", email = "demo@example.invalid", displayName = "Demo"),
            email = "demo@example.invalid",
            password = "synthetic-only",
            name = "Demo",
            isSignInMode = false,
            isGuestUpgrade = true
        )
        assertEquals(AuthState(), authenticated.afterSuccessConsumed())
    }

    @Test
    fun pendingOrFailedFormIsNotConsumed() {
        val failedForm = AuthState(email = "demo@example.invalid", error = "Try again")
        assertSame(failedForm, failedForm.afterSuccessConsumed())
    }
}
