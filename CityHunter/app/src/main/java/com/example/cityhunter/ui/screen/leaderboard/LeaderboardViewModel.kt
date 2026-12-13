package com.example.cityhunter.ui.screen.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityhunter.data.remote.AuthRepository
import com.example.cityhunter.data.remote.UserProfile
import com.example.cityhunter.data.remote.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface LeaderboardUiState {
    data object Loading : LeaderboardUiState
    data class Success(val entries: List<UserProfile>, val myUid: String?) : LeaderboardUiState
    data class Error(val message: String) : LeaderboardUiState
}

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    userRepository: UserRepository,
    authRepository: AuthRepository
) : ViewModel() {
    private val myUid = authRepository.currentUser?.uid

    val uiState: StateFlow<LeaderboardUiState> = userRepository.observeLeaderboard()
        .map { result ->
            result.fold(
                onSuccess = { LeaderboardUiState.Success(it, myUid) },
                onFailure = { LeaderboardUiState.Error("Couldn't load the leaderboard: ${it.message}") }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeaderboardUiState.Loading)
}
