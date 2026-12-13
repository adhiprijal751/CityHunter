package com.example.cityhunter.data.remote

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class UserProfile(
    val uid: String,
    val displayName: String,
    val totalPoints: Long,
    val huntsCompleted: Long,
    val stopsUnlocked: Long
)

// --- Firestore: users/{uid} holds the profile and the leaderboard score ---
@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val users get() = firestore.collection(USERS)

    suspend fun createProfile(uid: String, displayName: String) {
        users.document(uid).set(
            mapOf(
                "displayName" to displayName,
                "totalPoints" to 0L,
                "huntsCompleted" to 0L,
                "stopsUnlocked" to 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun ensureProfile(uid: String, displayName: String) {
        val snapshot = users.document(uid).get().await()
        if (!snapshot.exists()) createProfile(uid, displayName)
    }

    // Increments are atomic and queue offline, so points are never lost or overwritten
    fun addPoints(uid: String, points: Int, stopsUnlocked: Int = 0, huntsCompleted: Int = 0) {
        users.document(uid).update(
            mapOf(
                "totalPoints" to FieldValue.increment(points.toLong()),
                "stopsUnlocked" to FieldValue.increment(stopsUnlocked.toLong()),
                "huntsCompleted" to FieldValue.increment(huntsCompleted.toLong()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
    }

    fun observeProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val registration = users.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snapshot?.takeIf { it.exists() }?.let { doc ->
                UserProfile(
                    uid = doc.id,
                    displayName = doc.getString("displayName") ?: "Hunter",
                    totalPoints = doc.getLong("totalPoints") ?: 0,
                    huntsCompleted = doc.getLong("huntsCompleted") ?: 0,
                    stopsUnlocked = doc.getLong("stopsUnlocked") ?: 0
                )
            })
        }
        awaitClose { registration.remove() }
    }

    // Global, all-time leaderboard
    fun observeLeaderboard(limit: Long = 50): Flow<Result<List<UserProfile>>> = callbackFlow {
        val registration = users
            .orderBy("totalPoints", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val profiles = snapshot?.documents.orEmpty().map { doc ->
                    UserProfile(
                        uid = doc.id,
                        displayName = doc.getString("displayName") ?: "Hunter",
                        totalPoints = doc.getLong("totalPoints") ?: 0,
                        huntsCompleted = doc.getLong("huntsCompleted") ?: 0,
                        stopsUnlocked = doc.getLong("stopsUnlocked") ?: 0
                    )
                }
                trySend(Result.success(profiles))
            }
        awaitClose { registration.remove() }
    }

    private companion object {
        const val USERS = "users"
    }
}
