package com.mark1100.arteframe

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
                        Slideshow(settings = settingsManager.getSettings())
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
fun Slideshow(settings: AppSettings = AppSettings()) {
    val context = LocalContext.current
    var current by remember { mutableStateOf<Painting?>(null) }
    var message by remember { mutableStateOf("Loading...") }

    // Ken Burns effect & Subtle Parallax Pan
    val scale = remember { Animatable(1f) }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(current, settings.kenBurnsEnabled, settings.parallaxEnabled) {
        if (current != null) {
            if (settings.kenBurnsEnabled) {
                scale.snapTo(1f)
                scale.animateTo(
                    targetValue = 1.12f,
                    animationSpec = tween(
                        durationMillis = (settings.intervalSeconds * 1000).coerceAtLeast(5000),
                        easing = LinearEasing
                    )
                )
            } else {
                scale.snapTo(1f)
            }

            if (settings.parallaxEnabled) {
                offsetX.snapTo(0f)
                offsetY.snapTo(0f)
                offsetX.animateTo(
                    targetValue = 25f,
                    animationSpec = tween(
                        durationMillis = (settings.intervalSeconds * 1000).coerceAtLeast(5000),
                        easing = LinearEasing
                    )
                )
            } else {
                offsetX.snapTo(0f)
                offsetY.snapTo(0f)
            }
        }
    }

    LaunchedEffect(settings) {
        val sources = getEnabledSources(settings).ifEmpty { allSources }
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
                        val batch = source.loadBatch(settings.filterQuery).filter { seen.add(it.imageUrl) }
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
                    if (current == null) message = "Connection error, retrying...\n${lastError?.message ?: ""}"
                    delay(10_000)
                    continue
                }
            }

            if (queue.isEmpty()) {
                delay(2_000)
                continue
            }

            // 2. Pre-cache next image before showing it to ensure smooth transition
            val next = queue.removeFirst()
            val result = context.imageLoader.execute(
                ImageRequest.Builder(context).data(next.imageUrl).build()
            )
            if (result is ErrorResult) continue   // Image failed to load, pick next

            // 3. Display and delay for configured interval
            current = next
            delay(settings.intervalSeconds * 1000L)
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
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
                    if (settings.showCaptions) {
                        Column(
                            Modifier
                                .align(Alignment.BottomStart)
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
    }
}
