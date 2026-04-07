package org.example.project.player

/**
 * Cross-platform audio player interface.
 * Actual implementations: MusicPlayer.android.kt, MusicPlayer.jvm.kt
 */
expect class MusicPlayer() {
    fun play(filePath: String)
    fun pause()
    fun resume()
    fun stop()
    fun seekTo(positionMs: Long)
    fun getCurrentPosition(): Long
    fun getDuration(): Long
    fun isPlaying(): Boolean
    fun setOnCompletionListener(listener: () -> Unit)
    fun release()
}