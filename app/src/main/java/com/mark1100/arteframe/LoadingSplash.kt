package com.mark1100.arteframe

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

val ART_LOADING_QUOTES = listOf(
    "🎨 Mixing the paints...",
    "✨ Polishing the picture frames...",
    "🖼 Setting up the easels...",
    "💡 Adjusting the spotlights...",
    "🏛 Waking up the museum curator...",
    "🖼️ Finding the perfect frame...",
    "🏛️ Unlocking the museum vaults...",
    "🕯️ Setting the mood for a masterpiece...",
    "🎭 Convincing Mona Lisa to pose...",
    "🎭 Trying to tell Monet from Manet..."
)

@Composable
fun LoadingSplash(
    modifier: Modifier = Modifier,
    statusMessage: String? = null
) {
    var quoteIndex by remember { mutableIntStateOf((ART_LOADING_QUOTES.indices).random()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2500)
            quoteIndex = (quoteIndex + 1) % ART_LOADING_QUOTES.size
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.splash_logo),
                contentDescription = "Arteframe Logo",
                modifier = Modifier.size(240.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .height(60.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                if (statusMessage != null && statusMessage.startsWith("Connection error")) {
                    Text(
                        text = statusMessage,
                        color = Color(0xFFE57373),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                } else {
                    AnimatedContent(
                        targetState = ART_LOADING_QUOTES[quoteIndex],
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "quoteAnimation"
                    ) { quote ->
                        Text(
                            text = quote,
                            color = Color(0xFFE0E0E0),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LoadingSplashPreview() {
    LoadingSplash()
}
