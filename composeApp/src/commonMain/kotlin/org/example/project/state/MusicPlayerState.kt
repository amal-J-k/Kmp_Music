package org.example.project.state

import org.example.project.model.MusicTrack

data class MusicPlayerState(
    val currentTrack: MusicTrack? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val playlist: List<MusicTrack> = emptyList(),
    val onlineTracks: List<MusicTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedLibraryTab: Int = 0 // 0 for Local, 1 for Online
)

sealed class PlayerAction {
    data object Play : PlayerAction()
    data object Pause : PlayerAction()
    data object Next : PlayerAction()
    data object Previous : PlayerAction()
    data class Seek(val position: Long) : PlayerAction()
    data class LoadTrack(val track: MusicTrack) : PlayerAction()
    data class ChangeTab(val index: Int) : PlayerAction()
}
