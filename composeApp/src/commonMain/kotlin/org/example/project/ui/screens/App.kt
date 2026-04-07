package org.example.project.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.project.ui.components.MiniPlayer
import org.example.project.viewmodel.MusicPlayerViewModel
import org.example.project.state.PlayerAction

@Composable
fun App() {
    // Fixed: Using ViewModel with a custom factory to avoid UnsupportedOperationException on Desktop
    val viewModel: MusicPlayerViewModel = viewModel { MusicPlayerViewModel() }
    
    var currentScreen by remember { mutableStateOf(Screen.Library) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentScreen) {
                        Screen.Library -> LibraryScreen(
                            state = state,
                            onTrackSelected = { track ->
                                viewModel.dispatch(PlayerAction.LoadTrack(track))
                                currentScreen = Screen.Player
                            },
                            onDirectorySelected = { path ->
                                viewModel.loadLibraryFromPath(path)
                            },
                            onSearchOnline = { query ->
                                viewModel.searchOnline(query)
                            }
                        )
                        Screen.Player -> PlayerScreen(
                            state = state,
                            onBack = { currentScreen = Screen.Library },
                            onAction = { action -> viewModel.dispatch(action) }
                        )
                    }
                }

                // MiniPlayer slides in when a track is loaded and we're on Library screen
                AnimatedVisibility(
                    visible = state.currentTrack != null && currentScreen == Screen.Library,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it }
                ) {
                    state.currentTrack?.let { track ->
                        val progress = if (state.duration > 0) state.currentPosition.toFloat() / state.duration else 0f
                        MiniPlayer(
                            track = track,
                            isPlaying = state.isPlaying,
                            progress = progress,
                            onPlayPause = {
                                if (state.isPlaying) viewModel.dispatch(PlayerAction.Pause)
                                else viewModel.dispatch(PlayerAction.Play)
                            },
                            onClick = { currentScreen = Screen.Player }
                        )
                    }
                }
            }
        }
    }
}

enum class Screen { Library, Player }