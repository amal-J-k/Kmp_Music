package org.example.project.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import org.example.project.data.LocalMusicLoader
import org.example.project.PlaybackService

/**
 * Android actual implementation using Media3 ExoPlayer for background playback.
 */
actual class MusicPlayer actual constructor() {

    private var exoPlayer: ExoPlayer? = null
    private var completionListener: (() -> Unit)? = null
    private val context: Context = LocalMusicLoader.getContext()

    init {
        exoPlayer = ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        completionListener?.invoke()
                    }
                }
            })
        }
        
        // Start the PlaybackService to ensure background capability
        try {
            val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            MediaController.Builder(context, sessionToken).buildAsync()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual fun play(filePath: String) {
        exoPlayer?.let { player ->
            val mediaItem = MediaItem.fromUri(filePath)
            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()
        }
    }

    actual fun pause() {
        exoPlayer?.pause()
    }

    actual fun resume() {
        exoPlayer?.play()
    }

    actual fun stop() {
        exoPlayer?.stop()
    }

    actual fun seekTo(positionMs: Long) {
        exoPlayer?.seekTo(positionMs)
    }

    actual fun getCurrentPosition(): Long {
        return exoPlayer?.currentPosition ?: 0L
    }

    actual fun getDuration(): Long {
        val duration = exoPlayer?.duration ?: 0L
        return if (duration < 0) 0L else duration
    }

    actual fun isPlaying(): Boolean {
        return exoPlayer?.isPlaying ?: false
    }

    actual fun setOnCompletionListener(listener: () -> Unit) {
        completionListener = listener
    }

    actual fun release() {
        exoPlayer?.release()
        exoPlayer = null
    }
}
