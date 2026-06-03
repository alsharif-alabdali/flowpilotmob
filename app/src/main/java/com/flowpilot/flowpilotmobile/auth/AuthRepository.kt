package com.flowpilot.flowpilotmobile.auth

import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

class AuthRepository(private val prefs: SharedPreferences) {

    private fun firebaseAuth(): FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    // ── Read state ────────────────────────────────────────────────────────────

    fun isLoggedIn(): Boolean =
        firebaseAuth()?.currentUser != null || prefs.getBoolean("mock_logged_in", false)

    fun currentEmail(): String =
        firebaseAuth()?.currentUser?.email
            ?: prefs.getString("user_email", "") ?: ""

    // ── Sign in ───────────────────────────────────────────────────────────────

    suspend fun signIn(email: String, password: String): Result<Unit> {
        val auth = firebaseAuth()
        return if (auth != null) {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                Result.success(Unit)
            } catch (e: FirebaseAuthException) {
                Result.failure(mapFirebaseError(e))
            } catch (_: Exception) {
                mockSignIn(email, password)
            }
        } else {
            mockSignIn(email, password)
        }
    }

    private suspend fun mockSignIn(email: String, password: String): Result<Unit> {
        delay(900)
        return when {
            !email.contains("@") ->
                Result.failure(Exception("Please enter a valid email address"))
            password.length < 6 ->
                Result.failure(Exception("Password must be at least 6 characters"))
            else -> {
                prefs.edit().putBoolean("mock_logged_in", true).putString("user_email", email).apply()
                Result.success(Unit)
            }
        }
    }

    // ── Sign up ───────────────────────────────────────────────────────────────

    suspend fun signUp(username: String, email: String, password: String): Result<Unit> {
        if (username.trim().length < 3)
            return Result.failure(Exception("Username must be at least 3 characters"))

        val auth = firebaseAuth()
        return if (auth != null) {
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                Result.success(Unit)
            } catch (e: FirebaseAuthException) {
                Result.failure(mapFirebaseError(e))
            } catch (_: Exception) {
                mockSignUp(username, email, password)
            }
        } else {
            mockSignUp(username, email, password)
        }
    }

    private suspend fun mockSignUp(username: String, email: String, password: String): Result<Unit> {
        delay(900)
        return when {
            !email.contains("@") ->
                Result.failure(Exception("Please enter a valid email address"))
            password.length < 6 ->
                Result.failure(Exception("Password must be at least 6 characters"))
            else -> {
                prefs.edit()
                    .putBoolean("mock_logged_in", true)
                    .putString("user_email", email)
                    .putString("username", username.trim())
                    .apply()
                Result.success(Unit)
            }
        }
    }

    // ── Sign out ──────────────────────────────────────────────────────────────

    fun signOut() {
        try { firebaseAuth()?.signOut() } catch (_: Exception) { }
        prefs.edit().putBoolean("mock_logged_in", false).apply()
    }

    // ── Error mapping ─────────────────────────────────────────────────────────

    private fun mapFirebaseError(e: FirebaseAuthException): Exception = Exception(
        when (e.errorCode) {
            "ERROR_USER_NOT_FOUND"       -> "No account found with this email"
            "ERROR_WRONG_PASSWORD"       -> "Incorrect password"
            "ERROR_INVALID_CREDENTIAL"   -> "Invalid email or password"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Email is already registered"
            "ERROR_WEAK_PASSWORD"        -> "Password is too weak (min 6 chars)"
            "ERROR_INVALID_EMAIL"        -> "Invalid email address"
            "ERROR_TOO_MANY_REQUESTS"    -> "Too many attempts. Try again later"
            else                         -> e.localizedMessage ?: "Authentication failed"
        }
    )
}
