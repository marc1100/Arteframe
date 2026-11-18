package com.mark1100.arteframe

/**
 * Filter option model.
 */
data class FilterOption(
    val label: String,
    val query: String,
    val group: String
)

/**
 * Academic Art Movements & Styles Catalog (Standard European & World Art History) categorized chronologically.
 */
val styleCatalogGroups: List<Pair<String, List<FilterOption>>> = listOf(
    "I. Medieval Art" to listOf(
        FilterOption("Early Christian Art", "Early Christian", "Styles"),
        FilterOption("Byzantine Art", "Byzantine", "Styles"),
        FilterOption("Romanesque Art", "Romanesque", "Styles"),
        FilterOption("Gothic Art", "Gothic", "Styles"),
        FilterOption("International Gothic", "International Gothic", "Styles")
    ),
    "II. Renaissance" to listOf(
        FilterOption("Early Renaissance", "Early Renaissance", "Styles"),
        FilterOption("High Renaissance", "High Renaissance", "Styles"),
        FilterOption("Northern Renaissance", "Northern Renaissance", "Styles"),
        FilterOption("Late Renaissance", "Late Renaissance", "Styles"),
        FilterOption("Mannerism", "Mannerism", "Styles")
    ),
    "III. Baroque Period" to listOf(
        FilterOption("Baroque", "Baroque", "Styles"),
        FilterOption("Dutch Golden Age", "Dutch Golden Age", "Styles"),
        FilterOption("Flemish Baroque", "Flemish Baroque", "Styles"),
        FilterOption("Rococo", "Rococo", "Styles")
    ),
    "IV. 18th–19th Century" to listOf(
        FilterOption("Neoclassicism", "Neoclassicism", "Styles"),
        FilterOption("Romanticism", "Romanticism", "Styles"),
        FilterOption("Realism", "Realism", "Styles"),
        FilterOption("Naturalism", "Naturalism", "Styles"),
        FilterOption("Academic Art", "Academic Art", "Styles"),
        FilterOption("Barbizon School", "Barbizon School", "Styles"),
        FilterOption("Pre-Raphaelite Brotherhood", "Pre-Raphaelite", "Styles"),
        FilterOption("Orientalism", "Orientalism", "Styles"),
        FilterOption("Hudson River School", "Hudson River School", "Styles")
    ),
    "V. Late 19th Century" to listOf(
        FilterOption("Impressionism", "Impressionism", "Styles"),
        FilterOption("Post-Impressionism", "Post-Impressionism", "Styles"),
        FilterOption("Pointillism", "Pointillism", "Styles"),
        FilterOption("Symbolism", "Symbolism", "Styles"),
        FilterOption("Aestheticism", "Aestheticism", "Styles"),
        FilterOption("Art Nouveau", "Art Nouveau", "Styles"),
        FilterOption("Les Nabis", "Nabis", "Styles")
    ),
    "VI. Modern Art" to listOf(
        FilterOption("Fauvism", "Fauvism", "Styles"),
        FilterOption("Expressionism", "Expressionism", "Styles"),
        FilterOption("Die Brücke", "Die Brücke", "Styles"),
        FilterOption("Der Blaue Reiter", "Der Blaue Reiter", "Styles"),
        FilterOption("Cubism", "Cubism", "Styles"),
        FilterOption("Futurism", "Futurism", "Styles"),
        FilterOption("Dada", "Dada", "Styles"),
        FilterOption("Surrealism", "Surrealism", "Styles"),
        FilterOption("Constructivism", "Constructivism", "Styles"),
        FilterOption("Suprematism", "Suprematism", "Styles"),
        FilterOption("De Stijl", "De Stijl", "Styles"),
        FilterOption("Abstract Art", "Abstract Art", "Styles")
    ),
    "VII. Post-War & Regional" to listOf(
        FilterOption("Abstract Expressionism", "Abstract Expressionism", "Styles"),
        FilterOption("Colour Field Painting", "Colour Field", "Styles"),
        FilterOption("Informalism", "Informalism", "Styles"),
        FilterOption("Pop Art", "Pop Art", "Styles"),
        FilterOption("Op Art", "Op Art", "Styles"),
        FilterOption("Minimalism", "Minimalism", "Styles"),
        FilterOption("Photorealism", "Photorealism", "Styles"),
        FilterOption("Japanese Ukiyo-e", "Ukiyo-e", "Styles"),
        FilterOption("Nihonga & Asian Art", "Nihonga", "Styles")
    )
)

/**
 * Famous World Artists Catalog (Public Domain CC0 Masters) categorized by style and movement.
 */
val artistCatalogGroups: List<Pair<String, List<FilterOption>>> = listOf(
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

val filterGroups: List<Pair<String, List<FilterOption>>> = listOf(
    "All" to listOf(
        FilterOption("All Artworks", "", "All")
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
