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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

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
    var louvreEnabled by remember { mutableStateOf(settingsManager.louvreEnabled) }
    var orsayEnabled by remember { mutableStateOf(settingsManager.orsayEnabled) }
    var favoritesOnlyEnabled by remember { mutableStateOf(settingsManager.favoritesOnlyEnabled) }
    var intervalSeconds by remember { mutableIntStateOf(settingsManager.intervalSeconds) }
    var captionMode by remember { mutableStateOf(settingsManager.captionMode) }
    var kenBurnsEnabled by remember { mutableStateOf(settingsManager.kenBurnsEnabled) }
    var parallaxEnabled by remember { mutableStateOf(settingsManager.parallaxEnabled) }
    var currentFilterQuery by remember { mutableStateOf(settingsManager.filterQuery) }
    var showArtistDialog by remember { mutableStateOf(false) }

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

    val artistCatalogGroups = listOf(
        "Impressionism & Post-Impressionism" to listOf(
            FilterOption("Claude Monet", "Claude Monet", "Artists"),
            FilterOption("Vincent van Gogh", "Vincent van Gogh", "Artists"),
            FilterOption("Pierre-Auguste Renoir", "Pierre-Auguste Renoir", "Artists"),
            FilterOption("Paul Cézanne", "Paul Cézanne", "Artists"),
            FilterOption("Edgar Degas", "Edgar Degas", "Artists"),
            FilterOption("Paul Gauguin", "Paul Gauguin", "Artists"),
            FilterOption("Georges Seurat", "Georges Seurat", "Artists"),
            FilterOption("Camille Pissarro", "Camille Pissarro", "Artists"),
            FilterOption("Henri de Toulouse-Lautrec", "Henri de Toulouse-Lautrec", "Artists"),
            FilterOption("Mary Cassatt", "Mary Cassatt", "Artists"),
            FilterOption("Édouard Manet", "Édouard Manet", "Artists"),
            FilterOption("Paul Signac", "Paul Signac", "Artists"),
            FilterOption("Gustave Caillebotte", "Gustave Caillebotte", "Artists"),
            FilterOption("Odilon Redon", "Odilon Redon", "Artists"),
            FilterOption("Berthe Morisot", "Berthe Morisot", "Artists"),
            FilterOption("Alfred Sisley", "Alfred Sisley", "Artists")
        ),
        "Renaissance & Mannerism" to listOf(
            FilterOption("Leonardo da Vinci", "Leonardo da Vinci", "Artists"),
            FilterOption("Michelangelo", "Michelangelo", "Artists"),
            FilterOption("Raphael", "Raphael", "Artists"),
            FilterOption("Sandro Botticelli", "Sandro Botticelli", "Artists"),
            FilterOption("Titian", "Titian", "Artists"),
            FilterOption("Caravaggio", "Caravaggio", "Artists"),
            FilterOption("Albrecht Dürer", "Albrecht Dürer", "Artists"),
            FilterOption("El Greco", "El Greco", "Artists"),
            FilterOption("Hieronymus Bosch", "Hieronymus Bosch", "Artists"),
            FilterOption("Pieter Bruegel", "Pieter Bruegel", "Artists"),
            FilterOption("Hans Holbein", "Hans Holbein", "Artists"),
            FilterOption("Lucas Cranach", "Lucas Cranach", "Artists"),
            FilterOption("Giovanni Bellini", "Giovanni Bellini", "Artists"),
            FilterOption("Paolo Veronese", "Paolo Veronese", "Artists"),
            FilterOption("Tintoretto", "Tintoretto", "Artists")
        ),
        "Baroque & Rococo" to listOf(
            FilterOption("Rembrandt", "Rembrandt", "Artists"),
            FilterOption("Johannes Vermeer", "Johannes Vermeer", "Artists"),
            FilterOption("Peter Paul Rubens", "Peter Paul Rubens", "Artists"),
            FilterOption("Diego Velázquez", "Diego Velázquez", "Artists"),
            FilterOption("Artemisia Gentileschi", "Artemisia Gentileschi", "Artists"),
            FilterOption("Canaletto", "Canaletto", "Artists"),
            FilterOption("Jean-Honoré Fragonard", "Jean-Honoré Fragonard", "Artists"),
            FilterOption("François Boucher", "François Boucher", "Artists"),
            FilterOption("Antoine Watteau", "Antoine Watteau", "Artists"),
            FilterOption("Bartolomé Esteban Murillo", "Bartolomé Esteban Murillo", "Artists"),
            FilterOption("Frans Hals", "Frans Hals", "Artists"),
            FilterOption("Nicolas Poussin", "Nicolas Poussin", "Artists"),
            FilterOption("Claude Lorrain", "Claude Lorrain", "Artists"),
            FilterOption("Giovanni Battista Tiepolo", "Giovanni Battista Tiepolo", "Artists"),
            FilterOption("Thomas Gainsborough", "Thomas Gainsborough", "Artists")
        ),
        "Romanticism, Realism & Neoclassicism" to listOf(
            FilterOption("J.M.W. Turner", "J.M.W. Turner", "Artists"),
            FilterOption("Eugène Delacroix", "Eugène Delacroix", "Artists"),
            FilterOption("Caspar David Friedrich", "Caspar David Friedrich", "Artists"),
            FilterOption("Francisco Goya", "Francisco Goya", "Artists"),
            FilterOption("Gustave Courbet", "Gustave Courbet", "Artists"),
            FilterOption("Jean-François Millet", "Jean-François Millet", "Artists"),
            FilterOption("Jean-Baptiste-Camille Corot", "Jean-Baptiste-Camille Corot", "Artists"),
            FilterOption("Jacques-Louis David", "Jacques-Louis David", "Artists"),
            FilterOption("Jean-Auguste-Dominique Ingres", "Jean-Auguste-Dominique Ingres", "Artists"),
            FilterOption("Ivan Aivazovsky", "Ivan Aivazovsky", "Artists"),
            FilterOption("Ilya Repin", "Ilya Repin", "Artists"),
            FilterOption("John Constable", "John Constable", "Artists"),
            FilterOption("William Blake", "William Blake", "Artists"),
            FilterOption("Théodore Géricault", "Théodore Géricault", "Artists"),
            FilterOption("John Everett Millais", "John Everett Millais", "Artists")
        ),
        "Symbolism & Aestheticism" to listOf(
            FilterOption("Odilon Redon", "Odilon Redon", "Artists"),
            FilterOption("Gustave Moreau", "Gustave Moreau", "Artists"),
            FilterOption("Pierre Puvis de Chavannes", "Pierre Puvis de Chavannes", "Artists"),
            FilterOption("James McNeill Whistler", "James McNeill Whistler", "Artists"),
            FilterOption("Arnold Böcklin", "Arnold Böcklin", "Artists")
        ),
        "Academic Art & Neoclassicism" to listOf(
            FilterOption("Jacques-Louis David", "Jacques-Louis David", "Artists"),
            FilterOption("Jean-Auguste-Dominique Ingres", "Jean-Auguste-Dominique Ingres", "Artists"),
            FilterOption("William-Adolphe Bouguereau", "William-Adolphe Bouguereau", "Artists"),
            FilterOption("Jean-Léon Gérôme", "Jean-Léon Gérôme", "Artists"),
            FilterOption("Lawrence Alma-Tadema", "Lawrence Alma-Tadema", "Artists")
        ),
        "Early Modern & Symbolism" to listOf(
            FilterOption("Gustav Klimt", "Gustav Klimt", "Artists"),
            FilterOption("Egon Schiele", "Egon Schiele", "Artists"),
            FilterOption("Edvard Munch", "Edvard Munch", "Artists"),
            FilterOption("Amedeo Modigliani", "Amedeo Modigliani", "Artists"),
            FilterOption("Henri Rousseau", "Henri Rousseau", "Artists"),
            FilterOption("John Singer Sargent", "John Singer Sargent", "Artists"),
            FilterOption("Winslow Homer", "Winslow Homer", "Artists")
        ),
        "Abstract Art" to listOf(
            FilterOption("Wassily Kandinsky", "Wassily Kandinsky", "Artists"),
            FilterOption("Piet Mondrian", "Piet Mondrian", "Artists"),
            FilterOption("Kazimir Malevich", "Kazimir Malevich", "Artists"),
            FilterOption("Hilma af Klint", "Hilma af Klint", "Artists"),
            FilterOption("Robert Delaunay", "Robert Delaunay", "Artists"),
            FilterOption("Arthur Dove", "Arthur Dove", "Artists")
        ),
        "Art Nouveau (Modern)" to listOf(
            FilterOption("Alphonse Mucha", "Alphonse Mucha", "Artists"),
            FilterOption("Gustav Klimt", "Gustav Klimt", "Artists"),
            FilterOption("Egon Schiele", "Egon Schiele", "Artists"),
            FilterOption("Aubrey Beardsley", "Aubrey Beardsley", "Artists"),
            FilterOption("Théophile Steinlen", "Théophile Steinlen", "Artists")
        ),
        "Gothic & Northern Renaissance" to listOf(
            FilterOption("Jan van Eyck", "Jan van Eyck", "Artists"),
            FilterOption("Giotto", "Giotto", "Artists"),
            FilterOption("Fra Angelico", "Fra Angelico", "Artists"),
            FilterOption("Rogier van der Weyden", "Rogier van der Weyden", "Artists"),
            FilterOption("Hieronymus Bosch", "Hieronymus Bosch", "Artists")
        ),
        "Expressionism & Fauvism" to listOf(
            FilterOption("Edvard Munch", "Edvard Munch", "Artists"),
            FilterOption("Franz Marc", "Franz Marc", "Artists"),
            FilterOption("August Macke", "August Macke", "Artists"),
            FilterOption("Paula Modersohn-Becker", "Paula Modersohn-Becker", "Artists")
        ),
        "Japanese & Asian Fine Art" to listOf(
            FilterOption("Katsushika Hokusai", "Katsushika Hokusai", "Artists"),
            FilterOption("Utagawa Hiroshige", "Utagawa Hiroshige", "Artists"),
            FilterOption("Kitagawa Utamaro", "Kitagawa Utamaro", "Artists"),
            FilterOption("Kawase Hasui", "Kawase Hasui", "Artists"),
            FilterOption("Tawaraya Sōtatsu", "Tawaraya Sōtatsu", "Artists"),
            FilterOption("Ogata Kōrin", "Ogata Kōrin", "Artists")
        )
    )

    val styleMovementsNames = listOf(
        "Impressionism & Post-Impressionism",
        "Renaissance & Mannerism",
        "Baroque & Rococo",
        "Romanticism, Realism & Neoclassicism",
        "Symbolism & Aestheticism",
        "Academic Art & Neoclassicism",
        "Early Modern & Symbolism",
        "Abstract Art",
        "Art Nouveau (Modern)",
        "Gothic & Northern Renaissance",
        "Expressionism & Fauvism"
    )

    val filterGroups = listOf(
        "All" to listOf(
            FilterOption("All Artworks", "", "All")
        ),
        "Styles & Movements" to artistCatalogGroups
            .filter { styleMovementsNames.contains(it.first) }
            .map { (groupName, _) ->
                FilterOption(groupName, groupName, "Styles")
            },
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
                if (!checked && !metEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled) return@SettingSwitchRow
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
                if (!checked && !clevelandEnabled && !chicagoEnabled && !louvreEnabled && !orsayEnabled) return@SettingSwitchRow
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
                if (!checked && !clevelandEnabled && !metEnabled && !louvreEnabled && !orsayEnabled) return@SettingSwitchRow
                chicagoEnabled = checked
                settingsManager.chicagoEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "The Louvre, Paris",
            subtitle = "World-renowned masterpieces from The Louvre, Paris (Wikimedia Commons)",
            checked = louvreEnabled,
            onCheckedChange = { checked ->
                if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !orsayEnabled) return@SettingSwitchRow
                louvreEnabled = checked
                settingsManager.louvreEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "Musée d'Orsay, Paris",
            subtitle = "World's finest Impressionist masterpieces from Musée d'Orsay, Paris (Wikimedia Commons)",
            checked = orsayEnabled,
            onCheckedChange = { checked ->
                if (!checked && !clevelandEnabled && !metEnabled && !chicagoEnabled && !louvreEnabled) return@SettingSwitchRow
                orsayEnabled = checked
                settingsManager.orsayEnabled = checked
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

        // Section: Famous Artists Catalog (Two-Column Master-Detail Selector)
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
                .clickable {
                    showArtistDialog = true
                }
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

        // Two-Column Master-Detail Artist Selection Dialog
        if (showArtistDialog) {
            var selectedCategoryIndex by remember { mutableIntStateOf(0) }
            val categories = listOf("All") + artistCatalogGroups.map { it.first }

            val rightColumnArtists = remember(selectedCategoryIndex) {
                if (selectedCategoryIndex == 0) {
                    artistCatalogGroups.flatMap { it.second }.distinctBy { it.query }.sortedBy { it.label }
                } else {
                    artistCatalogGroups[selectedCategoryIndex - 1].second
                }
            }

            Dialog(
                onDismissRequest = { showArtistDialog = false },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false
                )
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(750.dp)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        Text(
                            text = "Famous Artists Catalog",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Note: Only master artists whose artworks are in the public domain (CC0 Open Access) are available.",
                            color = Color(0xFFAAAAAA),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(36.dp)
                        ) {
                            // Left Column: Categories / Styles
                            Column(
                                modifier = Modifier
                                    .weight(0.42f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Styles & Movements",
                                    color = Color(0xFFD4AF37),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                categories.forEachIndexed { index, catName ->
                                    val isSelectedCategory = selectedCategoryIndex == index
                                    var isCatFocused by remember { mutableStateOf(false) }

                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelectedCategory) Color(0xFF1565C0) else Color(0xFF2A2A2A)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onFocusChanged { isCatFocused = it.isFocused }
                                            .border(
                                                width = if (isCatFocused) 3.dp else 0.dp,
                                                color = if (isCatFocused) Color.White else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                selectedCategoryIndex = index
                                            }
                                    ) {
                                        Text(
                                            text = catName,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = if (isSelectedCategory) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }

                            // Right Column: Artists
                            Column(
                                modifier = Modifier
                                    .weight(0.58f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (selectedCategoryIndex == 0) "All Artists (A-Z)" else categories[selectedCategoryIndex],
                                    color = Color(0xFFD4AF37),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                rightColumnArtists.forEach { option ->
                                    val isSelectedArtist = currentFilterQuery == option.query
                                    var isArtistFocused by remember { mutableStateOf(false) }

                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelectedArtist) Color(0xFF1565C0) else Color(0xFF2A2A2A)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onFocusChanged { isArtistFocused = it.isFocused }
                                            .border(
                                                width = if (isArtistFocused) 3.dp else 0.dp,
                                                color = if (isArtistFocused) Color.White else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                currentFilterQuery = option.query
                                                settingsManager.filterCategory = option.group
                                                settingsManager.filterQuery = option.query
                                                showArtistDialog = false
                                            }
                                    ) {
                                        Text(
                                            text = option.label,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = if (isSelectedArtist) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = { showArtistDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Close", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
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
            text = "Arteframe v1.3.4 (build 043) • © mark1100",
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
