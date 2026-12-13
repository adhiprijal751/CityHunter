package com.example.cityhunter.di

import android.content.Context
import androidx.room.Room
import com.example.cityhunter.data.local.CityHunterDatabase
import com.example.cityhunter.data.local.HuntDao
import com.example.cityhunter.data.local.PlaceDao
import com.example.cityhunter.domain.GpsVerifier
import com.example.cityhunter.domain.NoOpPhotoStore
import com.example.cityhunter.domain.PhotoStore
import com.example.cityhunter.domain.StopVerifier
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // --- JSON parser for assets and Retrofit: skip fields we did not model ---
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    // --- Room ---
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CityHunterDatabase =
        Room.databaseBuilder(context, CityHunterDatabase::class.java, "city_hunter.db")
            .fallbackToDestructiveMigration(dropAllTables = true) // fine while the schema is changing
            .build()

    @Provides
    fun providePlaceDao(database: CityHunterDatabase): PlaceDao = database.placeDao()

    @Provides
    fun provideHuntDao(database: CityHunterDatabase): HuntDao = database.huntDao()

    // --- Firebase ---
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    // --- Location ---
    @Provides
    @Singleton
    fun provideFusedLocationClient(@ApplicationContext context: Context): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
}

// --- Swappable parts: change the binding to add ML Kit photos or saved photos later ---
@Module
@InstallIn(SingletonComponent::class)
abstract class GameModule {
    @Binds
    abstract fun bindStopVerifier(gpsVerifier: GpsVerifier): StopVerifier

    @Binds
    abstract fun bindPhotoStore(noOpPhotoStore: NoOpPhotoStore): PhotoStore
}
