package org.example.project.data

import org.example.project.model.MusicTrack
import java.io.File
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.UnsupportedAudioFileException

actual object LocalMusicLoader {

    actual fun loadMusicFromDirectory(path: String): List<MusicTrack> {
        val directory = File(path)
        if (!directory.exists() || !directory.isDirectory) return emptyList()

        val supportedExtensions = setOf("mp3", "wav", "flac", "ogg", "m4a", "aac")
        val tracks = mutableListOf<MusicTrack>()

        directory.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in supportedExtensions }
            .forEach { file ->
                val duration = extractDuration(file)
                tracks.add(
                    MusicTrack(
                        id = file.absolutePath.hashCode().toString(),
                        title = file.nameWithoutExtension,
                        artist = "Unknown Artist",
                        album = file.parentFile?.name ?: "Unknown Album",
                        duration = duration,
                        filePath = file.absolutePath,
                        albumArt = null
                    )
                )
            }

        return tracks.sortedBy { it.title }
    }

    /**
     * Attempts to extract audio duration via Java Sound API.
     * Falls back to 0 for formats not supported by the JVM audio system (e.g., MP3 without plugins).
     */
    private fun extractDuration(file: File): Long {
        return try {
            val format = AudioSystem.getAudioFileFormat(file)
            val frames = format.frameLength.toLong()
            val frameRate = format.format.frameRate
            if (frames > 0 && frameRate > 0) {
                (frames / frameRate * 1000).toLong()
            } else {
                0L
            }
        } catch (e: UnsupportedAudioFileException) {
            0L
        } catch (e: Exception) {
            0L
        }
    }
}