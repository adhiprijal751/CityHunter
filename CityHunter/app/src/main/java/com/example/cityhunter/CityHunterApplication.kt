package com.example.cityhunter

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Hilt entry point: generates the app-wide dependency container
@HiltAndroidApp
class CityHunterApplication : Application()
