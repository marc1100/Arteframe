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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FilterOption(
    val label: String,
    val query: String,
    val group: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    onStartSlideshow: () -> Unit
) {
    var clevelandEnabled by remember { mutableStateOf(settingsManager.clevelandEnabled) }
    var metEnabled by remember { mutableStateOf(settingsManager.metEnabled) }
    var chicagoEnabled by remember { mutableStateOf(settingsManager.chicagoEnabled) }
    var favoritesOnlyEnabled by remember { mutableStateOf(settingsManager.favoritesOnlyEnabled) }
    var intervalSeconds by remember { mutableIntStateOf(settingsManager.intervalSeconds) }
    var captionMode by remember { mutableStateOf(settingsManager.captionMode) }
    var kenBurnsEnabled by remember { mutableStateOf(settingsManager.kenBurnsEnabled) }
    var parallaxEnabled by remember { mutableStateOf(settingsManager.parallaxEnabled) }
    var currentFilterQuery by remember { mutableStateOf(settingsManager.filterQuery) }

    val favoritesCount = remember { settingsManager.getFavorites().size }

    val intervals = listOf(
        10 to "10 sec",
        15 to "15 sec",
        30 to "30 sec",
        60 to "1 min"
    )

    val captionModes = listOf(
        "AUTO_HIDE" to "Auto-hide after 5 sec",
        "ALWAYS" to "Show always",
        "OFF" to "Disabled"
    )

    val filterGroups = listOf(
        "All" to listOf(
            FilterOption("All Artworks", "", "All")
        ),
        "Styles & Movements" to listOf(
            FilterOption("Impressionism", "Impressionism", "Styles"),
            FilterOption("Post-Impressionism", "Post-Impressionism", "Styles"),
            FilterOption("Renaissance", "Renaissance", "Styles"),
            FilterOption("Baroque", "Baroque", "Styles"),
            FilterOption("Romanticism", "Romanticism", "Styles"),
            FilterOption("Realism", "Realism", "Styles"),
            FilterOption("Neoclassicism", "Neoclassicism", "Styles"),
            FilterOption("Modern Art", "Modern Art", "Styles")
        ),
        "Famous Artists" to listOf(
            FilterOption("Claude Monet", "Monet", "Artists"),
            FilterOption("Vincent van Gogh", "Van Gogh", "Artists"),
            FilterOption("Rembrandt", "Rembrandt", "Artists"),
            FilterOption("Auguste Renoir", "Renoir", "Artists"),
            FilterOption("Paul Cézanne", "Cezanne", "Artists"),
            FilterOption("Edgar Degas", "Degas", "Artists"),
            FilterOption("Paul Gauguin", "Gauguin", "Artists"),
            FilterOption("Henri Matisse", "Matisse", "Artists"),
            FilterOption("Johannes Vermeer", "Vermeer", "Artists"),
            FilterOption("Édouard Manet", "Manet", "Artists"),
            FilterOption("J.M.W. Turner", "Turner", "Artists")
        ),
        "Regions & Schools" to listOf(
            FilterOption("French Art", "French", "Regions"),
            FilterOption("Italian Art", "Italian", "Regions"),
            FilterOption("Dutch & Flemish", "Dutch", "Regions"),
            FilterOption("Japanese Art", "Japanese", "Regions"),
            FilterOption("American Art", "American", "Regions")
        ),
        "Eras & Periods" to listOf(
            FilterOption("15th-16th Century", "16th century", "Eras"),
            FilterOption("17th Century", "17th century", "Eras"),
            FilterOption("18th Century", "18th century", "Eras"),
            FilterOption("19th Century", "19th century", "Eras"),
            FilterOption("20th Century", "20th century", "Eras")
        ),
        "Genres & Subjects" to listOf(
            FilterOption("Portrait", "portrait", "Genres"),
            FilterOption("Landscape", "landscape", "Genres"),
            FilterOption("Still Life", "still life", "Genres"),
            FilterOption("Marine / Seascape", "marine", "Genres")
        )
    )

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

        // Section: Favorites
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
                favoritesOnlyEnabled = checked
                settingsManager.favoritesOnlyEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Section: Museums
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
                if (!checked && !metEnabled && !chicagoEnabled) return@SettingSwitchRow
                clevelandEnabled = checked
                settingsManager.clevelandEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "The Metropolitan Museum of Art (The Met)",
            subtitle = "Free CC0 collection from The Met, New York",
            checked = metEnabled,
            onCheckedChange = { checked ->
                if (!checked && !clevelandEnabled && !chicagoEnabled) return@SettingSwitchRow
                metEnabled = checked
                settingsManager.metEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "Art Institute of Chicago",
            subtitle = "Free CC0 collection from the Art Institute of Chicago",
            checked = chicagoEnabled,
            onCheckedChange = { checked ->
                if (!checked && !clevelandEnabled && !metEnabled) return@SettingSwitchRow
                chicagoEnabled = checked
                settingsManager.chicagoEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Section: Slide Interval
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
                        .clickable {
                            intervalSeconds = sec
                            settingsManager.intervalSeconds = sec
                        }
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

        Spacer(modifier = Modifier.height(24.dp))

        // Section: Art Themes & Filters
        Text(
            text = "Art Themes & Filters",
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
                            .clickable {
                                currentFilterQuery = option.query
                                settingsManager.filterCategory = option.group
                                settingsManager.filterQuery = option.query
                            }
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

        Spacer(modifier = Modifier.height(16.dp))

        // Section: Visual Effects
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
            onCheckedChange = { checked ->
                kenBurnsEnabled = checked
                settingsManager.kenBurnsEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "Subtle Parallax Pan",
            subtitle = "Gentle shifting movement across the canvas during display",
            checked = parallaxEnabled,
            onCheckedChange = { checked ->
                parallaxEnabled = checked
                settingsManager.parallaxEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Section: Artwork Info & Captions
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
                        .clickable {
                            captionMode = modeKey
                            settingsManager.captionMode = modeKey
                        }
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

        Spacer(modifier = Modifier.height(36.dp))

        // Button: Start Arteframe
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

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Arteframe v1.3.1 • © mark1100",
            color = Color(0xFF666666),
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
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
