package com.mark1100.arteframe

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ErrorResult
import coil.request.ImageRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.text.Normalizer

enum class SlideshowFocus { NONE, STAR, PAUSE }

fun String.normalizeArtistName(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    val noDiacritics = normalized.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    return noDiacritics.replace("-", " ").replace(".", "").replace("\\s+".toRegex(), " ").trim()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val settingsManager = SettingsManager(this)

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
fun Slideshow(settingsManager: SettingsManager) {
    val settings = remember { settingsManager.getSettings() }
    val context = LocalContext.current
    var current by remember { mutableStateOf<Painting?>(null) }
    var message by remember { mutableStateOf("Loading...") }

    var isPaused by remember { mutableStateOf(false) }
    var isFav by remember(current) { mutableStateOf(current?.let { settingsManager.isFavorite(it) } ?: false) }
    var focusedControl by remember { mutableStateOf(SlideshowFocus.NONE) }

    var controlsVisibleKey by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var areControlsVisible by remember { mutableStateOf(false) }

    // Caption Auto-hide State
    var captionVisibleKey by remember(current) { mutableLongStateOf(System.currentTimeMillis()) }
    var isCaptionVisible by remember { mutableStateOf(settings.captionMode != "OFF") }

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

    // Ken Burns effect & Subtle Parallax Pan
    val scale = remember { Animatable(1f) }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(current, settings.kenBurnsEnabled, settings.parallaxEnabled, isPaused) {
        if (current != null && !isPaused) {
            if (settings.kenBurnsEnabled) {
                scale.animateTo(
                    targetValue = 1.12f,
                    animationSpec = tween(
                        durationMillis = (settings.intervalSeconds * 1000).coerceAtLeast(5000),
                        easing = LinearEasing
                    )
                )
            }
            if (settings.parallaxEnabled) {
                offsetX.animateTo(
                    targetValue = 25f,
                    animationSpec = tween(
                        durationMillis = (settings.intervalSeconds * 1000).coerceAtLeast(5000),
                        easing = LinearEasing
                    )
                )
            }
        } else if (current != null) {
            scale.snapTo(scale.value)
            offsetX.snapTo(offsetX.value)
            offsetY.snapTo(offsetY.value)
        }
    }

    LaunchedEffect(settings, manualAdvanceTrigger) {
        val sources = getEnabledSources(settings, context).ifEmpty { allSources }
        val seen = HashSet<String>()          // Already displayed image URLs
        val queue = ArrayDeque<Painting>()    // Queue of paintings waiting to be displayed

        while (true) {
            // 1. Refill queue in advance by fetching batches from all enabled sources
            if (queue.size < 5) {
                if (seen.size > 2000) seen.clear()
                var loadedAny = false
                var lastError: Exception? = null

                val loadedBatches = mutableListOf<List<Painting>>()
                for (source in sources) {
                    try {
                        val rawBatch = source.loadBatch(settings.filterQuery)
                        // Strict diacritic & punctuation insensitive artist matching if filtering by artist
                        val batch = rawBatch.filter { painting ->
                            if (settings.filterCategory == "Artists") {
                                painting.artist.normalizeArtistName()
                                    .contains(settings.filterQuery.normalizeArtistName(), ignoreCase = true)
                            } else {
                                true
                            }
                        }.filter { seen.add(it.imageUrl) }

                        if (batch.isNotEmpty()) {
                            loadedBatches.add(batch)
                            loadedAny = true
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        lastError = e
                    }
                }

                if (loadedAny) {
                    val interleaved = interleaveBatches(loadedBatches)
                    interleaved.forEach { queue.addLast(it) }
                } else if (queue.isEmpty()) {
                    if (seen.isNotEmpty()) {
                        seen.clear()
                        continue
                    }
                    if (current == null) {
                        message = if (settings.filterCategory == "Artists") {
                            "No public domain CC0 artworks found for \"${settings.filterQuery}\" in selected museums."
                        } else {
                            "Connection error, retrying...\n${lastError?.message ?: ""}"
                        }
                    }
                    delay(5_000)
                    continue
                }
            }

            // 2. Advance artwork cleanly: fetch next from queue or move forward
            if (historyIndex == -1 || (historyIndex == history.size - 1 && queue.isNotEmpty())) {
                val next = queue.removeFirst()
                val result = context.imageLoader.execute(
                    ImageRequest.Builder(context).data(next.imageUrl).build()
                )
                if (result is ErrorResult) continue   // Image failed to load, pick next

                history.add(next)
                historyIndex = history.size - 1
                current = next
            } else if (historyIndex < history.size - 1) {
                historyIndex++
                current = history[historyIndex]
            } else if (queue.isEmpty() && history.isNotEmpty()) {
                // Loop back to start of history ONLY if queue is completely empty
                historyIndex = 0
                current = history[0]
            }

            scale.snapTo(1f)
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)

            // 3. Display and delay for configured interval (respecting pause state)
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
                    AsyncImage(
                        model = p.imageUrl,
                        contentDescription = p.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale.value,
                                scaleY = scale.value,
                                translationX = offsetX.value,
                                translationY = offsetY.value
                            )
                    )

                    // Caption Overlay with Auto-hide
                    AnimatedVisibility(
                        visible = isCaptionVisible,
                        enter = fadeIn(tween(400)),
                        exit = fadeOut(tween(400)),
                        modifier = Modifier.align(Alignment.BottomStart)
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCC000000))
                                    )
                                )
                                .padding(horizontal = 48.dp, vertical = 32.dp)
                        ) {
                            Text(
                                text = p.title,
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${p.artist}, ${p.date}",
                                color = Color(0xFFDDDDDD),
                                fontSize = 20.sp
                            )
                            Text(
                                text = p.museum,
                                color = Color(0xFF999999),
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Top-Right Corner: Favorites Star Icon Control (Auto-hides after 3 seconds)
        AnimatedVisibility(
            visible = areControlsVisible && current != null,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            val isFocused = focusedControl == SlideshowFocus.STAR
            Box(
                modifier = Modifier
                    .padding(top = 36.dp, end = 48.dp)
                    .background(Color(0x99121212), RoundedCornerShape(16.dp))
                    .border(
                        width = if (isFocused) 3.dp else 0.dp,
                        color = if (isFocused) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        areControlsVisible = true
                        controlsVisibleKey = System.currentTimeMillis()
                        focusedControl = SlideshowFocus.STAR
                        current?.let { p ->
                            isFav = settingsManager.toggleFavorite(p)
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isFav) "★" else "☆",
                    fontSize = 36.sp,
                    color = if (isFav) Color(0xFFFFD700) else Color(0xAAFFFFFF)
                )
            }
        }

        // Bottom-Right Corner: Pause Control / Indicator (Auto-hides after 3 seconds)
        AnimatedVisibility(
            visible = areControlsVisible && current != null,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            val isFocused = focusedControl == SlideshowFocus.PAUSE
            Box(
                modifier = Modifier
                    .padding(end = 48.dp, bottom = if (isCaptionVisible) 130.dp else 48.dp)
                    .background(Color(0xDD121212), RoundedCornerShape(12.dp))
                    .border(
                        width = if (isFocused) 3.dp else 0.dp,
                        color = if (isFocused) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        areControlsVisible = true
                        controlsVisibleKey = System.currentTimeMillis()
                        focusedControl = SlideshowFocus.PAUSE
                        isPaused = !isPaused
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "⏸",
                        fontSize = 24.sp,
                        color = if (isPaused) Color(0xFFD4AF37) else Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPaused) "PAUSED" else "PAUSE",
                        fontSize = 18.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
