package com.example.cityhunter

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import javax.inject.Inject

// Hilt entry point: generates the app-wide dependency container
@HiltAndroidApp
class CityHunterApplication : Application(), ImageLoaderFactory {

    // Same client Retrofit uses: it sends our descriptive User-Agent (see NetworkModule)
    @Inject lateinit var okHttpClient: OkHttpClient

    // --- Coil's app-wide image loader ---
    // Wikimedia answers 403 to the default "okhttp/x.y" User-Agent,
    // so photos only load when Coil downloads through our client.
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .okHttpClient(okHttpClient)
        .crossfade(true)
        .build()
}
