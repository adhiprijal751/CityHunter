package com.example.cityhunter.ui.screen.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.ui.components.IconText
import com.example.cityhunter.ui.components.InterestIcons
import com.example.cityhunter.ui.components.rememberLocationPermissionRequest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HuntSetupScreen(
    cityId: String,
    onBackClick: () -> Unit,
    onHuntStarted: (Long) -> Unit,
    setupViewModel: HuntSetupViewModel = hiltViewModel()
) {
    LaunchedEffect(cityId) { setupViewModel.load(cityId) }
    val uiState by setupViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.startedHuntId) {
        uiState.startedHuntId?.let(onHuntStarted)
    }

    // Ask for location first, so the route starts where the player is. Starting still works without it.
    val requestLocation = rememberLocationPermissionRequest { setupViewModel.startHunt() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New hunt in ${uiState.cityName}") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Time budget ---
            IconText(
                icon = Icons.Rounded.Schedule,
                text = "How much time do you have?",
                style = MaterialTheme.typography.titleMedium,
                iconTint = MaterialTheme.colorScheme.primary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.timeOptions.forEach { option ->
                    FilterChip(
                        selected = option.id == uiState.selectedTimeOptionId,
                        onClick = { setupViewModel.selectTimeOption(option.id) },
                        label = { Text(option.label) }
                    )
                }
            }

            // --- Interests ---
            IconText(
                icon = Icons.Rounded.Favorite,
                text = "What are you into?",
                style = MaterialTheme.typography.titleMedium,
                iconTint = MaterialTheme.colorScheme.primary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.interests.forEach { interest ->
                    FilterChip(
                        selected = interest.id in uiState.selectedInterests,
                        onClick = { setupViewModel.toggleInterest(interest.id) },
                        label = { Text(interest.label) },
                        leadingIcon = {
                            Icon(
                                InterestIcons.forName(interest.icon),
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        }
                    )
                }
            }

            // --- Mode ---
            IconText(
                icon = Icons.Rounded.SportsEsports,
                text = "Pick your style",
                style = MaterialTheme.typography.titleMedium,
                iconTint = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeCard(
                    icon = Icons.AutoMirrored.Rounded.ManageSearch,
                    title = "Riddle",
                    description = "Stops stay secret until you find them. ${uiState.riddlePoints} pts each.",
                    selected = uiState.mode == HuntMode.RIDDLE,
                    onClick = { setupViewModel.selectMode(HuntMode.RIDDLE) },
                    modifier = Modifier.weight(1f)
                )
                ModeCard(
                    icon = Icons.Rounded.Explore,
                    title = "Explore",
                    description = "See every stop up front. ${uiState.explorePoints} pts each.",
                    selected = uiState.mode == HuntMode.EXPLORE,
                    onClick = { setupViewModel.selectMode(HuntMode.EXPLORE) },
                    modifier = Modifier.weight(1f)
                )
            }

            val errorMessage = uiState.errorMessage
            if (errorMessage != null) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = requestLocation,
                enabled = !uiState.isStarting,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (uiState.isStarting) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Start the hunt!", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    icon: ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onSecondary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
    }
}
