package com.example.cityhunter.domain

import javax.inject.Inject

// --- Where challenge photos would be kept. Photos are thrown away for now ---
// Later: a Firebase Storage or local-file implementation, bound in di/AppModule.
interface PhotoStore {
    /** Returns a URI to store in HuntStopEntity.photoUri, or null when photos are not kept. */
    suspend fun save(huntId: Long, placeId: Long, localUri: String): String?
}

class NoOpPhotoStore @Inject constructor() : PhotoStore {
    override suspend fun save(huntId: Long, placeId: Long, localUri: String): String? = null
}
