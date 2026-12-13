package com.example.cityhunter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cityhunter.navigation.CityHunterNavigation
import com.example.cityhunter.ui.theme.CityHunterTheme
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint lets hiltViewModel() work in the screens
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CityHunterTheme {
                CityHunterNavigation() // each screen has its own Scaffold
            }
        }
    }
}
