# 🖼️ Arteframe

**Arteframe** is an open-source Android TV and Android screensaver application that transforms your TV into a living digital art gallery. It displays high-resolution masterpieces of fine art from world-renowned open-access museum collections, complete with artwork details (artist, title, creation year, and museum).

---

## ✨ Key Features

- **Museum Open Access Collections**: Integrates free, high-quality CC0 artwork feeds from:
  - **Cleveland Museum of Art**
  - **The Metropolitan Museum of Art (The Met), New York**
- **Seamless Interleaving**: Alternates paintings smoothly 1-by-1 across active museum sources.
- **TV-Optimized Settings Menu**: D-pad remote navigation to customize:
  - Active museum sources (enable/disable individually).
  - Slide interval (10s, 15s, 30s, 1 min).
  - Art themes and filters (impressionism, masters, regions, eras).
  - Caption visibility (show/hide artwork info overlay).
- **Android TV Screensaver (DreamService)**: Integrates natively into system screensaver settings with custom settings shortcut.
- **Android TV Leanback Launcher Support**: App icon appears natively on Android TV home screens.

---

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose & Material 3 (optimized for 10-foot TV UI)
- **Concurrency**: Kotlin Coroutines & Flow
- **Image Loading**: Coil (with asynchronous pre-caching)
- **Architecture**: Clean unidirectional state flow with local SharedPreferences persistence

---

## 🚀 Getting Started & Building

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR_USERNAME/Arteframe.git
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
