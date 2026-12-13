package com.example.cityhunter.ui.screen.stop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cityhunter.BuildConfig
import com.example.cityhunter.ui.components.IconText
import com.example.cityhunter.ui.components.LoadingBox
import com.example.cityhunter.ui.components.PlaceImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopDetailScreen(
    huntId: Long,
    placeId: Long,
    onBackClick: () -> Unit,
    stopViewModel: StopDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(huntId, placeId) { stopViewModel.load(huntId, placeId) }
    val uiState by stopViewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val stop = uiState.stop

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            stop == null -> ""
                            uiState.isRevealed -> stop.place.name
                            else -> "Mystery stop #${stop.stop.stopOrder}"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (stop == null) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        val place = stop.place
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Photo, or a mystery banner ---
            if (uiState.isRevealed) {
                PlaceImage(
                    place.imageUrl,
                    place.name,
                    Modifier.fillMaxWidth().height(220.dp).padding(0.dp)
                )
                Text(place.description, style = MaterialTheme.typography.titleMedium)
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = "Locked stop",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }
            }

            // --- Riddle ---
            InfoCard(icon = Icons.Rounded.Extension, title = "Riddle", body = place.riddle)

            if (stop.isUnlocked) {
                InfoCard(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Found! +${stop.stop.points} pts",
                    body = "Nice work, hunter.",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
                InfoCard(icon = Icons.Rounded.Lightbulb, title = "Fun fact", body = place.funFact)
                InfoCard(icon = Icons.Rounded.PhotoCamera, title = "Photo idea", body = place.photoChallenge)
            } else {
                InfoCard(
                    icon = Icons.Rounded.Place,
                    title = "How to unlock",
                    body = "Get within ${place.unlockRadiusMeters} m of this stop and it unlocks automatically."
                )
                if (BuildConfig.DEBUG) {
                    TextButton(onClick = stopViewModel::simulateArrival) {
                        IconText(icon = Icons.Rounded.BugReport, text = "Debug: simulate arrival", iconSize = 16.dp)
                    }
                }
            }

            // --- Wikipedia summary via Retrofit ---
            when (val summary = uiState.summary) {
                SummaryUiState.Hidden -> Unit
                SummaryUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                is SummaryUiState.Success -> InfoCard(icon = Icons.AutoMirrored.Rounded.MenuBook, title = "Learn more", body = summary.text)
                is SummaryUiState.Error -> Column {
                    Text(summary.message, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = stopViewModel::loadSummary) { Text("Try again") }
                }
            }
            if (uiState.isRevealed) {
                OutlinedButton(onClick = { uriHandler.openUri(place.wikiUrl) }) {
                    Text("Open on Wikipedia")
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    body: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            IconText(
                icon = icon,
                text = title,
                style = MaterialTheme.typography.titleMedium,
                iconTint = MaterialTheme.colorScheme.primary
            )
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
