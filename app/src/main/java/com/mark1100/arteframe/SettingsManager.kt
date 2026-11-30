package com.mark1100.arteframe

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

/**
 * App settings model.
 */
data class AppSettings(
    val clevelandEnabled: Boolean = true,
    val metEnabled: Boolean = true,
    val chicagoEnabled: Boolean = true,
    val louvreEnabled: Boolean = true,
    val orsayEnabled: Boolean = true,
    val rijksmuseumEnabled: Boolean = true,
    val nationalGalleryLondonEnabled: Boolean = true,
    val nationalGalleryWashingtonEnabled: Boolean = true,
    val favoritesOnlyEnabled: Boolean = false,
    val intervalSeconds: Int = 15,
    val captionMode: String = "AUTO_HIDE", // "AUTO_HIDE", "ALWAYS", "OFF"
    val showCaptions: Boolean = true,
    val kenBurnsEnabled: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val filterCategory: String = "ALL",
    val filterQuery: String = "",
    val searchScope: String = "ALL", // "ALL", "ARTWORKS", "ARTISTS"
    val dailyUpdateCheckEnabled: Boolean = true,
    val showUpdateIconEnabled: Boolean = true
)

/**
 * Manages persistent user preferences via SharedPreferences.
 */
class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("arteframe_prefs", Context.MODE_PRIVATE)

    var clevelandEnabled: Boolean
        get() = prefs.getBoolean(KEY_CLEVELAND, true)
        set(value) = prefs.edit().putBoolean(KEY_CLEVELAND, value).apply()

    var metEnabled: Boolean
        get() = prefs.getBoolean(KEY_MET, true)
        set(value) = prefs.edit().putBoolean(KEY_MET, value).apply()

    var chicagoEnabled: Boolean
        get() = prefs.getBoolean(KEY_CHICAGO, true)
        set(value) = prefs.edit().putBoolean(KEY_CHICAGO, value).apply()

    var louvreEnabled: Boolean
        get() = prefs.getBoolean(KEY_LOUVRE, true)
        set(value) = prefs.edit().putBoolean(KEY_LOUVRE, value).apply()

    var orsayEnabled: Boolean
        get() = prefs.getBoolean(KEY_ORSAY, true)
        set(value) = prefs.edit().putBoolean(KEY_ORSAY, value).apply()

    var rijksmuseumEnabled: Boolean
        get() = prefs.getBoolean(KEY_RIJKSMUSEUM, true)
        set(value) = prefs.edit().putBoolean(KEY_RIJKSMUSEUM, value).apply()

    var nationalGalleryLondonEnabled: Boolean
        get() = prefs.getBoolean(KEY_NATIONAL_GALLERY_LONDON, true)
        set(value) = prefs.edit().putBoolean(KEY_NATIONAL_GALLERY_LONDON, value).apply()

    var nationalGalleryWashingtonEnabled: Boolean
        get() = prefs.getBoolean(KEY_NATIONAL_GALLERY_WASHINGTON, true)
        set(value) = prefs.edit().putBoolean(KEY_NATIONAL_GALLERY_WASHINGTON, value).apply()

    var favoritesOnlyEnabled: Boolean
        get() = prefs.getBoolean(KEY_FAVORITES_ONLY, false)
        set(value) = prefs.edit().putBoolean(KEY_FAVORITES_ONLY, value).apply()

    var intervalSeconds: Int
        get() = prefs.getInt(KEY_INTERVAL, 15)
        set(value) = prefs.edit().putInt(KEY_INTERVAL, value).apply()

    var captionMode: String
        get() = prefs.getString(KEY_CAPTION_MODE, "AUTO_HIDE") ?: "AUTO_HIDE"
        set(value) = prefs.edit().putString(KEY_CAPTION_MODE, value).apply()

    var showCaptions: Boolean
        get() = captionMode != "OFF"
        set(value) {
            captionMode = if (value) "AUTO_HIDE" else "OFF"
        }

    var kenBurnsEnabled: Boolean
        get() = prefs.getBoolean(KEY_KEN_BURNS, true)
        set(value) = prefs.edit().putBoolean(KEY_KEN_BURNS, value).apply()

    var parallaxEnabled: Boolean
        get() = prefs.getBoolean(KEY_PARALLAX, true)
        set(value) = prefs.edit().putBoolean(KEY_PARALLAX, value).apply()

    var filterCategory: String
        get() = prefs.getString(KEY_FILTER_CATEGORY, "ALL") ?: "ALL"
        set(value) = prefs.edit().putString(KEY_FILTER_CATEGORY, value).apply()

    var filterQuery: String
        get() = prefs.getString(KEY_FILTER_QUERY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_FILTER_QUERY, value).apply()

    var searchScope: String
        get() = prefs.getString(KEY_SEARCH_SCOPE, "ALL") ?: "ALL"
        set(value) = prefs.edit().putString(KEY_SEARCH_SCOPE, value).apply()

    var dailyUpdateCheckEnabled: Boolean
        get() = prefs.getBoolean(KEY_DAILY_UPDATE_CHECK, true)
        set(value) = prefs.edit().putBoolean(KEY_DAILY_UPDATE_CHECK, value).apply()

    var showUpdateIconEnabled: Boolean
        get() = prefs.getBoolean(KEY_SHOW_UPDATE_ICON, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_UPDATE_ICON, value).apply()

    fun getFavorites(): List<Painting> {
        val jsonStr = prefs.getString(KEY_FAVORITES, "[]") ?: "[]"
        val result = mutableListOf<Painting>()
        var hasCorruptedItems = false

        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                try {
                    val o = array.getJSONObject(i)
                    val imgUrl = o.optString("imageUrl", "")
                    if (imgUrl.isNotBlank()) {
                        result.add(
                            Painting(
                                title = o.optString("title", "Untitled"),
                                artist = o.optString("artist", "Unknown Artist"),
                                date = o.optString("date", ""),
                                museum = o.optString("museum", ""),
                                imageUrl = imgUrl
                            )
                        )
                    } else {
                        hasCorruptedItems = true
                    }
                } catch (e: Exception) {
                    hasCorruptedItems = true
                    Log.e("Arteframe", "Corrupted item entry in favorites JSON at index $i", e)
                }
            }
        } catch (e: Exception) {
            hasCorruptedItems = true
            Log.e("Arteframe", "Failed to parse favorites JSON array", e)
        }

        if (hasCorruptedItems) {
            saveFavorites(result)
        }

        return result
    }

    fun isFavorite(painting: Painting): Boolean {
        if (painting.imageUrl.isBlank()) return false
        val favorites = getFavorites()
        return favorites.any { it.imageUrl == painting.imageUrl }
    }

    fun toggleFavorite(painting: Painting): Boolean {
        if (painting.imageUrl.isBlank()) return false
        val favorites = getFavorites().toMutableList()
        val existingIndex = favorites.indexOfFirst { it.imageUrl == painting.imageUrl }
        val isNowFav: Boolean
        if (existingIndex >= 0) {
            favorites.removeAt(existingIndex)
            isNowFav = false
        } else {
            favorites.add(painting)
            isNowFav = true
        }

        saveFavorites(favorites)
        return isNowFav
    }

    private fun saveFavorites(favorites: List<Painting>) {
        val array = JSONArray()
        for (p in favorites) {
            val o = JSONObject()
            o.put("title", p.title)
            o.put("artist", p.artist)
            o.put("date", p.date)
            o.put("museum", p.museum)
            o.put("imageUrl", p.imageUrl)
            array.put(o)
        }
        prefs.edit().putString(KEY_FAVORITES, array.toString()).apply()
    }

    fun getSettings(): AppSettings {
        return AppSettings(
            clevelandEnabled = clevelandEnabled,
            metEnabled = metEnabled,
            chicagoEnabled = chicagoEnabled,
            louvreEnabled = louvreEnabled,
            orsayEnabled = orsayEnabled,
            rijksmuseumEnabled = rijksmuseumEnabled,
            nationalGalleryLondonEnabled = nationalGalleryLondonEnabled,
            nationalGalleryWashingtonEnabled = nationalGalleryWashingtonEnabled,
            favoritesOnlyEnabled = favoritesOnlyEnabled,
            intervalSeconds = intervalSeconds,
            captionMode = captionMode,
            showCaptions = showCaptions,
            kenBurnsEnabled = kenBurnsEnabled,
            parallaxEnabled = parallaxEnabled,
            filterCategory = filterCategory,
            filterQuery = filterQuery,
            searchScope = searchScope
        )
    }

    companion object {
        private const val KEY_CLEVELAND = "cleveland_enabled"
        private const val KEY_MET = "met_enabled"
        private const val KEY_CHICAGO = "chicago_enabled"
        private const val KEY_LOUVRE = "louvre_enabled"
        private const val KEY_ORSAY = "orsay_enabled"
        private const val KEY_RIJKSMUSEUM = "rijksmuseum_enabled"
        private const val KEY_NATIONAL_GALLERY_LONDON = "national_gallery_london_enabled"
        private const val KEY_NATIONAL_GALLERY_WASHINGTON = "national_gallery_washington_enabled"
        private const val KEY_FAVORITES_ONLY = "favorites_only_enabled"
        private const val KEY_FAVORITES = "favorites_json"
        private const val KEY_INTERVAL = "interval_seconds"
        private const val KEY_CAPTION_MODE = "caption_mode"
        private const val KEY_KEN_BURNS = "ken_burns_enabled"
        private const val KEY_PARALLAX = "parallax_enabled"
        private const val KEY_FILTER_CATEGORY = "filter_category"
        private const val KEY_FILTER_QUERY = "filter_query"
        private const val KEY_SEARCH_SCOPE = "search_scope"
        private const val KEY_DAILY_UPDATE_CHECK = "daily_update_check_enabled"
        private const val KEY_SHOW_UPDATE_ICON = "show_update_icon_enabled"
    }
}
