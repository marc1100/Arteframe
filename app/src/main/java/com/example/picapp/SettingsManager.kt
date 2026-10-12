package com.example.picapp

import android.content.Context
import android.content.SharedPreferences

/**
 * App settings model.
 */
data class AppSettings(
    val clevelandEnabled: Boolean = true,
    val metEnabled: Boolean = true,
    val chicagoEnabled: Boolean = true,
    val vaMuseumEnabled: Boolean = true,
    val intervalSeconds: Int = 15,
    val showCaptions: Boolean = true,
    val kenBurnsEnabled: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val filterCategory: String = "ALL",
    val filterQuery: String = ""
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

    var vaMuseumEnabled: Boolean
        get() = prefs.getBoolean(KEY_VA, true)
        set(value) = prefs.edit().putBoolean(KEY_VA, value).apply()

    var intervalSeconds: Int
        get() = prefs.getInt(KEY_INTERVAL, 15)
        set(value) = prefs.edit().putInt(KEY_INTERVAL, value).apply()

    var showCaptions: Boolean
        get() = prefs.getBoolean(KEY_SHOW_CAPTIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_CAPTIONS, value).apply()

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

    fun getSettings(): AppSettings {
        return AppSettings(
            clevelandEnabled = clevelandEnabled,
            metEnabled = metEnabled,
            chicagoEnabled = chicagoEnabled,
            vaMuseumEnabled = vaMuseumEnabled,
            intervalSeconds = intervalSeconds,
            showCaptions = showCaptions,
            kenBurnsEnabled = kenBurnsEnabled,
            parallaxEnabled = parallaxEnabled,
            filterCategory = filterCategory,
            filterQuery = filterQuery
        )
    }

    companion object {
        private const val KEY_CLEVELAND = "cleveland_enabled"
        private const val KEY_MET = "met_enabled"
        private const val KEY_CHICAGO = "chicago_enabled"
        private const val KEY_VA = "va_enabled"
        private const val KEY_INTERVAL = "interval_seconds"
        private const val KEY_SHOW_CAPTIONS = "show_captions"
        private const val KEY_KEN_BURNS = "ken_burns_enabled"
        private const val KEY_PARALLAX = "parallax_enabled"
        private const val KEY_FILTER_CATEGORY = "filter_category"
        private const val KEY_FILTER_QUERY = "filter_query"
    }
}
