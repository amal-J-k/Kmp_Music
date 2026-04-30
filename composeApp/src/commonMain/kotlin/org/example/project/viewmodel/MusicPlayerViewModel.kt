package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.data.LocalMusicLoader
import org.example.project.data.MusicRepository
import org.example.project.model.MusicTrack
import org.example.project.player.MusicPlayer
import org.example.project.state.MusicPlayerState
import org.example.project.state.PlayerAction

class MusicPlayerViewModel : ViewModel() {

    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private val player = MusicPlayer()
    private val repository = MusicRepository()
    private var progressJob: Job? = null
    private var searchJob: Job? = null
    private var lastSelectedPath: String = ""

    init {
        player.setOnCompletionListener { onTrackComplete() }
        loadTrendingOnline()
    }

    private fun loadTrendingOnline() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val tracks = repository.getTrendingTracks()
            _state.value = _state.value.copy(onlineTracks = tracks, isLoading = false)
        }
    }

    fun searchOnline(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            loadTrendingOnline()
            return
        }
        searchJob = viewModelScope.launch {
            delay(500) // Debounce
            _state.value = _state.value.copy(isLoading = true)
            val results = repository.searchOnlineTracks(query)
            _state.value = _state.value.copy(onlineTracks = results, isLoading = false)
        }
    }

    fun dispatch(action: PlayerAction) {
        when (action) {
            is PlayerAction.LoadTrack -> loadTrack(action.track)
            is PlayerAction.Play     -> play()
            is PlayerAction.Pause    -> pause()
            is PlayerAction.Next     -> playNext()
            is PlayerAction.Previous -> playPrevious()
            is PlayerAction.Seek     -> seekTo(action.position)
            is PlayerAction.ChangeTab -> {
                _state.value = _state.value.copy(selectedLibraryTab = action.index)
            }
        }
    }

    fun loadLibraryFromPath(path: String) {
        val pathToLoad = if (path.isBlank()) lastSelectedPath else path
        lastSelectedPath = pathToLoad
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val tracks = LocalMusicLoader.loadMusicFromDirectory(pathToLoad)
                _state.value = _state.value.copy(playlist = tracks, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to load music: ${e.message}"
                )
            }
        }
    }

    fun setPlaylist(tracks: List<MusicTrack>) {
        _state.value = _state.value.copy(
            playlist = tracks,
            isLoading = false,
            error = null
        )
    }

    private fun loadTrack(track: MusicTrack) {
        val isOnline = track.filePath.startsWith("http")
        val activeList = if (isOnline) _state.value.onlineTracks else _state.value.playlist
        
        val index = activeList.indexOfFirst { it.id == track.id }
        
        player.play(track.filePath)
        _state.value = _state.value.copy(
            currentTrack = track,
            currentIndex = if (index >= 0) index else _state.value.currentIndex,
            isPlaying = true,
            currentPosition = 0L,
            duration = if (track.duration > 0) track.duration else player.getDuration()
        )
        
        if (isOnline) {
            viewModelScope.launch {
                val suggestions = repository.getSongSuggestions(track.id)
                if (suggestions.isNotEmpty()) {
                    val newList = listOf(track) + suggestions.filter { it.id != track.id }
                    _state.value = _state.value.copy(onlineTracks = newList, currentIndex = 0)
                }
            }
        }
        
        startProgressTracking()
    }

    private fun play() {
        if (_state.value.currentTrack == null) return
        if (!player.isPlaying()) {
            player.resume()
            _state.value = _state.value.copy(isPlaying = true)
            startProgressTracking()
        }
    }

    private fun pause() {
        player.pause()
        stopProgressTracking()
        _state.value = _state.value.copy(isPlaying = false)
    }

    private fun playNext() {
        val currentTrack = _state.value.currentTrack ?: return
        val isOnline = currentTrack.filePath.startsWith("http")
        val activeList = if (isOnline) _state.value.onlineTracks else _state.value.playlist
        
        if (activeList.isEmpty()) return
        val nextIndex = (_state.value.currentIndex + 1) % activeList.size
        loadTrack(activeList[nextIndex])
    }

    private fun playPrevious() {
        val currentTrack = _state.value.currentTrack ?: return
        val isOnline = currentTrack.filePath.startsWith("http")
        val activeList = if (isOnline) _state.value.onlineTracks else _state.value.playlist

        if (activeList.isEmpty()) return
        val prevIndex = if (_state.value.currentPosition > 3_000L) {
            _state.value.currentIndex
        } else {
            val idx = _state.value.currentIndex - 1
            if (idx < 0) activeList.size - 1 else idx
        }
        loadTrack(activeList[prevIndex])
    }

    private fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
        _state.value = _state.value.copy(currentPosition = positionMs)
    }

    private fun onTrackComplete() {
        playNext()
    }

    private fun startProgressTracking() {
        stopProgressTracking()
        progressJob = viewModelScope.launch {
            while (true) {
                delay(500)
                val position = player.getCurrentPosition()
                val duration = player.getDuration()
                _state.value = _state.value.copy(
                    currentPosition = position,
                    duration = if (duration > 0L) duration else _state.value.duration
                )
            }
        }
    }

    private fun stopProgressTracking() {
        progressJob?.cancel()
        progressJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopProgressTracking()
        player.release()
    }
}
