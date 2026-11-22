# Changelog

All notable changes to **Arteframe** will be documented in this file.

## [1.3.7] - 2026-11-22

### Added
- **Custom Keyword Search Form & Scope Selector**: Integrated a free text search input on the Settings screen allowing users to type any word, artist, or subject (e.g. `"coffee"`, `"sunset"`, `"Venice"`). Features a 3-way Scope Selector (`🔍 All Fields`, `🖼️ Titles & Subjects Only`, `🎨 Artist Names Only`).
- **UK & US National Galleries Integration**: Expanded the active museum network to 8 world-class institutions by integrating **The National Gallery, London** (`Category:Paintings_in_the_National_Gallery,_London`) and **National Gallery of Art, Washington, D.C.** (`Category:Paintings_in_the_National_Gallery_of_Art_(Washington,_D.C.)`).

## [1.3.6] - 2026-11-18

### Added
- **Rijksmuseum Museum Integration**: Integrated MediaWiki Action API for streaming high-resolution masterpieces directly from Amsterdam, adding **Rijksmuseum, Amsterdam** to the active museum sources (`Category:Paintings_in_the_Rijksmuseum_Amsterdam`).
- **Robust Wikimedia Search Pagination**: Fixed search generator pagination by correctly handling `gsroffset` instead of `gcmcontinue`, completely eliminating artwork repetition.
- **Advanced HTML Title Sanitization**: Implemented recursive HTML tag and attribute fragment stripping (`<span class=`, `<a href=`) to ensure pristine, uncorrupted artwork captions on TV screens.

## [1.3.5] - 2026-11-18

### Added
- **Academic Styles & Movements Catalog (50 Movements)**: Added a TV-optimized two-column master-detail dialog for choosing 50 academic art movements categorized chronologically across 7 historical eras.
- **Architectural Refactoring**:
  - Extracted queue loading, filtering, and pre-caching into `ArtworkRepository`.
  - Extracted UI components (`PaintingDisplayItem`, `ArtworkCaptionOverlay`, `FavoriteStarButton`, `PauseIndicatorButton`) into `SlideshowComponents`.
  - Extracted 75 master painters catalog into `ArtistCatalog` and `ArtistPickerDialog`.
  - Replaced `runBlocking` in MetSource with suspend `coroutineScope`.
  - Encapsulated explicit source pagination state (`SourcePaginationState`).
- **Automated GitHub Actions CI/CD**: Added `.github/workflows/ci.yml` and `.github/workflows/release.yml` with strict release signing verification (`apksigner`), tag matching, and automated GitHub release publishing.

## [1.3.4] - 2026-11-02

### Added
- **Wikimedia Commons Museum Integration**: Integrated MediaWiki Action API for streaming high-resolution masterpieces directly from world-famous museum collections, adding **The Louvre, Paris** and **Musée d'Orsay, Paris** to the active museum sources.
- **Ken Burns Animation Polish**: Refactored zoom & parallax animations to per-slide independent animators. Outgoing paintings now maintain their zoomed state smoothly during crossfade transitions without snapping back to 100%.
- **Live On-Screen Debug Log Box**: Added real-time status logging on the loading splash screen and Logcat (`Log.d("Arteframe")`) for instant feedback during network calls, filtering, and pre-caching.
- **Expanded Style Catalog**: Added *Art Nouveau (Modern)*, *Gothic & Northern Renaissance*, *Expressionism & Fauvism*, and *Abstract Art* to both filter menus and the two-column master artist catalog.
- **Global Network Interceptor Fix**: Configured a global OkHttpClient interceptor in Coil `ImageLoader` with custom `User-Agent` headers to ensure 100% reliable image downloads from Wikimedia CDN (`upload.wikimedia.org`).

## [1.3.3] - 2026-10-16

### Added
- **Famous Artists Catalog (75 CC0 Masters)**: Added a TV-optimized, wide two-column master-detail selection dialog for browsing and filtering 75 world-renowned painters categorized by era and movement.
- **Strict Public Domain (CC0) Verification**: Filtered the catalog to include master artists whose works are in the public domain (CC0 Open Access), avoiding copyright restrictions for 20th-century art.
- **Accent & Diacritic Normalization**: Added `normalizeArtistName()` to seamlessly match artist names containing umlauts, accents, hyphens, and diacritics (e.g., Albrecht Dürer, Cézanne, Velázquez, Jean-Léon Gérôme).
- **Sequential Search Pagination**: Implemented automatic page and skip advancement across Cleveland, Met, and Chicago museum sources to stream 100+ artworks per query without repetition or starvation.
- **Unified Styles & Movements**: Fully synchronized style categories between the main settings menu and the artist catalog dialog.

## [1.3.2] - 2026-10-15

### Added
- **Pause & Resume Controls**: Added TV D-pad controls for pausing and resuming slideshows (`DPAD_DOWN` to focus bottom-right pause badge, `DPAD_CENTER / ENTER` or `Media Play-Pause` to toggle).
- **Manual Slide Navigation**: Added D-pad Left (`DPAD_LEFT`) to view previous artwork history and D-pad Right (`DPAD_RIGHT`) to skip to the next artwork immediately.
- **Favorites Collection (Bookmarks)**: Star icon in top-right corner (`DPAD_UP` to focus, `OK / ENTER` to add/remove yellow star `★`). Persistent favorites storage in SharedPreferences and new `"⭐ Play Favorites Only"` mode in Settings.
- **Auto-Hide UI Overlays**: Controls (Pause badge & Star icon) automatically fade out after 3 seconds of remote inactivity.
- **Auto-Hide Captions**: Artwork captions automatically fade out after 5 seconds for full-screen clean viewing; configurable in Settings (`Auto-hide after 5 sec`, `Show always`, `Disabled`).

## [1.3.1] - 2026-10-11

### Added
- **Performance & Stability**: Optimized and verified the rock-solid 3-museum core (Cleveland, Met, Chicago) for flawless zero-error performance on Android TV boxes.

## [1.2.3] - 2026-10-11

### Added
- **Artistic Cold Startup Splash Screen**: System window background now displays the dark `#121212` background with the centered golden-framed Arteframe logo on cold app startup, eliminating white flashes completely.
- **Rotating Loading Quotes**: Added 10 witty art-themed loading quotes changing smoothly during slideshow startup.
- **Custom App Branding & Banner**: Custom AI-generated gold picture frame launcher icon and 16:9 widescreen TV banner.

## [1.2.1] - 2026-10-11

### Added
- **Art Filters**: Added new **Genres & Subjects** category for filtering artworks by *Portrait, Landscape, Still Life, and Marine / Seascape*.

## [1.2.0] - 2026-10-11

### Added
- **Art Themes & Filters**: Added categorization and search filters for Famous Artists (Monet, Van Gogh, Rembrandt, Degas, Matisse, Vermeer, etc.), Styles & Movements (Impressionism, Baroque, Renaissance, Realism, etc.), Regions, and Eras.
- **Visual Effects**: 
  - **Ken Burns Zoom Effect**: Smooth slow zoom-in animation on artworks during slideshow.
  - **Subtle Parallax Pan**: Gentle shifting movement across the canvas.
  - Toggle switches in the Settings screen to independently enable/disable visual effects.
- **Museum Sources**: Integrated 3 reliable, keyless, open CC0 museum feeds:
  - Cleveland Museum of Art
  - The Metropolitan Museum of Art (The Met)
  - Art Institute of Chicago
- **Android TV Integration**: 
  - Leanback Launcher icon support.
  - Native DreamService screensaver integration with direct settings shortcut (`settingsActivity`).
- **Git Repository Hygiene**: Fully ignored `.idea/` folder in `.gitignore` to prevent branch-switching conflicts permanently.

## [1.0.0] - 2026-10-11

### Added
- Initial release of **Arteframe** (formerly Picapp).
- Fullscreen slideshow with smooth crossfade transitions.
- TV-optimized Settings menu with D-pad navigation.
- Persistent preferences via SharedPreferences.
