package com.example.cityhunter.ui.screen.hunt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationSearching
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cityhunter.BuildConfig
import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.domain.formatDistance
import com.example.cityhunter.ui.components.IconText
import com.example.cityhunter.ui.components.LoadingBox
import com.example.cityhunter.ui.components.PlaceImage
import com.example.cityhunter.ui.components.PointsPill
import com.example.cityhunter.ui.components.rememberLocationPermissionRequest
import com.example.cityhunter.ui.theme.FoundGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveHuntScreen(
    huntId: Long,
    onBackClick: () -> Unit,
    onStopClick: (Long) -> Unit,
    onHuntFinished: () -> Unit,
    huntViewModel: ActiveHuntViewModel = hiltViewModel()
) {
    LaunchedEffect(huntId) { huntViewModel.load(huntId) }
    val uiState by huntViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEndDialog by rememberSaveable { mutableStateOf(false) }

    // --- Location: ask once, then track while this screen is open ---
    val requestLocation = rememberLocationPermissionRequest { granted ->
        if (granted) huntViewModel.startTracking()
    }
    LaunchedEffect(Unit) {
        huntViewModel.startTracking() // no-op without permission
        if (!uiState.hasLocation) requestLocation()
    }

    LaunchedEffect(Unit) {
        huntViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) onHuntFinished()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(uiState.cityName)
                        val isRiddle = uiState.mode == HuntMode.RIDDLE
                        IconText(
                            icon = if (isRiddle) Icons.AutoMirrored.Rounded.ManageSearch else Icons.Rounded.Explore,
                            text = if (isRiddle) "Riddle mode" else "Explore mode",
                            style = MaterialTheme.typography.labelMedium,
                            iconSize = 14.dp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEndDialog = true }) {
                        Icon(Icons.Filled.Flag, contentDescription = "End hunt")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
            // --- Progress header ---
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${uiState.foundCount} of ${uiState.stops.size} found",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            PointsPill("${uiState.points} pts", icon = Icons.Rounded.Star)
                        }
                        LinearProgressIndicator(
                            progress = { if (uiState.stops.isEmpty()) 0f else uiState.foundCount / uiState.stops.size.toFloat() },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        )
                        if (uiState.hasLocation) {
                            Text(
                                "Walk to any stop to unlock it. Each one is worth ${uiState.pointsPerStop} pts.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            IconText(
                                icon = Icons.Rounded.LocationSearching,
                                text = "Waiting for your location… allow location access to unlock stops.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            items(uiState.stops, key = { it.placeId }) { stop ->
                StopCard(
                    stop = stop,
                    onClick = { onStopClick(stop.placeId) },
                    onSimulateArrival = { huntViewModel.simulateArrival(stop.placeId) }
                )
            }
        }
    }

    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            title = { Text("End this hunt?") },
            text = { Text("You keep the points you've earned, but you won't get the completion bonus.") },
            confirmButton = {
                TextButton(onClick = {
                    showEndDialog = false
                    huntViewModel.endHunt()
                }) { Text("End hunt") }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) { Text("Keep hunting") }
            }
        )
    }
}

@Composable
private fun StopCard(stop: StopUi, onClick: () -> Unit, onSimulateArrival: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (stop.isUnlocked) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // --- Photo if revealed, otherwise a mystery tile ---
            Box(
                Modifier.size(84.dp).clip(MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                if (stop.isRevealed) {
                    PlaceImage(stop.imageUrl, stop.name, Modifier.fillMaxSize())
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.QuestionMark,
                                contentDescription = "Mystery stop",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (stop.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = if (stop.isUnlocked) "Found" else "Locked",
                        tint = if (stop.isUnlocked) FoundGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        if (stop.isRevealed) " ${stop.name}" else " Mystery stop #${stop.order}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    if (stop.isRevealed && !stop.isUnlocked) stop.description else stop.riddle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconText(
                        icon = if (stop.isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Place,
                        text = when {
                            stop.isUnlocked -> "Found · +${stop.points} pts"
                            stop.distanceMeters != null -> "${formatDistance(stop.distanceMeters)} away"
                            else -> "Distance unknown"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        iconTint = if (stop.isUnlocked) FoundGreen else MaterialTheme.colorScheme.primary,
                        iconSize = 16.dp,
                        modifier = Modifier.weight(1f)
                    )
                    if (BuildConfig.DEBUG && !stop.isUnlocked) {
                        TextButton(onClick = onSimulateArrival) {
                            IconText(icon = Icons.Rounded.BugReport, text = "Arrive", iconSize = 16.dp)
                        }
                    }
                }
            }
        }
    }
}
