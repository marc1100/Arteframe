package com.mark1100.arteframe

import android.content.Context
import android.util.Log
import coil.imageLoader
import coil.request.ErrorResult
import coil.request.ImageRequest
import kotlinx.coroutines.CancellationException
import java.text.Normalizer

fun String.normalizeArtistName(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    val noDiacritics = normalized.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    return noDiacritics.replace("-", " ").replace(".", "").replace("\\s+".toRegex(), " ").trim()
}

/**
 * Repository responsible for fetching, filtering, interleaving, and pre-caching artworks from active sources.
 */
class ArtworkRepository(
    private val context: Context,
    private val settings: AppSettings
) {
    private val sources: List<PaintingSource> = getEnabledSources(settings, context).ifEmpty { allSources }
    private val seenImageUrls = HashSet<String>()
    private val queue = ArrayDeque<Painting>()

    /**
     * Ensures the queue has sufficient artworks (refilling from active museum sources as needed).
     * Returns an optional status log message describing the result.
     */
    suspend fun refillQueueIfNeeded(onLogMessage: (String) -> Unit) {
        if (queue.size >= 5) return

        if (seenImageUrls.size > 2000) {
            seenImageUrls.clear()
        }

        var loadedAny = false
        var lastError: Exception? = null
        val loadedBatches = mutableListOf<List<Painting>>()

        for (source in sources) {
            try {
                onLogMessage("[Log] Querying ${source.name}...")
                Log.d("Arteframe", "Calling ${source.name}.loadBatch('${settings.filterQuery}')")

                when (val sourceResult = source.loadBatch(settings.filterQuery)) {
                    is SourceResult.Success -> {
                        val rawBatch = sourceResult.items
                        Log.d("Arteframe", "${source.name} returned ${rawBatch.size} raw items.")

                        val batch = rawBatch.filter { painting ->
                            when {
                                settings.filterCategory == "Artists" || (settings.filterCategory == "Search" && settings.searchScope == "ARTISTS") -> {
                                    painting.artist.normalizeArtistName()
                                        .contains(settings.filterQuery.normalizeArtistName(), ignoreCase = true)
                                }
                                settings.filterCategory == "Search" && settings.searchScope == "ARTWORKS" -> {
                                    painting.title.contains(settings.filterQuery, ignoreCase = true)
                                }
                                else -> true
                            }
                        }

                        val unseenBatch = batch.filter { seenImageUrls.add(it.imageUrl) }
                        if (unseenBatch.isNotEmpty()) {
                            loadedBatches.add(unseenBatch)
                            loadedAny = true
                        } else if (batch.isEmpty()) {
                            onLogMessage("[Log] ${source.name}: 0 artworks found for query.")
                        }
                    }
                    is SourceResult.Error -> {
                        lastError = (sourceResult.cause as? Exception) ?: Exception(sourceResult.message)
                        onLogMessage("[Log] ${source.name} error: ${sourceResult.message}")
                        Log.e("Arteframe", "Error in ${source.name}: ${sourceResult.message}", sourceResult.cause)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                onLogMessage("[Log] ${source.name} error: ${e.message}")
                Log.e("Arteframe", "Error in ${source.name}", e)
            }
        }

        if (loadedAny) {
            val interleaved = interleaveBatches(loadedBatches)
            interleaved.forEach { queue.addLast(it) }
            Log.d("Arteframe", "Queue refilled: ${queue.size} total items ready.")
        } else if (queue.isEmpty() && seenImageUrls.isNotEmpty()) {
            seenImageUrls.clear()
            onLogMessage("[Log] Clearing seen cache, retrying...")
        }
    }

    /**
     * Checks if queue has ready artworks.
     */
    fun hasReadyArtworks(): Boolean = queue.isNotEmpty()

    /**
     * Pre-caches and retrieves the next artwork from the queue.
     * Returns null if pre-caching fails or queue is empty.
     */
    suspend fun fetchAndPrecacheNext(onLogMessage: (String) -> Unit): Painting? {
        if (queue.isEmpty()) return null

        val next = queue.removeFirst()
        onLogMessage("[Log] Pre-caching: ${next.title} (${next.museum})...")
        Log.d("Arteframe", "Pre-caching: ${next.title} | ${next.imageUrl}")

        val result = context.imageLoader.execute(
            ImageRequest.Builder(context).data(next.imageUrl).build()
        )

        return if (result is ErrorResult) {
            val err = result.throwable
            Log.e("Arteframe", "Failed to load ${next.imageUrl}", err)
            onLogMessage("[Log] Pre-cache failed (${next.museum}): ${err.message}")
            null
        } else {
            next
        }
    }
}
