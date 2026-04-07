package org.example.project.player

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log

/**
 * Android actual implementation using MediaPlayer for local and online playback.
 */
actual class MusicPlayer actual constructor() {

    private var mediaPlayer: MediaPlayer? = null
    private var completionListener: (() -> Unit)? = null

    actual fun play(filePath: String) {
        try {
            release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(filePath)
                setOnPreparedListener { 
                    it.start() 
                }
                setOnCompletionListener { 
                    completionListener?.invoke() 
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("MusicPlayer", "MediaPlayer Error: what=$what extra=$extra")
                    true
                }
                prepareAsync() // Better for network streams to avoid blocking UI
            }
        } catch (e: Exception) {
            Log.e("MusicPlayer", "Failed to play: $filePath", e)
        }
    }

    actual fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    actual fun resume() {
        mediaPlayer?.start()
    }

    actual fun stop() {
        mediaPlayer?.stop()
    }

    actual fun seekTo(positionMs: Long) {
        mediaPlayer?.seekTo(positionMs.toInt())
    }

    actual fun getCurrentPosition(): Long {
        return try {
            mediaPlayer?.currentPosition?.toLong() ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    actual fun getDuration(): Long {
        return try {
            mediaPlayer?.duration?.toLong() ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    actual fun isPlaying(): Boolean {
        return try {
            mediaPlayer?.isPlaying ?: false
        } catch (e: Exception) {
            false
        }
    }

    actual fun setOnCompletionListener(listener: () -> Unit) {
        completionListener = listener
    }

    actual fun release() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}