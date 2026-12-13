package com.example.cityhunter.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.cityhunter.data.remote.AuthRepository
import com.example.cityhunter.ui.screen.auth.AuthScreen
import com.example.cityhunter.ui.screen.complete.HuntCompleteScreen
import com.example.cityhunter.ui.screen.home.HomeScreen
import com.example.cityhunter.ui.screen.hunt.ActiveHuntScreen
import com.example.cityhunter.ui.screen.leaderboard.LeaderboardScreen
import com.example.cityhunter.ui.screen.setup.HuntSetupScreen
import com.example.cityhunter.ui.screen.stop.StopDetailScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// --- Decides the first screen: Home if signed in, otherwise Auth ---
@HiltViewModel
class SessionViewModel @Inject constructor(authRepository: AuthRepository) : ViewModel() {
    val isSignedIn: Boolean = authRepository.currentUser != null
}

// --- Replaces the whole back stack (after sign in / sign out) ---
private fun MutableList<NavKey>.resetTo(route: NavKey) {
    clear()
    add(route)
}

@Composable
fun CityHunterNavigation(
    modifier: Modifier = Modifier,
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val backStack = rememberNavBackStack(if (sessionViewModel.isSignedIn) HomeRoute else AuthRoute)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        // --- Per-screen saved state + per-screen ViewModels ---
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        // --- Route key -> screen ---
        entryProvider = entryProvider {
            entry<AuthRoute> {
                AuthScreen(onSignedIn = { backStack.resetTo(HomeRoute) })
            }
            entry<HomeRoute> {
                HomeScreen(
                    onCityClick = { cityId -> backStack.add(HuntSetupRoute(cityId)) },
                    onResumeHunt = { huntId -> backStack.add(ActiveHuntRoute(huntId)) },
                    onLeaderboardClick = { backStack.add(LeaderboardRoute) },
                    onSignedOut = { backStack.resetTo(AuthRoute) }
                )
            }
            entry<HuntSetupRoute> { route ->
                HuntSetupScreen(
                    cityId = route.cityId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onHuntStarted = { huntId ->
                        backStack.removeLastOrNull() // back from the hunt goes Home, not to setup
                        backStack.add(ActiveHuntRoute(huntId))
                    }
                )
            }
            entry<ActiveHuntRoute> { route ->
                ActiveHuntScreen(
                    huntId = route.huntId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onStopClick = { placeId -> backStack.add(StopDetailRoute(route.huntId, placeId)) },
                    onHuntFinished = {
                        backStack.resetTo(HomeRoute)
                        backStack.add(HuntCompleteRoute(route.huntId))
                    }
                )
            }
            entry<StopDetailRoute> { route ->
                StopDetailScreen(
                    huntId = route.huntId,
                    placeId = route.placeId,
                    onBackClick = { backStack.removeLastOrNull() }
                )
            }
            entry<HuntCompleteRoute> { route ->
                HuntCompleteScreen(
                    huntId = route.huntId,
                    onHomeClick = { backStack.resetTo(HomeRoute) },
                    onLeaderboardClick = {
                        backStack.resetTo(HomeRoute)
                        backStack.add(LeaderboardRoute)
                    }
                )
            }
            entry<LeaderboardRoute> {
                LeaderboardScreen(onBackClick = { backStack.removeLastOrNull() })
            }
        }
    )
}
