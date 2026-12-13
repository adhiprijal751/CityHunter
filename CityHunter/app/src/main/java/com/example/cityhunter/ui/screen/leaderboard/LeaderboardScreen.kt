package com.example.cityhunter.ui.screen.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cityhunter.data.remote.UserProfile
import com.example.cityhunter.ui.components.IconText
import com.example.cityhunter.ui.components.LoadingBox
import com.example.cityhunter.ui.components.MessageBox
import com.example.cityhunter.ui.components.PointsPill
import com.example.cityhunter.ui.theme.MedalBronze
import com.example.cityhunter.ui.theme.MedalGold
import com.example.cityhunter.ui.theme.MedalSilver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    onBackClick: () -> Unit,
    leaderboardViewModel: LeaderboardViewModel = hiltViewModel()
) {
    val uiState by leaderboardViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    IconText(
                        icon = Icons.Rounded.Leaderboard,
                        text = "Leaderboard",
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconSize = 26.dp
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
        when (val state = uiState) {
            LeaderboardUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))
            is LeaderboardUiState.Error -> MessageBox(Icons.Rounded.ErrorOutline, state.message, Modifier.padding(innerPadding))
            is LeaderboardUiState.Success -> {
                if (state.entries.isEmpty()) {
                    MessageBox(Icons.Rounded.Public, "No hunters yet. Be the first!", Modifier.padding(innerPadding))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(state.entries, key = { _, entry -> entry.uid }) { index, entry ->
                            LeaderboardRow(rank = index + 1, entry = entry, isMe = entry.uid == state.myUid)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, entry: UserProfile, isMe: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Top 3 get a tinted medal, everyone else a "#rank" label
            val medalColor = when (rank) {
                1 -> MedalGold
                2 -> MedalSilver
                3 -> MedalBronze
                else -> null
            }
            Box(Modifier.width(48.dp)) {
                if (medalColor != null) {
                    Icon(
                        Icons.Rounded.MilitaryTech,
                        contentDescription = "Rank $rank",
                        tint = medalColor,
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    Text("#$rank", style = MaterialTheme.typography.titleLarge)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(entry.displayName + if (isMe) " (you)" else "", style = MaterialTheme.typography.titleMedium)
                Text("${entry.stopsUnlocked} stops · ${entry.huntsCompleted} hunts", style = MaterialTheme.typography.bodySmall)
            }
            PointsPill("${entry.totalPoints} pts")
        }
    }
}
