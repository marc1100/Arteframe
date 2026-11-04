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
 * Interface for museum data sources.
 */
interface PaintingSource {
    val name: String
    suspend fun loadBatch(filterQuery: String = ""): List<Painting>
}

/** All available museum sources. */
val allSources: List<PaintingSource> = listOf(
    ClevelandSource,
    MetSource,
    ChicagoSource,
    LouvreSource,
    OrsaySource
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

fun cleanWikimediaTitle(raw: String): String {
    if (raw.isBlank()) return "Untitled"

    // 1. Extract explicit English label from QuickStatements if present
    val englishQsMatch = Regex("""label QS:Len,"([^"]+)"""").find(raw)
    if (englishQsMatch != null) {
        val extracted = englishQsMatch.groupValues[1].trim()
        if (extracted.isNotBlank()) return extracted
    }

    // 2. Extract text inside English lang tag if present
    val langEnMatch = Regex("""lang=["']en["'][^>]*>(.*?)</""").find(raw)
    if (langEnMatch != null) {
        val extracted = langEnMatch.groupValues[1].replace(Regex("""<[^>]*>"""), "").trim()
        if (extracted.isNotBlank()) return extracted
    }

    // 3. Clean QuickStatements tags, HTML markup, and extra whitespaces
    val noQs = raw.replace(Regex("""(?:title|label) QS:[^"'\n]*["'][^"'\n]*["']"""), "")
        .replace(Regex("""<[^>]*>"""), "")
        .replace(Regex("""(?:title|label) QS:[^\n]*"""), "")
        .replace(Regex("""\s+"""), " ")
        .trim()

    val firstLine = noQs.substringBefore("\n").substringBefore("label QS").trim()
    return if (firstLine.isNotBlank()) firstLine else "Untitled"
}

fun cleanWikimediaArtist(raw: String): String {
    if (raw.isBlank()) return UNKNOWN_ARTIST

    val noHtml = raw.replace(Regex("""<[^>]*>"""), "").replace(Regex("""\s+"""), " ").trim()
    val cleanName = if (noHtml.contains("/")) {
        noHtml.substringAfterLast("/").trim()
    } else {
        noHtml
    }

    return if (cleanName.isNotBlank()) cleanName else UNKNOWN_ARTIST
}

private fun httpGet(url: String): String {
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.setRequestProperty("User-Agent", "Arteframe/1.3.3 (https://github.com/marc1100/Arteframe; personal TV screensaver)")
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
// The Louvre, Paris (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object LouvreSource : PaintingSource {
    override val name = "The Louvre, Paris"

    private var gcmContinue: String? = null

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val qClean = filterQuery.replace("-", " ").lowercase().trim()

        val baseUrl = if (qClean.isBlank()) {
            "https://commons.wikimedia.org/w/api.php?action=query&generator=categorymembers&gcmtitle=Category:Paintings_in_the_Louvre&gcmtype=file&gcmlimit=20&prop=imageinfo&iiprop=url|extmetadata&format=json"
        } else {
            val encodedQ = URLEncoder.encode("Paintings in the Louvre $qClean", "UTF-8")
            "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encodedQ&gsrnamespace=6&gcmlimit=20&prop=imageinfo&iiprop=url|extmetadata&format=json"
        }

        val url = if (gcmContinue != null && qClean.isBlank()) {
            "$baseUrl&gcmcontinue=$gcmContinue"
        } else {
            baseUrl
        }

        val jsonText = try {
            httpGet(url)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val root = JSONObject(jsonText)
        val continueObj = root.optJSONObject("continue")
        gcmContinue = continueObj?.optString("gcmcontinue") ?: continueObj?.optString("sroffset")

        val queryObj = root.optJSONObject("query") ?: return@withContext emptyList()
        val pagesObj = queryObj.optJSONObject("pages") ?: return@withContext emptyList()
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

            val imageUrl = rawUrl.substringBefore("?")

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
                    museum = name,
                    imageUrl = imageUrl
                )
            )
        }

        if (result.isEmpty()) {
            gcmContinue = null
        }

        result
    }
}

// ---------------------------------------------------------------------------
// Musée d'Orsay, Paris (Wikimedia Commons MediaWiki Action API).
// ---------------------------------------------------------------------------
object OrsaySource : PaintingSource {
    override val name = "Musée d'Orsay, Paris"

    private var gcmContinue: String? = null

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val qClean = filterQuery.replace("-", " ").lowercase().trim()

        val baseUrl = if (qClean.isBlank()) {
            "https://commons.wikimedia.org/w/api.php?action=query&generator=categorymembers&gcmtitle=Category:Paintings_in_the_Mus%C3%A9e_d%27Orsay&gcmtype=file&gcmlimit=20&prop=imageinfo&iiprop=url|extmetadata&format=json"
        } else {
            val encodedQ = URLEncoder.encode("Paintings in the Musée d'Orsay $qClean", "UTF-8")
            "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encodedQ&gsrnamespace=6&gcmlimit=20&prop=imageinfo&iiprop=url|extmetadata&format=json"
        }

        val url = if (gcmContinue != null && qClean.isBlank()) {
            "$baseUrl&gcmcontinue=$gcmContinue"
        } else {
            baseUrl
        }

        val jsonText = try {
            httpGet(url)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val root = JSONObject(jsonText)
        val continueObj = root.optJSONObject("continue")
        gcmContinue = continueObj?.optString("gcmcontinue") ?: continueObj?.optString("sroffset")

        val queryObj = root.optJSONObject("query") ?: return@withContext emptyList()
        val pagesObj = queryObj.optJSONObject("pages") ?: return@withContext emptyList()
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

            val imageUrl = rawUrl.substringBefore("?")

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
                    museum = name,
                    imageUrl = imageUrl
                )
            )
        }

        if (result.isEmpty()) {
            gcmContinue = null
        }

        result
    }
}

// ---------------------------------------------------------------------------
// Cleveland Museum of Art (CC0).
// ---------------------------------------------------------------------------
object ClevelandSource : PaintingSource {
    override val name = "Cleveland Museum of Art"

    private var lastQuery = ""
    private var currentSkip = 0
    private var totalResults = 0

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val searchApiQuery = filterQuery.replace("-", " ").trim()
        val encodedQuery = if (searchApiQuery.isNotBlank()) URLEncoder.encode(searchApiQuery, "UTF-8") else ""

        val url = if (encodedQuery.isBlank()) {
            val skip = (0..3900).random()
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&type=Painting&limit=20&skip=$skip" +
                    "&fields=title,creation_date,creators,images"
        } else {
            if (searchApiQuery != lastQuery) {
                lastQuery = searchApiQuery
                currentSkip = 0
                totalResults = 0
            } else if (totalResults > 0) {
                currentSkip += 20
                if (currentSkip >= totalResults) {
                    currentSkip = 0
                }
            }
            "https://openaccess-api.clevelandart.org/api/artworks/" +
                    "?cc0&has_image=1&limit=20&skip=$currentSkip&q=$encodedQuery" +
                    "&fields=title,creation_date,creators,images"
        }

        val text = try {
            httpGet(url)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val jsonObj = JSONObject(text)
        totalResults = jsonObj.optJSONObject("info")?.optInt("total", 0) ?: 0
        val data = jsonObj.optJSONArray("data") ?: return@withContext emptyList()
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

        if (result.isEmpty() && currentSkip > 0) {
            currentSkip = 0
        }

        result
    }
}

// ---------------------------------------------------------------------------
// The Metropolitan Museum of Art (CC0).
// ---------------------------------------------------------------------------
object MetSource : PaintingSource {
    override val name = "The Metropolitan Museum of Art"

    private const val SEARCH = "https://collectionapi.metmuseum.org/public/collection/v1.1/search"
    private const val OBJECT = "https://collectionapi.metmuseum.org/public/collection/v1/objects"

    private var lastQuery = ""
    private var cachedIds = listOf<Int>()
    private var currentOffset = 0

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val searchApiQuery = filterQuery.replace("-", " ").trim()

        if (searchApiQuery.isBlank()) {
            val offset = (0..2600).random()
            val searchUrl = "$SEARCH?hasImages=true&departmentId=11&medium=Paintings&offset=$offset&limit=20"
            val jsonText = try { httpGet(searchUrl) } catch (e: Exception) { return@withContext emptyList() }
            val idsArray = JSONObject(jsonText).optJSONArray("objectIDs") ?: return@withContext emptyList()
            return@withContext fetchObjectsBatch(idsArray)
        }

        if (searchApiQuery != lastQuery || cachedIds.isEmpty()) {
            lastQuery = searchApiQuery
            currentOffset = 0
            val encodedQuery = URLEncoder.encode(searchApiQuery, "UTF-8")
            val searchUrl = "$SEARCH?hasImages=true&q=$encodedQuery"
            val jsonText = try { httpGet(searchUrl) } catch (e: Exception) { return@withContext emptyList() }
            val idsArray = JSONObject(jsonText).optJSONArray("objectIDs") ?: return@withContext emptyList()
            val list = mutableListOf<Int>()
            for (i in 0 until idsArray.length()) {
                list.add(idsArray.getInt(i))
            }
            cachedIds = list
        }

        if (cachedIds.isEmpty()) return@withContext emptyList()

        if (currentOffset >= cachedIds.size) {
            currentOffset = 0
            cachedIds = cachedIds.shuffled()
        }

        val startIndex = currentOffset
        val endIndex = minOf(cachedIds.size, startIndex + 20)
        currentOffset = endIndex

        val batchIds = cachedIds.subList(startIndex, endIndex)
        coroutineScope {
            batchIds.map { id ->
                async {
                    try { fetchObject(id) }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) { null }
                }
            }.awaitAll().filterNotNull()
        }
    }

    private fun fetchObjectsBatch(idsArray: org.json.JSONArray): List<Painting> {
        val total = idsArray.length()
        if (total == 0) return emptyList()
        val startIndex = if (total > 20) (0..(total - 20)).random() else 0
        val endIndex = minOf(total, startIndex + 20)
        val batchIds = (startIndex until endIndex).map { idsArray.getInt(it) }

        return try {
            kotlinx.coroutines.runBlocking {
                coroutineScope {
                    batchIds.map { id ->
                        async {
                            try { fetchObject(id) }
                            catch (e: CancellationException) { throw e }
                            catch (e: Exception) { null }
                        }
                    }.awaitAll().filterNotNull()
                }
            }
        } catch (e: Exception) {
            emptyList()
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

    private var lastQuery = ""
    private var currentPage = 1
    private var totalPages = 1

    override suspend fun loadBatch(filterQuery: String): List<Painting> = withContext(Dispatchers.IO) {
        val searchApiQuery = filterQuery.replace("-", " ").trim()
        val encodedQuery = if (searchApiQuery.isNotBlank()) URLEncoder.encode(searchApiQuery, "UTF-8") else ""
        val url = if (encodedQuery.isBlank()) {
            val page = (1..150).random()
            "https://api.artic.edu/api/v1/artworks?page=$page&limit=20&fields=id,title,artist_display,date_display,image_id,is_public_domain"
        } else {
            if (searchApiQuery != lastQuery) {
                lastQuery = searchApiQuery
                currentPage = 1
                totalPages = 1
            } else if (totalPages > 1) {
                currentPage++
                if (currentPage > minOf(totalPages, 30)) {
                    currentPage = 1
                }
            }
            "https://api.artic.edu/api/v1/artworks/search?q=$encodedQuery&page=$currentPage&limit=20&fields=id,title,artist_display,date_display,image_id,is_public_domain"
        }

        val text = try {
            httpGet(url)
        } catch (e: Exception) {
            return@withContext emptyList()
        }

        val jsonObj = JSONObject(text)
        totalPages = jsonObj.optJSONObject("pagination")?.optInt("total_pages", 1) ?: 1
        val data = jsonObj.optJSONArray("data") ?: return@withContext emptyList()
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

        if (result.isEmpty() && currentPage > 1) {
            currentPage = 1
        }

        result
    }
}
