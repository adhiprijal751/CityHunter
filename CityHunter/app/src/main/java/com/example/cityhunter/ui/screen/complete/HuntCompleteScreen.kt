package com.example.cityhunter.ui.screen.complete

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cityhunter.ui.components.HeroIcon
import com.example.cityhunter.ui.components.IconText
import com.example.cityhunter.ui.components.LoadingBox

@Composable
fun HuntCompleteScreen(
    huntId: Long,
    onHomeClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    completeViewModel: HuntCompleteViewModel = hiltViewModel()
) {
    LaunchedEffect(huntId) { completeViewModel.load(huntId) }
    val uiState by completeViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { innerPadding ->
        if (uiState.isLoading) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            HeroIcon(
                icon = if (uiState.completed) Icons.Rounded.EmojiEvents else Icons.Rounded.Flag,
                container = MaterialTheme.colorScheme.tertiary,
                tint = MaterialTheme.colorScheme.onTertiary,
                size = 112.dp
            )
            Text(
                if (uiState.completed) "Hunt complete!" else "Hunt ended",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "You found ${uiState.foundStops.size} of ${uiState.totalStops} stops in ${uiState.cityName}.",
                textAlign = TextAlign.Center
            )

            // --- Points breakdown ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.foundStops.forEach { stop ->
                        BreakdownRow(stop.place.name, "+${stop.stop.points}", icon = Icons.Rounded.Place)
                    }
                    if (uiState.bonus > 0) BreakdownRow("Completion bonus", "+${uiState.bonus}", icon = Icons.Rounded.CardGiftcard)
                    HorizontalDivider()
                    BreakdownRow("Total", "${uiState.totalPoints} pts", bold = true)
                }
            }

            Button(onClick = onLeaderboardClick, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Leaderboard, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("See the leaderboard")
            }
            OutlinedButton(onClick = onHomeClick, modifier = Modifier.fillMaxWidth()) {
                Text("Back home")
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, bold: Boolean = false, icon: ImageVector? = null) {
    val style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconText(
            icon = icon,
            text = label,
            style = style,
            iconTint = MaterialTheme.colorScheme.primary,
            iconSize = 18.dp,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = style)
    }
}
