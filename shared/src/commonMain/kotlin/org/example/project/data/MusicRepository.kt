package org.example.project.data

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*
import org.example.project.model.MusicTrack

class MusicRepository {
    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    private val BASE_URL = "https://saavn.dev/api" 

    suspend fun searchOnlineTracks(query: String): List<MusicTrack> {
        return try {
            val response: JsonObject = httpClient.get("$BASE_URL/search/songs") {
                parameter("query", query)
            }.body()
            parseSongs(response)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getTrendingTracks(language: String = "telugu,tamil,kannada,malayalam"): List<MusicTrack> {
        return try {
            // Fetching trending songs for specific languages
            val response: JsonObject = httpClient.get("$BASE_URL/search/songs") {
                parameter("query", language.replace(",", " ") + " top hits 2024")
            }.body()
            parseSongs(response)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun parseSongs(response: JsonObject): List<MusicTrack> {
        val data = response["data"]?.jsonObject?.get("results")?.jsonArray ?: emptyList()
        
        return data.map { element ->
            val song = element.jsonObject
            val id = song["id"]?.jsonPrimitive?.content ?: ""
            val title = song["name"]?.jsonPrimitive?.content ?: "Unknown"
            val artist = song["primaryArtists"]?.jsonPrimitive?.content ?: "Unknown Artist"
            val album = song["album"]?.jsonObject?.get("name")?.jsonPrimitive?.content ?: "Unknown Album"
            
            val downloadUrlArray = song["downloadUrl"]?.jsonArray
            val filePath = downloadUrlArray?.lastOrNull()?.jsonObject?.get("link")?.jsonPrimitive?.content ?: ""
            
            val imageArray = song["image"]?.jsonArray
            val albumArt = imageArray?.lastOrNull()?.jsonObject?.get("link")?.jsonPrimitive?.content

            val duration = (song["duration"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L) * 1000

            MusicTrack(
                id = id,
                title = title,
                artist = artist,
                album = album,
                duration = duration,
                filePath = filePath,
                albumArt = albumArt
            )
        }
    }
}