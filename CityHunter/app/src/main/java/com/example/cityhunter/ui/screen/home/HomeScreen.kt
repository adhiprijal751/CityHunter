package com.example.cityhunter.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.ui.components.IconText
import com.example.cityhunter.ui.components.LoadingBox
import com.example.cityhunter.ui.components.PlaceImage
import com.example.cityhunter.ui.components.PointsPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCityClick: (String) -> Unit,
    onResumeHunt: (Long) -> Unit,
    onLeaderboardClick: () -> Unit,
    onSignedOut: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    IconText(
                        icon = Icons.Rounded.Map,
                        text = "City Hunter",
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconSize = 28.dp
                    )
                },
                actions = {
                    IconButton(onClick = onLeaderboardClick) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = "Leaderboard")
                    }
                    IconButton(onClick = {
                        homeViewModel.signOut()
                        onSignedOut()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- Greeting + score ---
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Hi, ${uiState.displayName}!", style = MaterialTheme.typography.titleLarge)
                            Text("${uiState.huntsCompleted} hunts completed")
                        }
                        PointsPill("${uiState.totalPoints} pts", icon = Icons.Rounded.Star)
                    }
                }
            }

            // --- Resume the hunt in progress ---
            val activeHunt = uiState.activeHunt
            if (activeHunt != null) {
                item {
                    Card(
                        onClick = { onResumeHunt(activeHunt.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                "Hunt in progress: ${uiState.activeHuntCityName ?: ""}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                            val isRiddle = activeHunt.mode == HuntMode.RIDDLE
                            IconText(
                                icon = if (isRiddle) Icons.AutoMirrored.Rounded.ManageSearch else Icons.Rounded.Explore,
                                text = (if (isRiddle) "Riddle mode" else "Explore mode") +
                                    " · ${activeHunt.points} pts so far · Tap to continue",
                                iconTint = MaterialTheme.colorScheme.onSecondary,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSecondary)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Pick a city",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(uiState.cities, key = { it.id }) { city ->
                CityCard(city = city, onClick = { onCityClick(city.id) })
            }
            item {
                Text(
                    "Data and photos: Wikipedia / Wikimedia Commons",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

// --- Photo card with the city name over a dark gradient ---
@Composable
fun CityCard(city: CityCardModel, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().height(160.dp)) {
        Box(Modifier.fillMaxSize()) {
            PlaceImage(imageUrl = city.coverUrl, contentDescription = city.name, modifier = Modifier.fillMaxSize())
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
            )
            PointsPill(city.code, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(city.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text("${city.country} · ${city.placeCount} places to find", color = Color.White)
            }
        }
    }
}
