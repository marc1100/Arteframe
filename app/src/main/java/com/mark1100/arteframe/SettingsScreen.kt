package com.mark1100.arteframe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    onStartSlideshow: () -> Unit
) {
    val context = LocalContext.current
    val currentVersionName = remember {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: "1.3.7"
        } catch (_: Exception) {
            "1.3.7"
        }
    }

    var clevelandEnabled by remember { mutableStateOf(settingsManager.clevelandEnabled) }
    var metEnabled by remember { mutableStateOf(settingsManager.metEnabled) }
    var chicagoEnabled by remember { mutableStateOf(settingsManager.chicagoEnabled) }
    var louvreEnabled by remember { mutableStateOf(settingsManager.louvreEnabled) }
    var orsayEnabled by remember { mutableStateOf(settingsManager.orsayEnabled) }
    var rijksmuseumEnabled by remember { mutableStateOf(settingsManager.rijksmuseumEnabled) }
    var nationalGalleryLondonEnabled by remember { mutableStateOf(settingsManager.nationalGalleryLondonEnabled) }
    var nationalGalleryWashingtonEnabled by remember { mutableStateOf(settingsManager.nationalGalleryWashingtonEnabled) }
    var favoritesOnlyEnabled by remember { mutableStateOf(settingsManager.favoritesOnlyEnabled) }
    var intervalSeconds by remember { mutableIntStateOf(settingsManager.intervalSeconds) }
    var captionMode by remember { mutableStateOf(settingsManager.captionMode) }
    var kenBurnsEnabled by remember { mutableStateOf(settingsManager.kenBurnsEnabled) }
    var parallaxEnabled by remember { mutableStateOf(settingsManager.parallaxEnabled) }
    var currentFilterQuery by remember { mutableStateOf(settingsManager.filterQuery) }
    var showArtistDialog by remember { mutableStateOf(false) }
    var showStyleDialog by remember { mutableStateOf(false) }

    val favoritesCount = remember { settingsManager.getFavorites().size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(horizontal = 48.dp, vertical = 32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Arteframe — Settings",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Turn your TV into a fine art museum canvas",
            color = Color(0xFFAAAAAA),
            fontSize = 18.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Favorites Section
        FavoritesSection(
            favoritesCount = favoritesCount,
            favoritesOnlyEnabled = favoritesOnlyEnabled,
            onCheckedChange = { checked ->
                favoritesOnlyEnabled = checked
                settingsManager.favoritesOnlyEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Museum Sources Section
        MuseumSourcesSection(
            clevelandEnabled = clevelandEnabled,
            metEnabled = metEnabled,
            chicagoEnabled = chicagoEnabled,
            louvreEnabled = louvreEnabled,
            orsayEnabled = orsayEnabled,
            rijksmuseumEnabled = rijksmuseumEnabled,
            nationalGalleryLondonEnabled = nationalGalleryLondonEnabled,
            nationalGalleryWashingtonEnabled = nationalGalleryWashingtonEnabled,
            onClevelandChange = { checked ->
                clevelandEnabled = checked
                settingsManager.clevelandEnabled = checked
            },
            onMetChange = { checked ->
                metEnabled = checked
                settingsManager.metEnabled = checked
            },
            onChicagoChange = { checked ->
                chicagoEnabled = checked
                settingsManager.chicagoEnabled = checked
            },
            onLouvreChange = { checked ->
                louvreEnabled = checked
                settingsManager.louvreEnabled = checked
            },
            onOrsayChange = { checked ->
                orsayEnabled = checked
                settingsManager.orsayEnabled = checked
            },
            onRijksmuseumChange = { checked ->
                rijksmuseumEnabled = checked
                settingsManager.rijksmuseumEnabled = checked
            },
            onNationalGalleryLondonChange = { checked ->
                nationalGalleryLondonEnabled = checked
                settingsManager.nationalGalleryLondonEnabled = checked
            },
            onNationalGalleryWashingtonChange = { checked ->
                nationalGalleryWashingtonEnabled = checked
                settingsManager.nationalGalleryWashingtonEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Slide Interval Section
        SlideIntervalSection(
            intervalSeconds = intervalSeconds,
            onIntervalSelected = { sec ->
                intervalSeconds = sec
                settingsManager.intervalSeconds = sec
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Custom Keyword Search Section
        CustomSearchSection(
            settingsManager = settingsManager,
            currentFilterQuery = currentFilterQuery,
            filterCategory = settingsManager.filterCategory,
            onSearchQuerySubmitted = { query ->
                currentFilterQuery = query
                settingsManager.filterCategory = "Search"
                settingsManager.filterQuery = query
            },
            onClearSearch = {
                currentFilterQuery = ""
                settingsManager.filterCategory = "ALL"
                settingsManager.filterQuery = ""
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Styles & Movements Catalog Selector
        StyleCatalogSection(
            settingsManager = settingsManager,
            currentFilterQuery = currentFilterQuery,
            onOpenDialog = { showStyleDialog = true }
        )

        if (showStyleDialog) {
            StylePickerDialog(
                currentFilterQuery = currentFilterQuery,
                onStyleSelected = { option ->
                    currentFilterQuery = option.query
                    settingsManager.filterCategory = option.group
                    settingsManager.filterQuery = option.query
                    showStyleDialog = false
                },
                onDismiss = { showStyleDialog = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Art Themes & Filters Section
        ArtThemesSection(
            currentFilterQuery = currentFilterQuery,
            onOptionSelected = { option ->
                currentFilterQuery = option.query
                settingsManager.filterCategory = option.group
                settingsManager.filterQuery = option.query
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Artist Catalog Entry Button & Dialog
        ArtistCatalogSection(
            settingsManager = settingsManager,
            currentFilterQuery = currentFilterQuery,
            onOpenDialog = { showArtistDialog = true }
        )

        if (showArtistDialog) {
            ArtistPickerDialog(
                currentFilterQuery = currentFilterQuery,
                onArtistSelected = { option ->
                    currentFilterQuery = option.query
                    settingsManager.filterCategory = option.group
                    settingsManager.filterQuery = option.query
                    showArtistDialog = false
                },
                onDismiss = { showArtistDialog = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual Effects Section
        VisualEffectsSection(
            kenBurnsEnabled = kenBurnsEnabled,
            parallaxEnabled = parallaxEnabled,
            onKenBurnsChange = { checked ->
                kenBurnsEnabled = checked
                settingsManager.kenBurnsEnabled = checked
            },
            onParallaxChange = { checked ->
                parallaxEnabled = checked
                settingsManager.parallaxEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Caption Settings Section
        CaptionSettingsSection(
            captionMode = captionMode,
            onCaptionModeSelected = { modeKey ->
                captionMode = modeKey
                settingsManager.captionMode = modeKey
            }
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Start Arteframe Action Button
        StartSlideshowButton(onStartSlideshow = onStartSlideshow)

        Spacer(modifier = Modifier.height(36.dp))

        // Application Updates Section (Placed below Start Arteframe button)
        UpdatesSection(
            settingsManager = settingsManager,
            currentVersionName = currentVersionName
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Footer Text (Dynamic version string)
        Text(
            text = "Arteframe v$currentVersionName (build 059) • © mark1100",
            color = Color(0xFF666666),
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun UpdatesSection(
    settingsManager: SettingsManager,
    currentVersionName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updateManager = remember { AppUpdateManager() }

    // Saved release info from earlier checks (manual or background):
    // shown immediately on section open, without any new network request.
    val lastKnown = remember { updateManager.lastKnownRelease(context) }
    var checkState by remember {
        mutableStateOf<UpdateCheckResult?>(
            if (lastKnown != null && isUpdateAvailable(lastKnown.latestVersion, currentVersionName)) {
                UpdateCheckResult.UpdateAvailable(
                    ReleaseInfo(
                        tagName = lastKnown.tagName.ifBlank { "v${lastKnown.latestVersion}" },
                        versionName = lastKnown.latestVersion,
                        name = lastKnown.tagName,
                        body = lastKnown.notes,
                        htmlUrl = lastKnown.htmlUrl.ifBlank { "https://github.com/marc1100/Arteframe/releases" },
                        apkDownloadUrl = lastKnown.apkDownloadUrl,
                        apkSize = lastKnown.apkSize,
                        checksumDownloadUrl = lastKnown.checksumDownloadUrl
                    )
                )
            } else {
                null
            }
        )
    }
    var isChecking by remember { mutableStateOf(false) }

    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var downloadProgress by remember { mutableIntStateOf(-1) }
    var downloadStatusText by remember { mutableStateOf<String?>(null) }
    var showReleaseUrlText by remember { mutableStateOf<String?>(null) }

    var btnCheckFocused by remember { mutableStateOf(false) }
    var btnDownloadFocused by remember { mutableStateOf(false) }
    var btnShowUrlFocused by remember { mutableStateOf(false) }

    var dailyCheckEnabled by remember { mutableStateOf(settingsManager.dailyUpdateCheckEnabled) }
    var showIconEnabled by remember { mutableStateOf(settingsManager.showUpdateIconEnabled) }

    // Time of the last check for NEW versions (from saved data or the just-finished manual check).
    var lastCheckedAtMillis by remember { mutableStateOf(lastKnown?.checkedAtMillis ?: 0L) }
    val lastCheckedText = remember(lastCheckedAtMillis) {
        if (lastCheckedAtMillis <= 0L) "Last checked: never" else {
            val dt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
            dt.timeZone = java.util.TimeZone.getDefault()
            "Last checked: " + dt.format(java.util.Date(lastCheckedAtMillis))
        }
    }

    Text(
        text = "Application Updates",
        color = Color(0xFFCCCCCC),
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 2.dp)
    )
    Text(
        text = "Check GitHub Releases for application updates",
        color = Color(0xFF888888),
        fontSize = 13.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF333333), RoundedCornerShape(10.dp))
            .padding(bottom = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Current Version: $currentVersionName",
                color = Color(0xFFDDDDDD),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Daily update check toggle
            SettingSwitchRow(
                title = "Daily update check",
                subtitle = "Checks GitHub once a day in the background. Can be turned off. No notifications.",
                checked = dailyCheckEnabled,
                onCheckedChange = { checked ->
                    dailyCheckEnabled = checked
                    settingsManager.dailyUpdateCheckEnabled = checked
                    UpdateCheckScheduler.apply(context, checked)
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Screensaver icon toggle
            SettingSwitchRow(
                title = "Show update icon in screensaver",
                subtitle = "Small informational badge in the screensaver when a new version is available. Installation is done in Arteframe menu.",
                checked = showIconEnabled,
                onCheckedChange = { checked ->
                    showIconEnabled = checked
                    settingsManager.showUpdateIconEnabled = checked
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (!isChecking) {
                        isChecking = true
                        downloadStatusText = null
                        showReleaseUrlText = null
                        downloadProgress = -1
                        scope.launch {
                            checkState = updateManager.checkLatestRelease(context, currentVersionName)
                            lastCheckedAtMillis = System.currentTimeMillis()
                            isChecking = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .onFocusChanged { btnCheckFocused = it.isFocused }
                    .border(
                        width = if (btnCheckFocused) 2.dp else 0.dp,
                        color = if (btnCheckFocused) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                Text(
                    text = if (isChecking) "Checking..." else "Check for updates",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            checkState?.let { result ->
                Spacer(modifier = Modifier.height(10.dp))
                when (result) {
                    is UpdateCheckResult.UpToDate -> {
                        Text(
                            text = "App is up to date (v${result.currentVersion})",
                            color = Color(0xFF81C784),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    is UpdateCheckResult.Error -> {
                        Text(
                            text = "Status: ${result.message}",
                            color = Color(0xFFE57373),
                            fontSize = 13.sp
                        )
                    }
                    is UpdateCheckResult.UpdateAvailable -> {
                        val info = result.info
                        Text(
                            text = "New Version Available: v${info.versionName}",
                            color = Color(0xFFFFD54F),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lastCheckedText,
                            color = Color(0xFF999999),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        if (info.body.isNotBlank()) {
                            val cleanNotes = remember(info.body) {
                                info.body.replace(Regex("""<[^>]*>"""), "")
                                    .replace(Regex("""[#*`\-_]"""), "")
                                    .trim()
                                    .take(200)
                            }
                            Text(
                                text = "Release Notes: $cleanNotes",
                                color = Color(0xFFBBBBBB),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (downloadProgress < 0) {
                                Button(
                                    onClick = {
                                        downloadStatusText = "Starting download..."
                                        downloadProgress = 0
                                        downloadJob = scope.launch {
                                            when (val dl = updateManager.downloadUpdate(context, info) { pct -> downloadProgress = pct }) {
                                                is UpdateDownloadResult.Success -> {
                                                    downloadProgress = -1
                                                    downloadStatusText = "Download complete. Launching installer..."
                                                    when (val inst = updateManager.installUpdate(context, dl.apkFile)) {
                                                        is UpdateInstallResult.Launched -> {
                                                            downloadStatusText = "Installer launched. Confirm installation in system window."
                                                        }
                                                        is UpdateInstallResult.NeedsPermission -> {
                                                            downloadStatusText = "Permission required: Please enable 'Install unknown apps' for Arteframe in system settings, then return here."
                                                        }
                                                        is UpdateInstallResult.ManualInstructions -> {
                                                            downloadStatusText = "Please enable 'Install unknown apps' for Arteframe manually in Android Settings -> Apps -> Special app access, or install via ADB."
                                                        }
                                                        is UpdateInstallResult.Error -> {
                                                            downloadStatusText = "Install failed: ${inst.message}"
                                                        }
                                                    }
                                                }
                                                is UpdateDownloadResult.ChecksumNotPublished -> {
                                                    downloadProgress = -1
                                                    downloadStatusText = "checksum not published: Automatic installation is disabled for security. View release on GitHub:"
                                                    showReleaseUrlText = dl.htmlUrl
                                                }
                                                is UpdateDownloadResult.Error -> {
                                                    downloadProgress = -1
                                                    downloadStatusText = "Error: ${dl.message}"
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .onFocusChanged { btnDownloadFocused = it.isFocused }
                                        .border(
                                            width = if (btnDownloadFocused) 2.dp else 0.dp,
                                            color = if (btnDownloadFocused) Color.White else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                ) {
                                    Text("Download and install", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        downloadJob?.cancel()
                                        downloadJob = null
                                        downloadProgress = -1
                                        downloadStatusText = "Download cancelled."
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Cancel", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    showReleaseUrlText = info.htmlUrl
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF424242)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .onFocusChanged { btnShowUrlFocused = it.isFocused }
                                    .border(
                                        width = if (btnShowUrlFocused) 2.dp else 0.dp,
                                        color = if (btnShowUrlFocused) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                            ) {
                                Text("Show release page address", color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            if (downloadProgress >= 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Downloading: $downloadProgress%",
                    color = Color(0xFF64B5F6),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            downloadStatusText?.let { status ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = status,
                    color = Color.White,
                    fontSize = 13.sp
                )
            }

            showReleaseUrlText?.let { url ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Release Page URL: $url",
                    color = Color(0xFF81D4FA),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CustomSearchSection(
    settingsManager: SettingsManager,
    currentFilterQuery: String,
    filterCategory: String,
    onSearchQuerySubmitted: (String) -> Unit,
    onClearSearch: () -> Unit
) {
    var searchText by remember(currentFilterQuery, filterCategory) {
        mutableStateOf(if (filterCategory == "Search") currentFilterQuery else "")
    }
    var searchScope by remember { mutableStateOf(settingsManager.searchScope) }
    var isCardFocused by remember { mutableStateOf(false) }

    val scopeOptions = listOf(
        "ALL" to "🔍 All Fields",
        "ARTWORKS" to "🖼️ Titles & Subjects Only",
        "ARTISTS" to "🎨 Artist Names Only"
    )

    Text(
        text = "Custom Keyword Search",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Text(
        text = "Type any word, artist, subject, or description (e.g. \"coffee\", \"sunset\", \"Venice\", \"winter\")",
        color = Color(0xFFAAAAAA),
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (filterCategory == "Search" && currentFilterQuery.isNotBlank()) Color(0xFF1565C0) else Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isCardFocused = it.isFocused }
            .border(
                width = if (isCardFocused) 3.dp else 0.dp,
                color = if (isCardFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🔍",
                    fontSize = 22.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )

                OutlinedTextField(
                    value = searchText,
                    onValueChange = { newText ->
                        searchText = newText
                        if (newText.isNotBlank()) {
                            onSearchQuerySubmitted(newText)
                        } else {
                            onClearSearch()
                        }
                    },
                    placeholder = {
                        Text("Search anything... (e.g. coffee, sunset, Venice)", color = Color(0xFF888888), fontSize = 16.sp)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF42A5F5),
                        unfocusedBorderColor = Color(0xFF555555),
                        focusedContainerColor = Color(0xFF1E1E1E),
                        unfocusedContainerColor = Color(0xFF1E1E1E)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )

                if (searchText.isNotBlank()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            searchText = ""
                            onClearSearch()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Clear", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Scope Selector Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                scopeOptions.forEach { (scopeKey, label) ->
                    val isSelected = searchScope == scopeKey
                    var isOptionFocused by remember { mutableStateOf(false) }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF388E3C) else Color(0xFF1E1E1E)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .onFocusChanged { isOptionFocused = it.isFocused }
                            .border(
                                width = if (isOptionFocused) 2.dp else 0.dp,
                                color = if (isOptionFocused) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                searchScope = scopeKey
                                settingsManager.searchScope = scopeKey
                                if (searchText.isNotBlank()) {
                                    onSearchQuerySubmitted(searchText)
                                }
                            }
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesSection(
    favoritesCount: Int,
    favoritesOnlyEnabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Text(
        text = "Favorites Collection",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    SettingSwitchRow(
        title = "⭐ Play Favorites Only ($favoritesCount saved)",
        subtitle = if (favoritesCount > 0) "Display only your saved favorite artworks" else "No favorite artworks saved yet. Star artworks during slideshow!",
        checked = favoritesOnlyEnabled,
        onCheckedChange = { checked ->
            if (checked && favoritesCount == 0) return@SettingSwitchRow
            onCheckedChange(checked)
        }
    )
}

@Composable
private fun MuseumSourcesSection(
    clevelandEnabled: Boolean,
    metEnabled: Boolean,
    chicagoEnabled: Boolean,
    louvreEnabled: Boolean,
    orsayEnabled: Boolean,
    rijksmuseumEnabled: Boolean,
    nationalGalleryLondonEnabled: Boolean,
    nationalGalleryWashingtonEnabled: Boolean,
    onClevelandChange: (Boolean) -> Unit,
    onMetChange: (Boolean) -> Unit,
    onChicagoChange: (Boolean) -> Unit,
    onLouvreChange: (Boolean) -> Unit,
    onOrsayChange: (Boolean) -> Unit,
    onRijksmuseumChange: (Boolean) -> Unit,
    onNationalGalleryLondonChange: (Boolean) -> Unit,
    onNationalGalleryWashingtonChange: (Boolean) -> Unit
) {
    Text(
        text = "Museum Sources",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    SettingSwitchRow(
        title = "Cleveland Museum of Art",
        subtitle = "Free CC0 collection from the Cleveland Museum of Art",
        checked = clevelandEnabled,
        onCheckedChange = { checked ->
            if (!checked && !metEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled && !rijksmuseumEnabled && !nationalGalleryLondonEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onClevelandChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "The Metropolitan Museum of Art (The Met)",
        subtitle = "Free CC0 collection from The Met, New York",
        checked = metEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled && !rijksmuseumEnabled && !nationalGalleryLondonEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onMetChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "Art Institute of Chicago",
        subtitle = "Free CC0 collection from the Art Institute of Chicago",
        checked = chicagoEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !metEnabled && !louvreEnabled && !orsayEnabled && !rijksmuseumEnabled && !nationalGalleryLondonEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onChicagoChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "The Louvre, Paris",
        subtitle = "World-renowned masterpieces from The Louvre, Paris (Wikimedia Commons)",
        checked = louvreEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !orsayEnabled && !rijksmuseumEnabled && !nationalGalleryLondonEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onLouvreChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "Musée d'Orsay, Paris",
        subtitle = "World's finest Impressionist masterpieces from Musée d'Orsay, Paris (Wikimedia Commons)",
        checked = orsayEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !louvreEnabled && !rijksmuseumEnabled && !nationalGalleryLondonEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onOrsayChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "Rijksmuseum, Amsterdam",
        subtitle = "Masterpieces of Rembrandt, Vermeer & Dutch Masters from Rijksmuseum, Amsterdam (Wikimedia Commons)",
        checked = rijksmuseumEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled && !nationalGalleryLondonEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onRijksmuseumChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "The National Gallery, London",
        subtitle = "British and European masterpieces from The National Gallery, London (Wikimedia Commons)",
        checked = nationalGalleryLondonEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled && !rijksmuseumEnabled && !nationalGalleryWashingtonEnabled) return@SettingSwitchRow
            onNationalGalleryLondonChange(checked)
        }
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "National Gallery of Art, Washington",
        subtitle = "Masterpieces of Da Vinci, Vermeer & Impressionists from NGA Washington, D.C. (Wikimedia Commons)",
        checked = nationalGalleryWashingtonEnabled,
        onCheckedChange = { checked ->
            if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled && !rijksmuseumEnabled && !nationalGalleryLondonEnabled) return@SettingSwitchRow
            onNationalGalleryWashingtonChange(checked)
        }
    )
}

@Composable
private fun SlideIntervalSection(
    intervalSeconds: Int,
    onIntervalSelected: (Int) -> Unit
) {
    val intervals = listOf(
        10 to "10 sec",
        15 to "15 sec",
        30 to "30 sec",
        60 to "1 min"
    )

    Text(
        text = "Slide Interval",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        intervals.forEach { (sec, label) ->
            val isSelected = intervalSeconds == sec
            var isFocused by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFF388E3C) else Color(0xFF2A2A2A)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .onFocusChanged { isFocused = it.isFocused }
                    .border(
                        width = if (isFocused) 3.dp else 0.dp,
                        color = if (isFocused) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onIntervalSelected(sec) }
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun StyleCatalogSection(
    settingsManager: SettingsManager,
    currentFilterQuery: String,
    onOpenDialog: () -> Unit
) {
    Text(
        text = "Art Styles & Movements Catalog",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Text(
        text = "ℹ️ Academic European & World Fine Art movements categorized by historical periods.",
        color = Color(0xFFAAAAAA),
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    var styleBtnFocused by remember { mutableStateOf(false) }
    val selectedStyleLabel = remember(currentFilterQuery) {
        var found = "All Movements"
        for ((_, options) in styleCatalogGroups) {
            val match = options.find { it.query == currentFilterQuery }
            if (match != null) {
                found = match.label
                break
            }
        }
        found
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (settingsManager.filterCategory == "Styles") Color(0xFF1565C0) else Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { styleBtnFocused = it.isFocused }
            .border(
                width = if (styleBtnFocused) 3.dp else 0.dp,
                color = if (styleBtnFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onOpenDialog() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "🏛 Choose Art Style & Movement (Academic Catalog)",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (settingsManager.filterCategory == "Styles") "Current: $selectedStyleLabel" else "Tap to open styles & movements catalog",
                    color = Color(0xFF999999),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Text(
                text = "▼",
                color = Color.White,
                fontSize = 18.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArtThemesSection(
    currentFilterQuery: String,
    onOptionSelected: (FilterOption) -> Unit
) {
    Text(
        text = "Regions, Eras & Subjects",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    filterGroups.forEach { (groupTitle, options) ->
        Text(
            text = groupTitle,
            color = Color(0xFFB0B0B0),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            options.forEach { option ->
                val isSelected = currentFilterQuery == option.query
                var isFocused by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF1565C0) else Color(0xFF2A2A2A)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .onFocusChanged { isFocused = it.isFocused }
                        .border(
                            width = if (isFocused) 3.dp else 0.dp,
                            color = if (isFocused) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onOptionSelected(option) }
                ) {
                    Text(
                        text = option.label,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtistCatalogSection(
    settingsManager: SettingsManager,
    currentFilterQuery: String,
    onOpenDialog: () -> Unit
) {
    Text(
        text = "Famous Artists Catalog",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Text(
        text = "ℹ️ Note: Only master artists whose artworks are in the public domain (CC0 Open Access) are available.",
        color = Color(0xFFAAAAAA),
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    var artistBtnFocused by remember { mutableStateOf(false) }
    val selectedArtistLabel = remember(currentFilterQuery) {
        var found = "All Artists"
        for ((_, options) in artistCatalogGroups) {
            val match = options.find { it.query == currentFilterQuery }
            if (match != null) {
                found = match.label
                break
            }
        }
        found
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (settingsManager.filterCategory == "Artists") Color(0xFF1565C0) else Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { artistBtnFocused = it.isFocused }
            .border(
                width = if (artistBtnFocused) 3.dp else 0.dp,
                color = if (artistBtnFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onOpenDialog() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "🎨 Choose Famous Artist (CC0 Masters Catalog)",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (settingsManager.filterCategory == "Artists") "Current: $selectedArtistLabel" else "Tap to open artist catalog",
                    color = Color(0xFF999999),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Text(
                text = "▼",
                color = Color.White,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
private fun VisualEffectsSection(
    kenBurnsEnabled: Boolean,
    parallaxEnabled: Boolean,
    onKenBurnsChange: (Boolean) -> Unit,
    onParallaxChange: (Boolean) -> Unit
) {
    Text(
        text = "Visual Effects",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    SettingSwitchRow(
        title = "Ken Burns Zoom Effect",
        subtitle = "Slow, smooth zoom-in animation on artworks during slideshow",
        checked = kenBurnsEnabled,
        onCheckedChange = onKenBurnsChange
    )

    Spacer(modifier = Modifier.height(8.dp))

    SettingSwitchRow(
        title = "Subtle Parallax Pan",
        subtitle = "Gentle shifting movement across the canvas during display",
        checked = parallaxEnabled,
        onCheckedChange = onParallaxChange
    )
}

@Composable
private fun CaptionSettingsSection(
    captionMode: String,
    onCaptionModeSelected: (String) -> Unit
) {
    val captionModes = listOf(
        "AUTO_HIDE" to "Auto-hide after 5 sec",
        "ALWAYS" to "Show always",
        "OFF" to "Disabled"
    )

    Text(
        text = "Artwork Info & Captions",
        color = Color(0xFFE0E0E0),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        captionModes.forEach { (modeKey, label) ->
            val isSelected = captionMode == modeKey
            var isFocused by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFF388E3C) else Color(0xFF2A2A2A)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .onFocusChanged { isFocused = it.isFocused }
                    .border(
                        width = if (isFocused) 3.dp else 0.dp,
                        color = if (isFocused) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onCaptionModeSelected(modeKey) }
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun StartSlideshowButton(
    onStartSlideshow: () -> Unit
) {
    var buttonFocused by remember { mutableStateOf(false) }
    Button(
        onClick = onStartSlideshow,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1E88E5)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .onFocusChanged { buttonFocused = it.isFocused }
            .border(
                width = if (buttonFocused) 3.dp else 0.dp,
                color = if (buttonFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .height(56.dp)
    ) {
        Text(
            text = "▶  Start Arteframe",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = if (isFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF999999),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF388E3C),
                    uncheckedThumbColor = Color(0xFFAAAAAA),
                    uncheckedTrackColor = Color(0xFF555555)
                )
            )
        }
    }
}
