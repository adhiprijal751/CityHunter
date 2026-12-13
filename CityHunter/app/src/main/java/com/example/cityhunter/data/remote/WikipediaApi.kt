












package com.example.cityhunter.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

// --- Wikipedia Action API: intro text of an article by page id (free, no key) ---
// Base URL https://en.wikipedia.org/ (see NetworkModule)
interface WikipediaApi {

    // e.g. w/api.php?action=query&format=json&formatversion=2&prop=extracts&exintro=1&explaintext=1&exsentences=4&pageids=39490598
    @GET("w/api.php?action=query&format=json&formatversion=2&prop=extracts&exintro=1&explaintext=1&exsentences=4")
    suspend fun getSummary(@Query("pageids") pageId: Long): WikiExtractResponse
}

@Serializable
data class WikiExtractResponse(val query: WikiQuery? = null)

@Serializable
data class WikiQuery(val pages: List<WikiPage> = emptyList())

@Serializable
data class WikiPage(
    val pageid: Long? = null,
    val title: String? = null,
    val extract: String? = null
)
