package com.example.cityhunter.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class SignedInUser(val uid: String, val displayName: String)

// --- Firebase Auth (email + password) ---
@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) {
    val currentUser: SignedInUser?
        get() = auth.currentUser?.let { firebaseUser ->
            SignedInUser(
                uid = firebaseUser.uid,
                displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.email?.substringBefore("@")
                    ?: "Hunter"
            )
        }

    suspend fun signIn(email: String, password: String): SignedInUser {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = currentUser ?: error("Sign-in failed")
        userRepository.ensureProfile(user.uid, user.displayName) // in case the profile document is missing
        return user
    }

    suspend fun signUp(email: String, password: String, displayName: String): SignedInUser {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val firebaseUser = result.user ?: error("Sign-up failed")
        val profileUpdate = UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()
        firebaseUser.updateProfile(profileUpdate).await()
        userRepository.createProfile(firebaseUser.uid, displayName.trim())
        return SignedInUser(firebaseUser.uid, displayName.trim())
    }

    fun signOut() = auth.signOut()
}
