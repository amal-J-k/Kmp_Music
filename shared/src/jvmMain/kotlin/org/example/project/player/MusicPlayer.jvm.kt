package org.example.project.player

import java.io.File
import java.net.URL
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineEvent

/**
 * JVM (Desktop) actual implementation using Java Sound API (Clip).
 * Supports local files and basic online streaming via URL.
 */
actual class MusicPlayer actual constructor() {

    private var clip: Clip? = null
    private var completionListener: (() -> Unit)? = null
    private var pausePositionMicros: Long = 0L

    actual fun play(filePath: String) {
        try {
            stop()
            val audioStream = if (filePath.startsWith("http")) {
                AudioSystem.getAudioInputStream(URL(filePath))
            } else {
                AudioSystem.getAudioInputStream(File(filePath))
            }
            
            clip = AudioSystem.getClip().apply {
                open(audioStream)
                addLineListener { event ->
                    if (event.type == LineEvent.Type.STOP
                        && microsecondPosition >= microsecondLength - 10_000L
                    ) {
                        completionListener?.invoke()
                    }
                }
                start()
            }
            pausePositionMicros = 0L
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual fun pause() {
        clip?.let {
            pausePositionMicros = it.microsecondPosition
            it.stop()
        }
    }

    actual fun resume() {
        clip?.let {
            it.microsecondPosition = pausePositionMicros
            it.start()
        }
    }

    actual fun stop() {
        clip?.stop()
        clip?.close()
        clip = null
        pausePositionMicros = 0L
    }

    actual fun seekTo(positionMs: Long) {
        clip?.microsecondPosition = positionMs * 1_000L
    }

    actual fun getCurrentPosition(): Long {
        return (clip?.microsecondPosition ?: 0L) / 1_000L
    }

    actual fun getDuration(): Long {
        return (clip?.microsecondLength ?: 0L) / 1_000L
    }

    actual fun isPlaying(): Boolean {
        return clip?.isRunning ?: false
    }

    actual fun setOnCompletionListener(listener: () -> Unit) {
        completionListener = listener
    }

    actual fun release() {
        stop()
    }
}