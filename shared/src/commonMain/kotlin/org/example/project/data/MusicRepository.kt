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

    private val BASE_URL = "https://saavn.sumit.co/api" 

    /**
     * Searches for songs using the Saavn API.
     */
    suspend fun searchOnlineTracks(query: String): List<MusicTrack> {
        if (query.isBlank()) return getTrendingTracks()
        
        return try {
            val response: JsonObject = httpClient.get("$BASE_URL/search/songs") {
                parameter("query", query)
                parameter("page", 0)
                parameter("limit", 20)
            }.body()
            
            parseSongs(response["data"])
        } catch (e: Exception) {
            println("Search error: ${e.message}")
            emptyList()
        }
    }

    /**
     * Fetches default trending/recommended tracks for various languages.
     */
    suspend fun getTrendingTracks(): List<MusicTrack> {
        val languages = listOf("telugu", "tamil", "hindi", "english")
        val tracks = mutableListOf<MusicTrack>()
        
        try {
            for (lang in languages) {
                val response: JsonObject = httpClient.get("$BASE_URL/search/songs") {
                    parameter("query", "$lang top hits")
                    parameter("limit", 10)
                }.body()
                tracks.addAll(parseSongs(response["data"]).take(5))
            }
        } catch (e: Exception) {
            println("Trending fetch error: ${e.message}")
        }
        
        return tracks.shuffled()
    }

    /**
     * Fetches song suggestions based on a song ID for infinite playback.
     */
    suspend fun getSongSuggestions(songId: String): List<MusicTrack> {
        return try {
            val response: JsonObject = httpClient.get("$BASE_URL/songs/$songId/suggestions") {
                parameter("limit", 20)
            }.body()
            parseSongs(response["data"])
        } catch (e: Exception) {
            println("Suggestions error: ${e.message}")
            emptyList()
        }
    }

    private fun parseSongs(data: JsonElement?): List<MusicTrack> {
        val results = when (data) {
            is JsonArray -> data
            is JsonObject -> data["results"]?.jsonArray
            else -> null
        } ?: return emptyList()
        
        return results.mapNotNull { element ->
            try {
                val song = element.jsonObject
                val id = song["id"]?.jsonPrimitive?.content ?: ""
                
                // API uses 'name' for songs in /search/songs and 'title' in global search
                val title = song["name"]?.jsonPrimitive?.content 
                    ?: song["title"]?.jsonPrimitive?.content 
                    ?: "Unknown"
                
                // Artists can be an object with 'primary' array or a string 'primaryArtists'
                val artist = when (val artists = song["artists"]) {
                    is JsonObject -> {
                        artists["primary"]?.jsonArray?.joinToString(", ") { 
                            it.jsonObject["name"]?.jsonPrimitive?.content ?: "" 
                        }
                    }
                    else -> song["primaryArtists"]?.jsonPrimitive?.content
                } ?: "Unknown Artist"
                
                val album = when (val albumData = song["album"]) {
                    is JsonObject -> albumData["name"]?.jsonPrimitive?.content
                    else -> song["album"]?.jsonPrimitive?.content
                } ?: "Unknown Album"
                
                // Download URL: pick the highest quality link available
                val downloadUrlArray = song["downloadUrl"]?.jsonArray
                val filePath = downloadUrlArray?.lastOrNull()?.jsonObject?.get("url")?.jsonPrimitive?.content 
                    ?: song["downloadUrl"]?.jsonPrimitive?.content 
                    ?: ""
                
                // Image: pick the highest resolution
                val imageArray = song["image"]?.jsonArray
                val albumArt = imageArray?.lastOrNull()?.jsonObject?.get("url")?.jsonPrimitive?.content

                val duration = (song["duration"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L) * 1000

                if (filePath.isBlank()) null else MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    duration = duration,
                    filePath = filePath,
                    albumArt = albumArt
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}
