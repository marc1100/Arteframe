package com.mark1100.arteframe

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import coil.Coil
import coil.ImageLoader
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient

enum class SlideshowFocus { NONE, STAR, PAUSE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Setup global Coil ImageLoader with custom User-Agent interceptor
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "Arteframe/1.3.3 (https://github.com/marc1100/Arteframe; personal TV screensaver)")
                    .build()
                chain.proceed(request)
            }
            .build()

        val imageLoader = ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .build()

        Coil.setImageLoader(imageLoader)

        val settingsManager = SettingsManager(this)

        // Schedule (or cancel) the daily background update check at app start.
        // Network request happens only inside the WorkManager job itself.
        UpdateCheckScheduler.apply(this, settingsManager.dailyUpdateCheckEnabled)

        setContent {
            var isLoading by remember { mutableStateOf(true) }
            var isSlideshowMode by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                delay(2000)
                isLoading = false
            }

            Crossfade(
                targetState = when {
                    isLoading -> "loading"
                    isSlideshowMode -> "slideshow"
                    else -> "settings"
                },
                animationSpec = tween(600),
                label = "screenTransition"
            ) { state ->
                when (state) {
                    "loading" -> LoadingSplash()
                    "slideshow" -> {
                        BackHandler {
                            isSlideshowMode = false
                        }
                        Slideshow(settingsManager = settingsManager)
                    }
                    else -> {
                        SettingsScreen(
                            settingsManager = settingsManager,
                            onStartSlideshow = {
                                isSlideshowMode = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Slideshow(
    settingsManager: SettingsManager,
    showUpdateBadgeOption: Boolean = false
) {
    val settings = remember { settingsManager.getSettings() }
    val context = LocalContext.current
    val repository = remember(settings) { ArtworkRepository(context, settings) }

    var current by remember { mutableStateOf<Painting?>(null) }
    var message by remember { mutableStateOf("[Log] Initializing sources...") }

    var isPaused by remember { mutableStateOf(false) }
    var isFav by remember(current) { mutableStateOf(current?.let { settingsManager.isFavorite(it) } ?: false) }
    var focusedControl by remember { mutableStateOf(SlideshowFocus.NONE) }

    var controlsVisibleKey by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var areControlsVisible by remember { mutableStateOf(false) }

    // Caption Auto-hide State
    var captionVisibleKey by remember(current) { mutableLongStateOf(System.currentTimeMillis()) }
    var isCaptionVisible by remember { mutableStateOf(settings.captionMode != "OFF") }

    // DreamService-only update badge state (never shown in MainActivity slideshow;
    // the top-right corner there is reserved for the Favorites star).
    val showUpdateBadge = remember(showUpdateBadgeOption, context) {
        if (!showUpdateBadgeOption) {
            false
        } else {
            val currentVersion = try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
            } catch (e: Exception) {
                ""
            }
            shouldShowUpdateIcon(
                showIconSetting = settings.showUpdateIconEnabled,
                latestVersion = LastKnownReleaseStore(context).load()?.latestVersion,
                currentVersion = currentVersion
            )
        }
    }

    // Badge visibility is independent of caption mode: fades in with each painting
    // and auto-hides after UpdateBadgePolicy.AUTO_HIDE_SECONDS (burn-in protection).
    var isBadgeVisible by remember { mutableStateOf(false) }
    LaunchedEffect(current, showUpdateBadge) {
        if (showUpdateBadge && current != null) {
            isBadgeVisible = true
            delay(UpdateBadgePolicy.AUTO_HIDE_SECONDS * 1000)
            isBadgeVisible = false
        } else {
            isBadgeVisible = false
        }
    }
    val badgeVersion = remember(showUpdateBadge, context) {
        if (!showUpdateBadge) "" else LastKnownReleaseStore(context).load()?.latestVersion ?: ""
    }

    // History and Manual Navigation State
    val history = remember { mutableStateListOf<Painting>() }
    var historyIndex by remember { mutableIntStateOf(-1) }
    var manualAdvanceTrigger by remember { mutableLongStateOf(0L) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Auto-hide controls (Star & Pause) after 3 seconds of remote inactivity
    LaunchedEffect(controlsVisibleKey) {
        if (areControlsVisible) {
            delay(3000L)
            areControlsVisible = false
            focusedControl = SlideshowFocus.NONE
        }
    }

    // Auto-hide captions after 5 seconds
    LaunchedEffect(current, captionVisibleKey, settings.captionMode) {
        when (settings.captionMode) {
            "OFF" -> {
                isCaptionVisible = false
            }
            "ALWAYS" -> {
                isCaptionVisible = true
            }
            "AUTO_HIDE" -> {
                if (current != null) {
                    isCaptionVisible = true
                    delay(5000L)
                    isCaptionVisible = false
                } else {
                    isCaptionVisible = false
                }
            }
        }
    }

    // Main Slideshow Loop
    LaunchedEffect(settings, manualAdvanceTrigger) {
        while (true) {
            // Refill queue via Repository
            repository.refillQueueIfNeeded { logMsg -> message = logMsg }

            // Advance artwork cleanly: fetch next from repository queue or move forward
            if (historyIndex == -1 || (historyIndex == history.size - 1 && repository.hasReadyArtworks())) {
                val next = repository.fetchAndPrecacheNext { logMsg -> message = logMsg }
                if (next == null) {
                    delay(1000L)
                    continue
                }

                history.add(next)
                historyIndex = history.size - 1
                current = next
            } else if (historyIndex < history.size - 1) {
                historyIndex++
                current = history[historyIndex]
            } else if (!repository.hasReadyArtworks() && history.isNotEmpty()) {
                // Loop back to start of history ONLY if queue is completely empty
                historyIndex = 0
                current = history[0]
            }

            // Display and delay for configured interval (respecting pause state)
            var elapsed = 0L
            val targetDelay = settings.intervalSeconds * 1000L
            while (elapsed < targetDelay || isPaused) {
                delay(200L)
                if (!isPaused) {
                    elapsed += 200L
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    areControlsVisible = true
                    controlsVisibleKey = System.currentTimeMillis()
                    captionVisibleKey = System.currentTimeMillis()

                    when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            // Navigate to PREVIOUS painting in history
                            if (historyIndex > 0) {
                                historyIndex--
                                current = history[historyIndex]
                                manualAdvanceTrigger = System.currentTimeMillis()
                            }
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            // Navigate to NEXT painting in history / queue
                            if (historyIndex < history.size - 1) {
                                historyIndex++
                                current = history[historyIndex]
                                manualAdvanceTrigger = System.currentTimeMillis()
                            } else {
                                // Forces picking next artwork from queue
                                historyIndex = history.size - 1
                                manualAdvanceTrigger = System.currentTimeMillis()
                            }
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            focusedControl = SlideshowFocus.STAR
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            if (focusedControl == SlideshowFocus.STAR || focusedControl == SlideshowFocus.NONE) {
                                focusedControl = SlideshowFocus.PAUSE
                            } else {
                                focusedControl = SlideshowFocus.NONE
                            }
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER -> {
                            when (focusedControl) {
                                SlideshowFocus.STAR -> {
                                    current?.let { p ->
                                        isFav = settingsManager.toggleFavorite(p)
                                    }
                                }
                                SlideshowFocus.PAUSE -> {
                                    isPaused = !isPaused
                                }
                                SlideshowFocus.NONE -> {
                                    isPaused = !isPaused
                                }
                            }
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                        KeyEvent.KEYCODE_MEDIA_PLAY,
                        KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                            isPaused = !isPaused
                            true
                        }
                        KeyEvent.KEYCODE_STAR -> {
                            current?.let { p ->
                                isFav = settingsManager.toggleFavorite(p)
                            }
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        Crossfade(
            targetState = current,
            animationSpec = tween(1500),
            label = "painting"
        ) { p ->
            if (p == null) {
                LoadingSplash(statusMessage = message)
            } else {
                Box(Modifier.fillMaxSize()) {
                    PaintingDisplayItem(
                        painting = p,
                        settings = settings,
                        isPaused = isPaused
                    )

                    ArtworkCaptionOverlay(
                        painting = p,
                        visible = isCaptionVisible,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )

                    // Screensaver-only informational badge (auto-hides on its own timer).
                    if (showUpdateBadge) {
                        UpdateAvailableBadge(
                            visible = isBadgeVisible,
                            newVersion = badgeVersion,
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }

        FavoriteStarButton(
            visible = areControlsVisible && current != null,
            isFavorite = isFav,
            isFocused = focusedControl == SlideshowFocus.STAR,
            onClick = {
                areControlsVisible = true
                controlsVisibleKey = System.currentTimeMillis()
                focusedControl = SlideshowFocus.STAR
                current?.let { p ->
                    isFav = settingsManager.toggleFavorite(p)
                }
            },
            modifier = Modifier.align(Alignment.TopEnd)
        )

        PauseIndicatorButton(
            visible = areControlsVisible && current != null,
            isPaused = isPaused,
            isFocused = focusedControl == SlideshowFocus.PAUSE,
            isCaptionVisible = isCaptionVisible,
            onClick = {
                areControlsVisible = true
                controlsVisibleKey = System.currentTimeMillis()
                focusedControl = SlideshowFocus.PAUSE
                isPaused = !isPaused
            },
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}
