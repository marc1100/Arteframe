package com.mark1100.arteframe

import android.content.Context
import android.text.Html
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Data model for a single painting or artwork.
 */
data class Painting(
    val title: String,
    val artist: String,
    val date: String,
    val museum: String,
    val imageUrl: String
)

/**
 * Sealed result type representing the outcome of a source query.
 */
sealed class SourceResult {
    data class Success(val items: List<Painting>) : SourceResult()
    data class Error(val message: String, val cause: Throwable? = null) : SourceResult()
}

/**
 * Interface for museum data sources.
 */
interface PaintingSource {
    val name: String
    suspend fun loadBatch(filterQuery: String = ""): SourceResult
}

/**
 * Explicit pagination state model for museum sources.
 */
class SourcePaginationState {
    var lastQuery: String = ""
    var currentOffset: Int = 0
    var currentSkip: Int = 0
    var currentPage: Int = 1
    var totalPages: Int = 1
    var totalResults: Int = 0
    var gcmContinue: String? = null
    var gsrOffset: Int? = null
    var cachedIds: List<Int> = emptyList()

    fun shouldReset(newQuery: String): Boolean = newQuery != lastQuery

    fun reset(newQuery: String) {
        lastQuery = newQuery
        currentOffset = 0
        currentSkip = 0
        currentPage = 1
        totalPages = 1
        totalResults = 0
        gcmContinue = null
        gsrOffset = null
        cachedIds = emptyList()
    }
}

/** All available museum sources. */
val allSources: List<PaintingSource> = listOf(
    ClevelandSource,
    MetSource,
    ChicagoSource,
    LouvreSource,
    OrsaySource,
    RijksmuseumSource,
    NationalGalleryLondonSource,
    NationalGalleryWashingtonSource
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
    if (settings.louvreEnabled) list.add(LouvreSource)
    if (settings.orsayEnabled) list.add(OrsaySource)
    if (settings.rijksmuseumEnabled) list.add(RijksmuseumSource)
    if (settings.nationalGalleryLondonEnabled) list.add(NationalGalleryLondonSource)
    if (settings.nationalGalleryWashingtonEnabled) list.add(NationalGalleryWashingtonSource)
    return list
}

/** Favorites source returning user's saved favorite artworks. */
class FavoritesSource(private val context: Context) : PaintingSource {
    override val name = "Favorites"

    override suspend fun loadBatch(filterQuery: String): SourceResult {
        return try {
            val manager = SettingsManager(context)
            val list = manager.getFavorites()
            val filtered = if (filterQuery.isBlank()) {
                list
            } else {
                val qClean = filterQuery.trim()
                list.filter {
                    it.title.contains(qClean, ignoreCase = true) ||
                            it.artist.contains(qClean, ignoreCase = true)
                }
            }
            SourceResult.Success(filtered)
        } catch (e: Exception) {
            SourceResult.Error("Failed to load favorites", e)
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

fun cleanWikimediaTitle(raw: String): String {
    if (raw.isBlank()) return "Untitled"

    // 1. Try extracting explicit English QuickStatements label: label QS:Len,"Clean Title"
    val englishQsMatch = Regex("""label QS:Len,["']([^"'\n]+)["']""").find(raw)
    if (englishQsMatch != null) {
        val extracted = englishQsMatch.groupValues[1].replace(Regex("""<[^>]*>"""), "").trim()
        if (extracted.isNotBlank() && !extracted.contains("<span") && !extracted.contains("<a href") && !extracted.contains("href=")) {
            return extracted
        }
    }

    // 2. Try extracting text inside English lang tag: lang="en">...
    val langEnMatch = Regex("""lang=["']en["'][^>]*>(.*?)</""").find(raw)
    if (langEnMatch != null) {
        val extracted = langEnMatch.groupValues[1].replace(Regex("""<[^>]*>"""), "").trim()
        if (extracted.isNotBlank() && !extracted.contains("<span") && !extracted.contains("<a href") && !extracted.contains("href=")) {
            return extracted
        }
    }

    // 3. Recursive HTML tag removal
    var cleaned = raw
    var previous = ""
    while (cleaned != previous) {
        previous = cleaned
        cleaned = cleaned.replace(Regex("""<[^>]*>"""), "")
    }

    // 4. Remove QuickStatements and stray attribute fragments
    cleaned = cleaned
        .replace(Regex("""(?:title|label)\s+QS:[^"'\n]*["'][^"'\n]*["']"""), "")
        .replace(Regex("""(?:title|label)\s+QS:[^\n]*"""), "")
        .replace(Regex("""href=[^\s]*"""), "")
        .replace(Regex("""class=[^\s]*"""), "")
        .replace(Regex("""style=[^\s]*"""), "")
        .replace(Regex("""title=[^\s]*"""), "")
        .replace(Regex("""\s+"""), " ")
        .trim()

    if (cleaned.contains("<span") || cleaned.contains("<a") || cleaned.contains("href=") || cleaned.contains("class=")) {
        return "Untitled"
    }

    val firstPart = cleaned.substringBefore("label QS").substringBefore("title QS").substringBefore("French:").substringBefore("Dutch:").trim()
    return if (firstPart.isNotBlank() && firstPart != "Untitled" && !firstPart.contains("<")) firstPart.take(90) else "Untitled"
}

fun cleanWikimediaArtist(raw: String): String {
    if (raw.isBlank()) return UNKNOWN_ARTIST

    var cleaned = raw
    var previous = ""
    while (cleaned != previous) {
        previous = cleaned
        cleaned = cleaned.replace(Regex("""<[^>]*>"""), "")
    }

    val noHtml = cleaned
        .replace(Regex("""href=[^\s]*"""), "")
        .replace(Regex("""class=[^\s]*"""), "")
        .replace(Regex("""style=[^\s]*"""), "")
        .replace(Regex("""title=[^\s]*"""), "")
        .replace(Regex("""\s+"""), " ")
        .trim()

    val cleanName = if (noHtml.contains("/")) {
        noHtml.substringAfterLast("/").trim()
    } else {
        noHtml
    }

    return if (cleanName.isNotBlank() && !cleanName.contains("<") && !cleanName.contains("href")) cleanName else UNKNOWN_ARTIST
}

private fun httpGet(url: String): String {
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.setRequestProperty("User-Agent", "Arteframe/1.3.4 (https://github.com/marc1100/Arteframe; personal TV screensaver)")
        conn.setRequestProperty("Accept", "application/json")
        val code = conn.responseCode
        if (code != 200) {
            val msg = conn.errorStream?.bufferedReader()?.readText()?.take(300) ?: ""
            throw IOException("HTTP $code $msg")
        }
        return conn.inputStream.bufferedReader().readText()
    } finally {
        conn.disconnect()
    }
}

// ---------------------------------------------------------------------------
// Helper function for Wikimedia Commons MediaWiki sources with correct pagination
// ---------------------------------------------------------------------------
private suspend fun loadWikimediaBatch(
    museumName: String,
    categoryTitle: String,
    filterQuery: String,
    state: SourcePaginationState
): SourceResult = withContext(Dispatchers.IO) {
    val qClean = filterQuery.replace("-", " ").replace("&", " ").lowercase().trim()

    if (state.shouldReset(qClean)) {
        state.reset(qClean)
    }

    val categoryBaseUrl = "https://commons.wikimedia.org/w/api.php?action=query&generator=categorymembers&gcmtitle=$categoryTitle&gcmtype=file&gcmlimit=20&prop=imageinfo&iiprop=url|extmetadata&format=json"

    val primaryUrl = if (qClean.isBlank()) {
        if (state.gcmContinue != null) "$categoryBaseUrl&gcmcontinue=${state.gcmContinue}" else categoryBaseUrl
    } else {
        val searchMuseumName = museumName.substringBefore(",")
        val encodedQ = URLEncoder.encode("Paintings in the $searchMuseumName $qClean", "UTF-8")
        val searchBase = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encodedQ&gsrnamespace=6&gsrlimit=20&prop=imageinfo&iiprop=url|extmetadata&format=json"
        if (state.gsrOffset != null) "$searchBase&gsroffset=${state.gsrOffset}" else searchBase
    }

    val root = try {
        val primaryText = httpGet(primaryUrl)
        val primaryRoot = JSONObject(primaryText)
        val hasPages = primaryRoot.optJSONObject("query")?.optJSONObject("pages")?.let { it.length() > 0 } ?: false
        if (!hasPages && qClean.isNotBlank()) {
            state.gsrOffset = null
            val fallbackUrl = if (state.gcmContinue != null) "$categoryBaseUrl&gcmcontinue=${state.gcmContinue}" else categoryBaseUrl
            val fallbackText = httpGet(fallbackUrl)
            JSONObject(fallbackText)
        } else {
            primaryRoot
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        return@withContext SourceResult.Error("Network error: ${e.message}", e)
    }

    val continueObj = root.optJSONObject("continue")
    if (qClean.isBlank()) {
        state.gcmContinue = continueObj?.optString("gcmcontinue")
    } else {
        state.gsrOffset = continueObj?.optInt("gsroffset")
    }

    val queryObj = root.optJSONObject("query") ?: return@withContext SourceResult.Success(emptyList())
    val pagesObj = queryObj.optJSONObject("pages") ?: return@withContext SourceResult.Success(emptyList())
    val result = mutableListOf<Painting>()

    val keys = pagesObj.keys()
    while (keys.hasNext()) {
        val pageId = keys.next()
        val page = pagesObj.optJSONObject(pageId) ?: continue
        val imageInfoArr = page.optJSONArray("imageinfo") ?: continue
        if (imageInfoArr.length() == 0) continue
        val info = imageInfoArr.getJSONObject(0)
        val rawUrl = info.str("url")
        if (rawUrl.isBlank()) continue

        val cleanUrl = rawUrl.substringBefore("?")
        val lowerUrl = cleanUrl.lowercase()
        if (!lowerUrl.endsWith(".jpg") && !lowerUrl.endsWith(".jpeg") && !lowerUrl.endsWith(".png") && !lowerUrl.endsWith(".webp")) {
            continue // Ignore PDFs, SVGs, TIFFs
        }

        val extMeta = info.optJSONObject("extmetadata")
        val titleRaw = extMeta?.optJSONObject("ObjectName")?.str("value") ?: page.str("title")
        val titleClean = cleanWikimediaTitle(titleRaw)

        val artistRaw = extMeta?.optJSONObject("Artist")?.str("value") ?: UNKNOWN_ARTIST
        val artistClean = cleanWikimediaArtist(artistRaw)

        val dateRaw = extMeta?.optJSONObject("DateTimeOriginal")?.str("value") ?: ""
        val dateClean = dateRaw.replace(Regex("<[^>]*>"), "").take(4)

        result.add(
            Painting(
                title = titleClean.take(90),
                artist = artistClean.take(70),
                date = dateClean,
                museum = museumName,
                imageUrl = cleanUrl
            )
        )
    }

    if (result.isEmpty()) {
        state.gcmContinue = null
        state.gsrOffset = null
    }

    SourceResult.Success(result)
}

// ---------------------------------------------------------------------------
// The Louvre, Paris (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object LouvreSource : PaintingSource {
    override val name = "The Louvre, Paris"
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult =
        loadWikimediaBatch(name, "Category:Paintings_in_the_Louvre", filterQuery, state)
}

// ---------------------------------------------------------------------------
// Musée d'Orsay, Paris (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object OrsaySource : PaintingSource {
    override val name = "Musée d'Orsay, Paris"
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult =
        loadWikimediaBatch(name, "Category:Paintings_in_the_Mus%C3%A9e_d%27Orsay", filterQuery, state)
}

// ---------------------------------------------------------------------------
// Rijksmuseum, Amsterdam (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object RijksmuseumSource : PaintingSource {
    override val name = "Rijksmuseum, Amsterdam"
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult =
        loadWikimediaBatch(name, "Category:Paintings_in_the_Rijksmuseum_Amsterdam", filterQuery, state)
}

// ---------------------------------------------------------------------------
// The National Gallery, London (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object NationalGalleryLondonSource : PaintingSource {
    override val name = "The National Gallery, London"
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult =
        loadWikimediaBatch(name, "Category:Paintings_in_the_National_Gallery,_London", filterQuery, state)
}

// ---------------------------------------------------------------------------
// National Gallery of Art, Washington (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object NationalGalleryWashingtonSource : PaintingSource {
    override val name = "National Gallery of Art, Washington"
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult =
        loadWikimediaBatch(name, "Category:Paintings_in_the_National_Gallery_of_Art_(Washington,_D.C.)", filterQuery, state)
}

// ---------------------------------------------------------------------------
// Cleveland Museum of Art (CC0).
// ---------------------------------------------------------------------------
object ClevelandSource : PaintingSource {
    override val name = "Cleveland Museum of Art"
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult = withContext(Dispatchers.IO) {
        val searchApiQuery = filterQuery.replace("-", " ").trim()

        if (state.shouldReset(searchApiQuery)) {
            state.reset(searchApiQuery)
        }

        val encodedQuery = if (searchApiQuery.isNotBlank()) URLEncoder.encode(searchApiQuery, "UTF-8") else ""

        val url = if (encodedQuery.isBlank()) {
            val skip = (0..3900).random()
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&type=Painting&limit=20&skip=$skip" +
                    "&fields=title,creation_date,creators,images"
        } else {
            if (state.totalResults > 0) {
                state.currentSkip += 20
                if (state.currentSkip >= state.totalResults) {
                    state.currentSkip = 0
                }
            }
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&limit=20&skip=${state.currentSkip}&q=$encodedQuery" +
                    "&fields=title,creation_date,creators,images"
        }

        val text = try {
            httpGet(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return@withContext SourceResult.Error("Network error: ${e.message}", e)
        }

        val jsonObj = try {
            JSONObject(text)
        } catch (e: Exception) {
            return@withContext SourceResult.Error("Invalid JSON from Cleveland API", e)
        }

        state.totalResults = jsonObj.optJSONObject("info")?.optInt("total", 0) ?: 0
        val data = jsonObj.optJSONArray("data") ?: return@withContext SourceResult.Success(emptyList())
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

        if (result.isEmpty() && state.currentSkip > 0) {
            state.currentSkip = 0
        }

        SourceResult.Success(result)
    }
}

// ---------------------------------------------------------------------------
// The Metropolitan Museum of Art (CC0).
// ---------------------------------------------------------------------------
object MetSource : PaintingSource {
    override val name = "The Metropolitan Museum of Art"

    private const val SEARCH = "https://collectionapi.metmuseum.org/public/collection/v1.1/search"
    private const val OBJECT = "https://collectionapi.metmuseum.org/public/collection/v1/objects"

    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult = withContext(Dispatchers.IO) {
        val searchApiQuery = filterQuery.replace("-", " ").trim()

        if (state.shouldReset(searchApiQuery)) {
            state.reset(searchApiQuery)
        }

        if (searchApiQuery.isBlank()) {
            val offset = (0..2600).random()
            val searchUrl = "$SEARCH?hasImages=true&departmentId=11&medium=Paintings&offset=$offset&limit=20"
            val jsonText = try {
                httpGet(searchUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return@withContext SourceResult.Error("Network error: ${e.message}", e)
            }

            val idsArray = try {
                JSONObject(jsonText).optJSONArray("objectIDs")
            } catch (e: Exception) {
                return@withContext SourceResult.Error("Invalid JSON from Met API", e)
            } ?: return@withContext SourceResult.Success(emptyList())

            return@withContext fetchObjectsBatch(idsArray)
        }

        if (state.shouldReset(searchApiQuery) || state.cachedIds.isEmpty()) {
            state.reset(searchApiQuery)
            val encodedQuery = URLEncoder.encode(searchApiQuery, "UTF-8")
            val searchUrl = "$SEARCH?hasImages=true&q=$encodedQuery"
            val jsonText = try {
                httpGet(searchUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return@withContext SourceResult.Error("Network error: ${e.message}", e)
            }

            val idsArray = try {
                JSONObject(jsonText).optJSONArray("objectIDs")
            } catch (e: Exception) {
                return@withContext SourceResult.Error("Invalid JSON from Met API", e)
            } ?: return@withContext SourceResult.Success(emptyList())

            val list = mutableListOf<Int>()
            for (i in 0 until idsArray.length()) {
                list.add(idsArray.getInt(i))
            }
            state.cachedIds = list
        }

        if (state.cachedIds.isEmpty()) return@withContext SourceResult.Success(emptyList())

        if (state.currentOffset >= state.cachedIds.size) {
            state.currentOffset = 0
            state.cachedIds = state.cachedIds.shuffled()
        }

        val startIndex = state.currentOffset
        val endIndex = minOf(state.cachedIds.size, startIndex + 20)
        state.currentOffset = endIndex

        val batchIds = state.cachedIds.subList(startIndex, endIndex)
        val loaded = coroutineScope {
            batchIds.map { id ->
                async {
                    try { fetchObject(id) }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) { null }
                }
            }.awaitAll().filterNotNull()
        }

        SourceResult.Success(loaded)
    }

    private suspend fun fetchObjectsBatch(idsArray: org.json.JSONArray): SourceResult = coroutineScope {
        val total = idsArray.length()
        if (total == 0) return@coroutineScope SourceResult.Success(emptyList())
        val startIndex = if (total > 20) (0..(total - 20)).random() else 0
        val endIndex = minOf(total, startIndex + 20)
        val batchIds = (startIndex until endIndex).map { idsArray.getInt(it) }

        val loaded = batchIds.map { id ->
            async {
                try { fetchObject(id) }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { null }
            }
        }.awaitAll().filterNotNull()

        SourceResult.Success(loaded)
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
    private val state = SourcePaginationState()

    override suspend fun loadBatch(filterQuery: String): SourceResult = withContext(Dispatchers.IO) {
        val searchApiQuery = filterQuery.replace("-", " ").trim()

        if (state.shouldReset(searchApiQuery)) {
            state.reset(searchApiQuery)
        }

        val encodedQuery = if (searchApiQuery.isNotBlank()) URLEncoder.encode(searchApiQuery, "UTF-8") else ""
        val url = if (encodedQuery.isBlank()) {
            val page = (1..150).random()
            "https://api.artic.edu/api/v1/artworks?page=$page&limit=20&fields=id,title,artist_display,date_display,image_id,is_public_domain"
        } else {
            if (state.totalPages > 1) {
                state.currentPage++
                if (state.currentPage > minOf(state.totalPages, 30)) {
                    state.currentPage = 1
                }
            }
            "https://api.artic.edu/api/v1/artworks/search?q=$encodedQuery&page=${state.currentPage}&limit=20&fields=id,title,artist_display,date_display,image_id,is_public_domain"
        }

        val text = try {
            httpGet(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return@withContext SourceResult.Error("Network error: ${e.message}", e)
        }

        val jsonObj = try {
            JSONObject(text)
        } catch (e: Exception) {
            return@withContext SourceResult.Error("Invalid JSON from Chicago API", e)
        }

        state.totalPages = jsonObj.optJSONObject("pagination")?.optInt("total_pages", 1) ?: 1
        val data = jsonObj.optJSONArray("data") ?: return@withContext SourceResult.Success(emptyList())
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

        if (result.isEmpty() && state.currentPage > 1) {
            state.currentPage = 1
        }

        SourceResult.Success(result)
    }
}
