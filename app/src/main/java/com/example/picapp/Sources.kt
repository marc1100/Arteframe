package com.example.picapp

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Одна картина з усіма даними для показу. */
data class Painting(
    val title: String,
    val artist: String,
    val date: String,
    val museum: String,
    val imageUrl: String
)

/** Спільний інтерфейс: кожен музей вміє віддати порцію картин. */
interface PaintingSource {
    val name: String
    suspend fun loadBatch(): List<Painting>
}

/** Усі доступні джерела. Щоб додати музей, достатньо додати його сюди. */
val allSources: List<PaintingSource> = listOf(ClevelandSource, MetSource)

/** Отримати перелік джерел відповідно до налаштувань. */
fun getEnabledSources(settings: AppSettings): List<PaintingSource> {
    val list = mutableListOf<PaintingSource>()
    if (settings.clevelandEnabled) list.add(ClevelandSource)
    if (settings.metEnabled) list.add(MetSource)
    return list
}

/** Чергує картини з кількох музеїв по одній (Cleveland, Met, Cleveland, Met...). */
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

private const val UNKNOWN_ARTIST = "Невідомий автор"

// Безпечне читання тексту: порожній рядок замість "null"
private fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key)

private fun httpGet(url: String): String {
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.setRequestProperty("User-Agent", "Arteframe/1.0 (personal TV screensaver)")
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
// Cleveland Museum of Art (CC0). Один запит повертає одразу всі дані.
// ---------------------------------------------------------------------------
object ClevelandSource : PaintingSource {
    override val name = "Cleveland Museum of Art"

    override suspend fun loadBatch(): List<Painting> = withContext(Dispatchers.IO) {
        val skip = (0..3900).random()
        val text = httpGet(
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&type=Painting&limit=20&skip=$skip" +
                    "&fields=title,creation_date,creators,images"
        )
        val data = JSONObject(text).getJSONArray("data")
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
                    title = o.str("title"),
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
// The Metropolitan Museum of Art (CC0). Пошук дає лише номери об'єктів,
// а дані кожної картини беремо окремим запитом (паралельно).
// ---------------------------------------------------------------------------
object MetSource : PaintingSource {
    override val name = "The Metropolitan Museum of Art"

    private const val SEARCH = "https://collectionapi.metmuseum.org/public/collection/v1.1/search"
    private const val OBJECT = "https://collectionapi.metmuseum.org/public/collection/v1/objects"

    override suspend fun loadBatch(): List<Painting> = withContext(Dispatchers.IO) {
        val offset = (0..2600).random()   // у відділі "European Paintings" ~2640 картин
        val ids = JSONObject(
            httpGet(
                "$SEARCH?hasImages=true&departmentId=11&medium=Paintings" +
                        "&offset=$offset&limit=20"
            )
        ).getJSONArray("objectIDs")

        coroutineScope {
            (0 until ids.length()).map { i ->
                async {
                    try {
                        fetchObject(ids.getInt(i))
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
        val image = o.str("primaryImageSmall")   // заповнене лише для вільних зображень
        if (!o.optBoolean("isPublicDomain") || image.isBlank()) return null
        return Painting(
            title = o.str("title"),
            artist = o.str("artistDisplayName").ifBlank { UNKNOWN_ARTIST },
            date = o.str("objectDate"),
            museum = name,
            imageUrl = image
        )
    }
}