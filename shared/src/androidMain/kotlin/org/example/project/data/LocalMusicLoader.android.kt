package org.example.project.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import org.example.project.model.MusicTrack

actual object LocalMusicLoader {

    private var appContext: Context? = null
    private var scanPending = false

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    actual fun loadMusicFromDirectory(path: String): List<MusicTrack> {
        val context = appContext ?: return emptyList()
        return queryMediaStore(context)
    }

    /**
     * Queries Android MediaStore for all audio files on the device.
     * Returns a list of MusicTrack objects with metadata from MediaStore.
     */
    fun loadAllTracks(): List<MusicTrack> {
        val context = appContext ?: return emptyList()
        return queryMediaStore(context)
    }

    private fun queryMediaStore(context: Context): List<MusicTrack> {
        val tracks = mutableListOf<MusicTrack>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID
        )

        // Only query music files, exclude very short clips (under 30 seconds)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 30000"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val albumId = cursor.getLong(albumIdCol)

                    // Build content URI for album art
                    val albumArtUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    ).toString()

                    tracks.add(
                        MusicTrack(
                            id = id.toString(),
                            title = cursor.getString(titleCol) ?: "Unknown Title",
                            artist = cursor.getString(artistCol) ?: "Unknown Artist",
                            album = cursor.getString(albumCol) ?: "Unknown Album",
                            duration = cursor.getLong(durationCol),
                            filePath = cursor.getString(dataCol) ?: "",
                            albumArt = albumArtUri
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return tracks
    }

    fun triggerScan() {
        scanPending = true
    }

    fun consumeScanPending(): Boolean {
        return if (scanPending) {
            scanPending = false
            true
        } else false
    }
}