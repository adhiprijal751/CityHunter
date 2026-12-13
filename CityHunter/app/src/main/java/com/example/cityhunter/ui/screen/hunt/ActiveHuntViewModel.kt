package com.example.cityhunter.ui.screen.hunt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityhunter.data.local.HuntMode
import com.example.cityhunter.data.local.HuntStatus
import com.example.cityhunter.data.local.StopWithPlace
import com.example.cityhunter.data.local.VerificationMethod
import com.example.cityhunter.data.repository.HuntRepository
import com.example.cityhunter.data.repository.PlaceRepository
import com.example.cityhunter.domain.LatLon
import com.example.cityhunter.domain.LocationTracker
import com.example.cityhunter.domain.ScoringEngine
import com.example.cityhunter.domain.StopVerifier
import com.example.cityhunter.domain.VerificationEvidence
import com.example.cityhunter.domain.distanceMeters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

data class StopUi(
    val placeId: Long,
    val order: Int,
    val name: String,
    val riddle: String,
    val description: String,
    val imageUrl: String?,
    val isUnlocked: Boolean,
    val isRevealed: Boolean, // name + photo visible (unlocked, or Explore mode)
    val points: Int,
    val distanceMeters: Double?
)

data class ActiveHuntUiState(
    val isLoading: Boolean = true,
    val cityName: String = "",
    val mode: String = HuntMode.RIDDLE,
    val stops: List<StopUi> = emptyList(),
    val points: Int = 0,
    val pointsPerStop: Int = 0,
    val foundCount: Int = 0,
    val hasLocation: Boolean = false,
    val isFinished: Boolean = false
)

@HiltViewModel
class ActiveHuntViewModel @Inject constructor(
    private val huntRepository: HuntRepository,
    private val placeRepository: PlaceRepository,
    private val locationTracker: LocationTracker,
    private val stopVerifier: StopVerifier,
    private val scoringEngine: ScoringEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveHuntUiState())
    val uiState: StateFlow<ActiveHuntUiState> = _uiState.asStateFlow()

    // --- One-off messages for the snackbar ("You found ...!") ---
    private val _events = Channel<String>(Channel.BUFFERED)
    val events: Flow<String> = _events.receiveAsFlow()

    private var huntId: Long? = null
    private var mode: String = HuntMode.RIDDLE
    private var latestStops: List<StopWithPlace> = emptyList()
    private val lastLocation = MutableStateFlow<LatLon?>(null)
    private var trackingJob: Job? = null
    private val unlockMutex = Mutex()

    fun load(huntId: Long) {
        if (this.huntId == huntId) return
        this.huntId = huntId
        viewModelScope.launch {
            combine(
                huntRepository.observeHunt(huntId),
                huntRepository.observeStops(huntId),
                lastLocation
            ) { hunt, stops, location -> Triple(hunt, stops, location) }
                .collect { (hunt, stops, location) ->
                    if (hunt == null) return@collect
                    mode = hunt.mode
                    latestStops = stops
                    val cityName = _uiState.value.cityName.ifEmpty {
                        placeRepository.getCity(hunt.cityId)?.name.orEmpty()
                    }
                    _uiState.value = ActiveHuntUiState(
                        isLoading = false,
                        cityName = cityName,
                        mode = hunt.mode,
                        stops = stops.map { it.toUi(hunt.mode, location) },
                        points = hunt.points,
                        pointsPerStop = scoringEngine.unlockPoints(hunt.mode),
                        foundCount = stops.count { it.isUnlocked },
                        hasLocation = location != null,
                        isFinished = hunt.status != HuntStatus.ACTIVE
                    )
                }
        }
    }

    // --- Called once location permission is granted ---
    fun startTracking() {
        if (trackingJob != null || !locationTracker.hasPermission()) return
        trackingJob = viewModelScope.launch {
            locationTracker.locationUpdates().collect { position ->
                lastLocation.value = position
                checkForUnlocks(position)
            }
        }
    }

    private suspend fun checkForUnlocks(position: LatLon) {
        val reachable = latestStops.filter { stop ->
            !stop.isUnlocked && stopVerifier.isVerified(stop.place, VerificationEvidence.Location(position))
        }
        for (stop in reachable) unlock(stop.place.id, stopVerifier.method)
    }

    // --- Demo fallback in debug builds: unlock without walking there ---
    fun simulateArrival(placeId: Long) {
        viewModelScope.launch { unlock(placeId, VerificationMethod.DEBUG) }
    }

    private suspend fun unlock(placeId: Long, method: String) = unlockMutex.withLock {
        val id = huntId ?: return@withLock
        val result = huntRepository.unlockStop(id, placeId, method) ?: return@withLock
        _events.send("🎉 You found ${result.placeName}! +${result.points} pts")
        if (result.huntCompleted) _events.send("🏆 Hunt complete! +${result.bonus} bonus")
    }

    fun endHunt() {
        val id = huntId ?: return
        viewModelScope.launch { huntRepository.abandonHunt(id) }
    }

    private fun StopWithPlace.toUi(mode: String, location: LatLon?) = StopUi(
        placeId = place.id,
        order = stop.stopOrder,
        name = place.name,
        riddle = place.riddle,
        description = place.description,
        imageUrl = place.imageUrl,
        isUnlocked = isUnlocked,
        isRevealed = isUnlocked || mode == HuntMode.EXPLORE,
        points = stop.points,
        distanceMeters = location?.let { distanceMeters(it.lat, it.lon, place.lat, place.lon) }
    )
}
