package org.example.project.data

import org.example.project.model.MusicTrack

/**
 * Expected interface for loading local music files.
 * Platform-specific implementations provided in androidMain, jvmMain, etc.
 */
expect object LocalMusicLoader {
    fun loadMusicFromDirectory(path: String): List<MusicTrack>

    // Optional: Add more expected functions as needed
    // fun getAlbumArt(filePath: String): ByteArray?
    // fun getDuration(filePath: String): Long
}