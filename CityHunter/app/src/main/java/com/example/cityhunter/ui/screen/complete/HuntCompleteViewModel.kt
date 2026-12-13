package com.example.cityhunter.ui.screen.complete

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityhunter.data.local.HuntStatus
import com.example.cityhunter.data.local.StopWithPlace
import com.example.cityhunter.data.repository.HuntRepository
import com.example.cityhunter.data.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HuntCompleteUiState(
    val isLoading: Boolean = true,
    val completed: Boolean = false,
    val cityName: String = "",
    val foundStops: List<StopWithPlace> = emptyList(),
    val totalStops: Int = 0,
    val stopPoints: Int = 0,
    val bonus: Int = 0,
    val totalPoints: Int = 0
)

@HiltViewModel
class HuntCompleteViewModel @Inject constructor(
    private val huntRepository: HuntRepository,
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HuntCompleteUiState())
    val uiState: StateFlow<HuntCompleteUiState> = _uiState.asStateFlow()
    private var huntId: Long? = null

    fun load(huntId: Long) {
        if (this.huntId == huntId) return
        this.huntId = huntId
        viewModelScope.launch {
            val hunt = huntRepository.observeHunt(huntId).filterNotNull().first()
            val stops = huntRepository.observeStops(huntId).first()
            val found = stops.filter { it.isUnlocked }
            _uiState.value = HuntCompleteUiState(
                isLoading = false,
                completed = hunt.status == HuntStatus.COMPLETED,
                cityName = placeRepository.getCity(hunt.cityId)?.name.orEmpty(),
                foundStops = found,
                totalStops = stops.size,
                stopPoints = found.sumOf { it.stop.points },
                bonus = hunt.bonusPoints,
                totalPoints = hunt.points
            )
        }
    }
}
