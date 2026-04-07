package org.example.project.model

import kotlinx.serialization.Serializable

@Serializable
data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val filePath: String,
    val albumArt: String? = null
) {
    fun formattedDuration(): String {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val secondsStr = if (seconds < 10) "0$seconds" else "$seconds"
        return "$minutes:$secondsStr"
    }
}