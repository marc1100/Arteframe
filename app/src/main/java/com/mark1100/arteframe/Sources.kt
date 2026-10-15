package com.mark1100.arteframe

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Data model for a single painting.
 */
data class Painting(
    val title: String,
    val artist: String,
    val date: String,
    val museum: String,
    val imageUrl: String
)

/**
 * Interface for museum data sources.
 */
interface PaintingSource {
    val name: String
    suspend fun loadBatch(filterQuery: String = ""): List<Painting>
}

/** All available museum sources (reliable, keyless, open CC0 / CC BY access). */
val allSources: List<PaintingSource> = listOf(
    ClevelandSource,
    MetSource,
    ChicagoSource
)

/** Get active sources based on user settings. */
fun getEnabledSources(settings: AppSettings, context: Context? = null): List<PaintingSource> {
    if (settings.favoritesOnlyEnabled && context != null) {
        return listOf(FavoritesSource(context))
    }
    val list = mutableListOf<PaintingSource>()
    if (settings.clevelandEnabled) list.add(ClevelandSource)
    if (settings.metEnabled) list.add(MetSource)
    if (settings.chicagoEnabled) list.add(ChicagoSource)
    return list
}

/** Favorites source returning user's saved favorite artworks. */
class FavoritesSource(private val context: Context) : PaintingSource {
    override val name = "Favorites"

    override suspend fun loadBatch(filterQuery: String): List<Painting> {
        val manager = SettingsManager(context)
        val list = manager.getFavorites()
        if (filterQuery.isBlank()) return list
        val qClean = filterQuery.trim()
        return list.filter {
            it.title.contains(qClean, ignoreCase = true) ||
                    it.artist.contains(qClean, ignoreCase = true)
        }
    }
}

/** Interleaves paintings from multiple sources 1-by-1. */
fun interleaveBatches(batches: List<List<Painting>>): List<Painting> {
    val result = mutableListOf<Painting>()
    val maxLen = batches.maxOfOrNull { it.size } ?: 0
    for (i in 0 until maxLen) {
        for (batch in batches) {
            if (i < batch.size) {
                result.add(batch[i])
            }
        }
    }
    return result
}

private const val UNKNOWN_ARTIST = "Unknown Artist"

private fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key)

private fun httpGet(url: String): String {
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.setRequestProperty("User-Agent", "Arteframe/1.0 (personal TV screensaver)")
        conn.setRequestProperty("Accept", "application/json")
        val code = conn.responseCode
        if (code != 200) {
            val msg = conn.errorStream?.bufferedReader()?.readText()?.take(300) ?: ""
            throw Exception("HTTP $code $msg")
        }
        return conn.inputStream.bufferedReader().readText()
    } finally {
        conn.disconnect()
    }
}

// ---------------------------------------------------------------------------
// Cleveland Museum of Art (CC0). Single API call fetches all metadata and images.
// ---------------------------------------------------------------------------
object ClevelandSource : PaintingSource {
    override val name = "Cleveland Museum of Art"

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val encodedQuery = if (filterQuery.isNotBlank()) URLEncoder.encode(filterQuery, "UTF-8") else ""
        val skip = if (encodedQuery.isBlank()) (0..3900).random() else (0..20).random()

        val url = if (encodedQuery.isBlank()) {
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&type=Painting&limit=20&skip=$skip" +
                    "&fields=title,creation_date,creators,images"
        } else {
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&type=Painting&limit=20&skip=$skip&q=$encodedQuery" +
                    "&fields=title,creation_date,creators,images"
        }

        val text = try {
            httpGet(url)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val data = JSONObject(text).optJSONArray("data") ?: return@withContext emptyList()
        val result = mutableListOf<Painting>()
        for (i in 0 until data.length()) {
            val o = data.getJSONObject(i)
            val imageUrl = o.optJSONObject("images")?.optJSONObject("web")?.str("url") ?: ""
            if (imageUrl.isEmpty()) continue

            val creators = o.optJSONArray("creators")
            val artist = if (creators != null && creators.length() > 0) {
                creators.getJSONObject(0).str("description")
                    .substringBefore(" (")
                    .ifBlank { UNKNOWN_ARTIST }
            } else UNKNOWN_ARTIST

            result.add(
                Painting(
                    title = o.str("title").ifBlank { "Untitled" },
                    artist = artist,
                    date = o.str("creation_date"),
                    museum = name,
                    imageUrl = imageUrl
                )
            )
        }
        result
    }
}

// ---------------------------------------------------------------------------
// The Metropolitan Museum of Art (CC0). Search returns object IDs,
// then each object details are fetched in parallel.
// ---------------------------------------------------------------------------
object MetSource : PaintingSource {
    override val name = "The Metropolitan Museum of Art"

    private const val SEARCH = "https://collectionapi.metmuseum.org/public/collection/v1.1/search"
    private const val OBJECT = "https://collectionapi.metmuseum.org/public/collection/v1/objects"

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val searchUrl = if (filterQuery.isBlank()) {
            val offset = (0..2600).random()
            "$SEARCH?hasImages=true&departmentId=11&medium=Paintings&offset=$offset&limit=20"
        } else {
            val encodedQuery = URLEncoder.encode(filterQuery, "UTF-8")
            "$SEARCH?hasImages=true&medium=Paintings&q=$encodedQuery"
        }

        val jsonText = try {
            httpGet(searchUrl)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val idsArray = JSONObject(jsonText).optJSONArray("objectIDs") ?: return@withContext emptyList()
        val total = idsArray.length()
        if (total == 0) return@withContext emptyList()

        val startIndex = if (total > 20) (0..(total - 20)).random() else 0
        val endIndex = minOf(total, startIndex + 20)

        coroutineScope {
            (startIndex until endIndex).map { i ->
                async {
                    try {
                        fetchObject(idsArray.getInt(i))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        null
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    private fun fetchObject(id: Int): Painting? {
        val o = JSONObject(httpGet("$OBJECT/$id"))
        val image = o.str("primaryImageSmall")
        if (!o.optBoolean("isPublicDomain") || image.isBlank()) return null
        return Painting(
            title = o.str("title").ifBlank { "Untitled" },
            artist = o.str("artistDisplayName").ifBlank { UNKNOWN_ARTIST },
            date = o.str("objectDate"),
            museum = name,
            imageUrl = image
        )
    }
}

// ---------------------------------------------------------------------------
// Art Institute of Chicago (CC0 / Public Domain).
// ---------------------------------------------------------------------------
object ChicagoSource : PaintingSource {
    override val name = "Art Institute of Chicago"

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val encodedQuery = if (filterQuery.isNotBlank()) URLEncoder.encode(filterQuery, "UTF-8") else ""
        val url = if (encodedQuery.isBlank()) {
            val page = (1..150).random()
            "https://api.artic.edu/api/v1/artworks?page=$page&limit=20&fields=id,title,artist_display,date_display,image_id,is_public_domain"
        } else {
            "https://api.artic.edu/api/v1/artworks/search?q=$encodedQuery&limit=20&fields=id,title,artist_display,date_display,image_id,is_public_domain"
        }

        val text = try {
            httpGet(url)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val data = JSONObject(text).optJSONArray("data") ?: return@withContext emptyList()
        val result = mutableListOf<Painting>()

        for (i in 0 until data.length()) {
            val o = data.getJSONObject(i)
            if (o.has("is_public_domain") && !o.optBoolean("is_public_domain", true)) continue
            val imageId = o.str("image_id")
            if (imageId.isBlank()) continue

            val imageUrl = "https://www.artic.edu/iiif/2/$imageId/full/843,/0/default.jpg"
            val artist = o.str("artist_display").ifBlank { UNKNOWN_ARTIST }

            result.add(
                Painting(
                    title = o.str("title").ifBlank { "Untitled" },
                    artist = artist,
                    date = o.str("date_display"),
                    museum = name,
                    imageUrl = imageUrl
                )
            )
        }
        result
    }
}
