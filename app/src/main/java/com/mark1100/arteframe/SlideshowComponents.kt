package com.mark1100.arteframe

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * Renders an individual painting with per-item Ken Burns zoom and parallax pan animatables.
 */
@Composable
fun PaintingDisplayItem(
    painting: Painting,
    settings: AppSettings,
    isPaused: Boolean
) {
    val itemScale = remember(painting) { Animatable(1.0f) }
    val itemOffsetX = remember(painting) { Animatable(0f) }

    LaunchedEffect(painting, settings.kenBurnsEnabled, settings.parallaxEnabled, isPaused) {
        if (!isPaused) {
            if (settings.kenBurnsEnabled) {
                itemScale.animateTo(
                    targetValue = 1.15f,
                    animationSpec = tween(
                        durationMillis = (settings.intervalSeconds * 1000) + 2000,
                        easing = LinearEasing
                    )
                )
            }
            if (settings.parallaxEnabled) {
                itemOffsetX.animateTo(
                    targetValue = 25f,
                    animationSpec = tween(
                        durationMillis = (settings.intervalSeconds * 1000) + 2000,
                        easing = LinearEasing
                    )
                )
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AsyncImage(
            model = painting.imageUrl,
            contentDescription = painting.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = itemScale.value,
                    scaleY = itemScale.value,
                    translationX = itemOffsetX.value,
                    translationY = 0f
                )
        )
    }
}

/**
 * Renders the artwork caption overlay (title, artist, date, museum).
 */
@Composable
fun ArtworkCaptionOverlay(
    painting: Painting,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(400)),
        exit = fadeOut(tween(400)),
        modifier = modifier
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
                text = painting.title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${painting.artist}, ${painting.date}",
                color = Color(0xFFDDDDDD),
                fontSize = 20.sp
            )
            Text(
                text = painting.museum,
                color = Color(0xFF999999),
                fontSize = 16.sp
            )
        }
    }
}

/**
 * Constants for the DreamService update badge (burn-in protection & timing).
 */
object UpdateBadgePolicy {
    const val AUTO_HIDE_SECONDS: Long = 8
    const val FADE_MILLIS: Int = 400

    /** Show the badge on every slide by default; change to 3 to show it on every 3rd slide. */
    const val SHOW_EVERY_N_SLIDES: Int = 1
}

/**
 * Informational update badge for the DreamService screensaver ONLY.
 * Small translucent arrow-in-circle in the top-right corner with a two-line hint.
 * Non-focusable and non-clickable: the screensaver closes on any remote button.
 * Fades in with the caption and auto-hides after UpdateBadgePolicy.AUTO_HIDE_SECONDS.
 */
@Composable
fun UpdateAvailableBadge(
    visible: Boolean,
    newVersion: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(UpdateBadgePolicy.FADE_MILLIS)),
        exit = fadeOut(tween(UpdateBadgePolicy.FADE_MILLIS)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(top = 24.dp, end = 36.dp)
                .background(Color(0x99121212), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xCC1565C0), RoundedCornerShape(50))
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⬇",
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Update $newVersion available",
                    fontSize = 15.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Open Arteframe > Settings > Updates",
                    fontSize = 12.sp,
                    color = Color(0xFFCCCCCC)
                )
            }
        }
    }
}

/**
 * Top-right corner Favorites star icon button with focus highlight.
 */
@Composable
fun FavoriteStarButton(
    visible: Boolean,
    isFavorite: Boolean,
    isFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300)),
        exit = fadeOut(tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .padding(top = 36.dp, end = 48.dp)
                .background(Color(0x99121212), RoundedCornerShape(16.dp))
                .border(
                    width = if (isFocused) 3.dp else 0.dp,
                    color = if (isFocused) Color.White else Color.Transparent,
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isFavorite) "★" else "☆",
                fontSize = 36.sp,
                color = if (isFavorite) Color(0xFFFFD700) else Color(0xAAFFFFFF)
            )
        }
    }
}

/**
 * Bottom-right corner Pause control badge with focus highlight.
 */
@Composable
fun PauseIndicatorButton(
    visible: Boolean,
    isPaused: Boolean,
    isFocused: Boolean,
    isCaptionVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300)),
        exit = fadeOut(tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .padding(end = 48.dp, bottom = if (isCaptionVisible) 130.dp else 48.dp)
                .background(Color(0xDD121212), RoundedCornerShape(12.dp))
                .border(
                    width = if (isFocused) 3.dp else 0.dp,
                    color = if (isFocused) Color.White else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { onClick() }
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
