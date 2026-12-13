package com.example.cityhunter.ui.screen.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.data.remote.AuthRepository
import com.example.cityhunter.data.repository.HuntRepository
import com.example.cityhunter.data.repository.PlaceRepository
import com.example.cityhunter.data.seed.Interest
import com.example.cityhunter.data.seed.TimeOption
import com.example.cityhunter.domain.LocationTracker
import com.example.cityhunter.domain.ScoringEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HuntSetupUiState(
    val cityName: String = "",
    val timeOptions: List<TimeOption> = emptyList(),
    val interests: List<Interest> = emptyList(),
    val selectedTimeOptionId: String? = null,
    val selectedInterests: Set<String> = emptySet(),
    val mode: String = HuntMode.RIDDLE,
    val riddlePoints: Int = 0,
    val explorePoints: Int = 0,
    val isStarting: Boolean = false,
    val errorMessage: String? = null,
    val startedHuntId: Long? = null
)

@HiltViewModel
class HuntSetupViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val huntRepository: HuntRepository,
    private val authRepository: AuthRepository,
    private val locationTracker: LocationTracker,
    scoringEngine: ScoringEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HuntSetupUiState(
            timeOptions = placeRepository.huntConfig.timeOptions,
            interests = placeRepository.interests,
            selectedTimeOptionId = placeRepository.huntConfig.timeOptions.firstOrNull()?.id,
            riddlePoints = scoringEngine.unlockPoints(HuntMode.RIDDLE),
            explorePoints = scoringEngine.unlockPoints(HuntMode.EXPLORE)
        )
    )
    val uiState: StateFlow<HuntSetupUiState> = _uiState.asStateFlow()

    private var cityId: String? = null

    fun load(cityId: String) {
        if (this.cityId == cityId) return
        this.cityId = cityId
        viewModelScope.launch {
            val city = placeRepository.getCity(cityId)
            _uiState.update { it.copy(cityName = city?.name.orEmpty()) }
        }
    }

    fun selectTimeOption(id: String) = _uiState.update { it.copy(selectedTimeOptionId = id) }
    fun selectMode(mode: String) = _uiState.update { it.copy(mode = mode) }
    fun toggleInterest(id: String) = _uiState.update {
        val updated = if (id in it.selectedInterests) it.selectedInterests - id else it.selectedInterests + id
        it.copy(selectedInterests = updated, errorMessage = null)
    }

    fun startHunt() {
        val state = _uiState.value
        val currentCityId = cityId ?: return
        val timeOptionId = state.selectedTimeOptionId ?: return
        val user = authRepository.currentUser ?: return
        if (state.selectedInterests.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Pick at least one interest.") }
            return
        }
        _uiState.update { it.copy(isStarting = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val huntId = huntRepository.startHunt(
                    userId = user.uid,
                    cityId = currentCityId,
                    timeOptionId = timeOptionId,
                    interests = state.selectedInterests,
                    mode = state.mode,
                    playerLocation = locationTracker.currentLocation() // null is fine: starts at the city center
                )
                _uiState.update {
                    if (huntId == null) it.copy(isStarting = false, errorMessage = "Not enough places here yet.")
                    else it.copy(isStarting = false, startedHuntId = huntId)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                _uiState.update { it.copy(isStarting = false, errorMessage = "Couldn't start the hunt: ${exception.message}") }
            }
        }
    }
}
