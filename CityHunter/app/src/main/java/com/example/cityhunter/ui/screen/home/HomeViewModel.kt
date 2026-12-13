package com.example.cityhunter.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityhunter.data.local.CityWithStats
import com.example.cityhunter.data.local.HuntEntity
import com.example.cityhunter.data.remote.AuthRepository
import com.example.cityhunter.data.remote.UserProfile
import com.example.cityhunter.data.remote.UserRepository
import com.example.cityhunter.data.repository.HuntRepository
import com.example.cityhunter.data.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CityCardModel(
    val id: String,
    val name: String,
    val country: String,
    val code: String,
    val placeCount: Int,
    val coverUrl: String?
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val displayName: String = "",
    val totalPoints: Long = 0,
    val huntsCompleted: Long = 0,
    val activeHunt: HuntEntity? = null,
    val activeHuntCityName: String? = null,
    val cities: List<CityCardModel> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val placeRepository: PlaceRepository,
    userRepository: UserRepository,
    huntRepository: HuntRepository
) : ViewModel() {

    private val user = authRepository.currentUser
    private val coverUrls = MutableStateFlow<Map<String, String?>>(emptyMap())

    val uiState: StateFlow<HomeUiState> = combine(
        placeRepository.observeCities(),
        user?.let { userRepository.observeProfile(it.uid) } ?: flowOf(null),
        user?.let { huntRepository.observeActiveHunt(it.uid) } ?: flowOf(null),
        coverUrls
    ) { cities: List<CityWithStats>, profile: UserProfile?, activeHunt: HuntEntity?, covers: Map<String, String?> ->
        HomeUiState(
            isLoading = cities.isEmpty(),
            displayName = profile?.displayName ?: user?.displayName.orEmpty(),
            totalPoints = profile?.totalPoints ?: 0,
            huntsCompleted = profile?.huntsCompleted ?: 0,
            activeHunt = activeHunt,
            activeHuntCityName = cities.firstOrNull { it.city.id == activeHunt?.cityId }?.city?.name,
            cities = cities.map { item ->
                CityCardModel(
                    id = item.city.id,
                    name = item.city.name,
                    country = item.city.country,
                    code = item.city.code,
                    placeCount = item.placeCount,
                    coverUrl = covers[item.city.id]
                )
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            placeRepository.ensureSeeded()
            coverUrls.value = COVER_PLACES.mapValues { (cityId, placeName) ->
                val places = placeRepository.getPlacesInCity(cityId)
                (places.firstOrNull { it.name == placeName } ?: places.firstOrNull())?.imageUrl
            }
        }
    }

    fun signOut() = authRepository.signOut()

    private companion object {
        // Best-known landmark per city, used as the city card photo
        val COVER_PLACES = mapOf(
            "budapest" to "Hungarian Parliament Building",
            "vienna" to "Schönbrunn Palace",
            "prague" to "Charles Bridge",
            "paris" to "Eiffel Tower",
            "london" to "Tower Bridge",
            "nyc" to "Brooklyn Bridge"
        )
    }
}
