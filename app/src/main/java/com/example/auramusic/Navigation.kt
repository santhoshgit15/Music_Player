package com.example.auramusic

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.auramusic.ui.screens.ShellScreen
import com.example.auramusic.ui.screens.SplashScreen
import com.example.auramusic.ui.viewmodel.AuraViewModelFactory
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.LibraryViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.ui.viewmodel.SearchViewModel

@Composable
fun MainNavigation() {
    // 1. Initialize the Navigation3 backstack with Splash as the default entry key
    val backStack = rememberNavBackStack(Splash)

    // 2. Fetch the dependency injection container from AuraApplication
    val context = LocalContext.current.applicationContext as AuraApplication
    val repository = context.container.musicRepository
    val connection = context.container.playbackConnection
    val factory = AuraViewModelFactory(repository, connection)

    // 3. Scoped ViewModels setup for active shell sessions
    val musicViewModel: MusicViewModel = viewModel(factory = factory)
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val libraryViewModel: LibraryViewModel = viewModel(factory = factory)
    val searchViewModel: SearchViewModel = viewModel(factory = factory)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            // A. SPLASH ROUTE
            entry<Splash> {
                SplashScreen(
                    onSplashFinished = {
                        backStack.removeLastOrNull() // pop Splash
                        backStack.add(Shell)         // push Shell
                    }
                )
            }

            // B. MAIN SHELL CONTAINER ROUTE (includes all bottom tabs & floating player overlays)
            entry<Shell> {
                ShellScreen(
                    onNavigate = { key -> backStack.add(key) },
                    musicViewModel = musicViewModel,
                    homeViewModel = homeViewModel,
                    libraryViewModel = libraryViewModel,
                    searchViewModel = searchViewModel
                )
            }
        }
    )
}
