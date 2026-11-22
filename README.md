# 🖼️ Arteframe (v1.3.7)

**Arteframe** is an open-source Android TV and Android screensaver application that transforms your TV into a living digital art gallery. It displays high-resolution masterpieces of fine art from world-renowned open-access museum collections, complete with artwork details (artist, title, creation year, and museum).

All artworks are sourced directly from official museum open-access feeds under Creative Commons Zero (CC0) / Public Domain licenses. This ensures that every masterpiece displayed is 100% free to share, legally compliant, and delivered in stunning high-resolution straight from the world's greatest galleries.

---

## ✨ Key Features

- **Museum Open Access Collections**: Integrates free, high-quality CC0 artwork feeds from 8 world-famous institutions:
  - **Cleveland Museum of Art**
  - **The Metropolitan Museum of Art (The Met), New York**
  - **Art Institute of Chicago**
  - **The Louvre, Paris** (via Wikimedia Commons MediaWiki API)
  - **Musée d'Orsay, Paris** (via Wikimedia Commons MediaWiki API)
  - **Rijksmuseum, Amsterdam** (via Wikimedia Commons MediaWiki API)
  - **The National Gallery, London** (via Wikimedia Commons MediaWiki API)
  - **National Gallery of Art, Washington, D.C.** (via Wikimedia Commons MediaWiki API)
- **Custom Keyword Search & Scope Selector**: Type any keyword, artist, subject, or description (e.g. `"coffee"`, `"sunset"`, `"Venice"`). Features a 3-way Scope Selector (`🔍 All Fields`, `🖼️ Titles & Subjects Only`, `🎨 Artist Names Only`).
- **Academic Art Movements Catalog (50 Styles & Movements)**: Wide two-column master-detail selector for browsing and filtering 50 standard art movements categorized chronologically across 7 historical eras.
- **Famous Artists Catalog (75 CC0 Masters)**: Wide two-column master-detail selector for browsing and filtering 75 public domain master painters categorized by movement and era.
- **Automated GitHub Actions CI/CD**: Fully automated release compilation, testing, signing, and GitHub Release deployment via `.github/workflows/release.yml`.
- **In-Slideshow TV Remote Controls**:
  - **Pause / Resume**: Press `DPAD_DOWN` to focus bottom-right pause badge, `OK / ENTER` or media play-pause button to pause/resume.
  - **Manual Slide Navigation**: `DPAD_RIGHT` skips to the next artwork immediately; `DPAD_LEFT` navigates back through session artwork history.
- **Favorites Collection (Bookmarks)**:
  - Star icon in top-right corner (`DPAD_UP` to focus, `OK / ENTER` to add/remove yellow star `★`).
  - Dedicated **`"⭐ Play Favorites Only"`** mode in Settings to stream exclusively your saved favorite artworks.
- **Auto-Hide UI Overlays & Captions**:
  - Controls (Pause badge & Star icon) automatically fade out after 3 seconds of remote inactivity.
  - Captions automatically fade out after 5 seconds for clean full-screen viewing; configurable in Settings (`Auto-hide after 5 sec`, `Show always`, `Disabled`).
- **Polished Ken Burns Zoom Effect**: Independent per-slide animation lifecycle. Zoomed paintings fade out smoothly without scale resets during crossfade transitions.
- **Accent & Diacritic Normalization**: Seamlessly matches artist names containing accents, umlauts, hyphens, or punctuation (e.g. Albrecht Dürer, Cézanne, Velázquez, Jean-Léon Gérôme).
- **TV-Optimized Settings Menu**: D-pad remote navigation to customize active museums, intervals, filters, effects, and captions.
- **Android TV Screensaver (DreamService)**: Integrates natively into system screensaver settings with custom settings shortcut.
- **Android TV Leanback Launcher Support**: App icon appears natively on Android TV home screens.

---

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose & Material 3 (optimized for 10-foot TV UI)
- **Concurrency**: Kotlin Coroutines & Flow
- **Image Loading**: Coil (with custom OkHttpClient User-Agent interceptors for Wikimedia CDN)
- **CI/CD**: GitHub Actions (`.github/workflows/ci.yml` and `release.yml`)
- **Architecture**: Clean unidirectional state flow with local SharedPreferences persistence

---

## 🚀 Getting Started & Building

1. Clone the repository:
   ```bash
   git clone https://github.com/marc1100/Arteframe.git
   ```
2. Open the project in **Android Studio**.
3. Connect your Android TV / TV Box (e.g., via ADB over network).
4. Run or build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
