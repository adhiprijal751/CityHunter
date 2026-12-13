package com.example.cityhunter.ui.screen.stop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.data.local.StopWithPlace
import com.example.cityhunter.data.local.VerificationMethod
import com.example.cityhunter.data.repository.HuntRepository
import com.example.cityhunter.data.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// --- Wikipedia "Learn more" states (Retrofit call) ---
sealed interface SummaryUiState {
    data object Hidden : SummaryUiState   // stop still secret in Riddle mode
    data object Loading : SummaryUiState
    data class Success(val text: String) : SummaryUiState
    data class Error(val message: String) : SummaryUiState
}

data class StopDetailUiState(
    val stop: StopWithPlace? = null,
    val isRevealed: Boolean = false,
    val summary: SummaryUiState = SummaryUiState.Hidden
)

@HiltViewModel
class StopDetailViewModel @Inject constructor(
    private val huntRepository: HuntRepository,
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StopDetailUiState())
    val uiState: StateFlow<StopDetailUiState> = _uiState.asStateFlow()

    private var huntId: Long? = null
    private var placeId: Long? = null
    private var summaryRequested = false

    fun load(huntId: Long, placeId: Long) {
        if (this.huntId == huntId && this.placeId == placeId) return
        this.huntId = huntId
        this.placeId = placeId
        viewModelScope.launch {
            combine(huntRepository.observeHunt(huntId), huntRepository.observeStops(huntId)) { hunt, stops ->
                val stop = stops.firstOrNull { it.place.id == placeId }
                val revealed = stop != null && (stop.isUnlocked || hunt?.mode == HuntMode.EXPLORE)
                stop to revealed
            }.collect { (stop, revealed) ->
                _uiState.update { it.copy(stop = stop, isRevealed = revealed) }
                if (revealed && !summaryRequested) loadSummary()
            }
        }
    }

    fun loadSummary() {
        val id = placeId ?: return
        summaryRequested = true
        _uiState.update { it.copy(summary = SummaryUiState.Loading) }
        viewModelScope.launch {
            val summary = try {
                placeRepository.getWikipediaSummary(id)
                    ?.let { SummaryUiState.Success(it) }
                    ?: SummaryUiState.Error("No summary available.")
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                SummaryUiState.Error("Couldn't load Wikipedia. Check your connection.")
            }
            _uiState.update { it.copy(summary = summary) }
        }
    }

    // --- Demo fallback in debug builds ---
    fun simulateArrival() {
        val hunt = huntId ?: return
        val place = placeId ?: return
        viewModelScope.launch { huntRepository.unlockStop(hunt, place, VerificationMethod.DEBUG) }
    }
}
