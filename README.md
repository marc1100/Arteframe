# Arteframe

[![Latest release](https://img.shields.io/github/v/release/marc1100/Arteframe)](https://github.com/marc1100/Arteframe/releases/latest)

## Overview

Arteframe is an Android TV and Android screensaver application that displays fine art paintings from public museum collections. It presents paintings in a fullscreen slideshow with details including title, artist name, creation year, and housing museum.

## Features

- **Museum Collections**: Stream paintings from 8 museum sources (Cleveland Museum of Art, The Metropolitan Museum of Art, Art Institute of Chicago, The Louvre, Musée d'Orsay, Rijksmuseum, The National Gallery London, National Gallery of Art Washington).
- **Custom Keyword Search & Scope Selector**: Search across collections by keyword (such as "coffee", "sunset", "Venice") with scope options for All Fields, Titles & Subjects Only, or Artist Names Only.
- **Styles & Movements Catalog**: Two-column master-detail selector for 50 art movements organized chronologically across 7 historical periods.
- **Master Artists Catalog**: Two-column master-detail selector for 75 master painters whose works are in the public domain.
- **TV Remote Controls**: D-pad navigation for manual slide skipping (Right), viewing previous slide history (Left), and toggling pause/resume (Down/Select or Media Play-Pause).
- **Favorites Collection**: Bookmark favorite artworks with a star icon (`DPAD_UP`) and stream saved favorites.
- **Caption & Overlay Auto-Hide**: Configurable auto-hide duration for captions (5 seconds, always visible, or disabled) and control overlays (3 seconds).
- **Ken Burns & Parallax Visual Effects**: Per-slide zoom and subtle panning animations with settings toggles.
- **Accent & Diacritic Normalization**: Normalizes accents and special characters in artist names during filtering.
- **In-App Update Check and Installer (Manual)**: Manual update checker in Settings that fetches release information from GitHub Releases, verifies SHA-256 checksums, and launches the system package installer.
- **Daily background update check (can be turned off) and a small update notice in the screensaver**.
- **Android TV Integration**: Runs as an Android TV `DreamService` screensaver and appears on the Leanback launcher.

## Updates

Arteframe includes a manual in-app update checker accessible via the **Settings** menu under the **Updates** section:
- **Manual Trigger**: The application checks for updates immediately when the user selects the "Check for updates" button.
- **Daily Background Check (optional)**: With the "Daily update check" toggle enabled (default ON), the application also checks for updates once a day in the background via WorkManager. This sends a single request to `api.github.com` and no personal data. The check can be turned off in Settings at any time. There are no notifications.
- **Screensaver Update Notice (optional)**: With the "Show update icon in screensaver" toggle enabled (default ON), the screensaver shows a small informational badge for a few seconds when a new version is available. The badge is purely informational: installation is always done manually from the Arteframe Settings menu. There are no notifications.
- **Release Fetching**: Checks `api.github.com/repos/marc1100/Arteframe/releases/latest` for published releases and release notes.
- **Checksum & Size Verification**: Before launching installation, downloaded APKs are verified against their SHA-256 checksum (`.sha256` asset) and file size. If a release lacks a published `.sha256` asset, automatic installation is disabled for security, and the release page URL is displayed instead.
- **System Confirmation**: The application never installs anything automatically without system confirmation. Launching the update opens the native Android system package installer dialog where the user confirms installation.
- **Permissions & Signature**: Updating requires allowing "Install unknown apps" permission for Arteframe in Android system settings. An update installs over an existing installation only if both APKs are signed with the same key (official release APKs from GitHub Releases).

## Image sources and licences

Arteframe fetches image files and metadata directly from two types of remote APIs:

### a) Museums' Own Open-Access APIs
- **Cleveland Museum of Art**: Fetched via the [Cleveland Museum of Art Open Access API](https://openaccess-api.clevelandart.org/). Images are published under [CC0 / Open Access](https://www.clevelandart.org/open-access).
- **The Metropolitan Museum of Art**: Fetched via [The Met Collection API](https://collectionapi.metmuseum.org/). Artworks marked as public domain are available under [The Met Open Access policy](https://www.metmuseum.org/about-the-met/policies-and-documents/open-access).
- **Art Institute of Chicago**: Fetched via the [Art Institute of Chicago API](https://api.artic.edu/). Artworks marked as public domain are available under [Art Institute of Chicago Open Access terms](https://www.artic.edu/open-access).

### b) Museums Accessed Through Wikimedia Commons MediaWiki API
- **The Louvre, Paris** (`Category:Paintings_in_the_Louvre`)
- **Musée d'Orsay, Paris** (`Category:Paintings_in_the_Mus%C3%A9e_d%27Orsay`)
- **Rijksmuseum, Amsterdam** (`Category:Paintings_in_the_Rijksmuseum_Amsterdam`)
- **The National Gallery, London** (`Category:Paintings_in_the_National_Gallery,_London`)
- **National Gallery of Art, Washington, D.C.** (`Category:Paintings_in_the_National_Gallery_of_Art_(Washington,_D.C.)`)

For these categories, Arteframe queries the MediaWiki Action API on Wikimedia Commons. Images are displayed directly from Wikimedia image servers (`upload.wikimedia.org`) and are not hosted or copied by Arteframe. Each painting is shown with its artist, title, year, and museum.

**File Filtering & Licensing Note**: The application filters Wikimedia Commons category files by image file extension (`.jpg`, `.jpeg`, `.png`, `.webp`) to exclude non-image documents (such as `.pdf` or `.svg`). The application does **not** filter Commons files by licence type in source code; licences on Wikimedia Commons are stated per file by Commons contributors.

*Arteframe is not affiliated with, or endorsed by, any of the museums listed.*

## Installation

1. Download the latest signed APK (`Arteframe_vX.Y.Z.apk`) from the [Releases page](https://github.com/marc1100/Arteframe/releases).
2. Install the APK on your Android TV device:
   - Allow "Install unknown apps" in system settings for your file manager app, or
   - Install via Android Debug Bridge (ADB):
     ```bash
     adb install Arteframe_vX.Y.Z.apk
     ```
3. To select Arteframe as your system screensaver, navigate to **Settings -> Device Preferences -> Screen saver** (menu names vary between devices) and select **Arteframe**.

**System Requirements**: Requires Android 8.0 (API level 26) or higher (`minSdk 26`).

*Update Note*: An update installs over an older version only if it is signed with the same key (APKs from this project's Releases).

## Privacy

Arteframe performs network requests solely to fetch artwork metadata and stream image files from museum APIs and Wikimedia Commons servers (`openaccess-api.clevelandart.org`, `collectionapi.metmuseum.org`, `api.artic.edu`, `commons.wikimedia.org`, `upload.wikimedia.org`, `images.metmuseum.org`, `www.artic.edu`).

In addition, when checking for updates (manually, or once a day if "Daily update check" is enabled in Settings), the application connects to GitHub servers (`api.github.com`, `github.com`, and the asset host GitHub redirects to, `objects.githubusercontent.com`). No personal data or user credentials are transmitted during these update requests.

All user settings, active filters, and favorited painting metadata are stored locally on the device via `SharedPreferences`.

There are no accounts, no analytics, and no advertising.

## Building from source

To build Arteframe from source:

1. Clone the repository:
   ```bash
   git clone https://github.com/marc1100/Arteframe.git
   ```
2. Ensure JDK 17 (Java Development Kit 17) is installed.
3. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```

*Note*: Release signing happens only in GitHub Actions.

## Release process

For maintainers releasing a new version:

1. Update `versionName` and `versionCode` in `app/build.gradle.kts` and commit to `master`.
2. Wait for the Continuous Integration (`ci.yml`) workflow to pass.
3. Create a tag `vX.Y.Z` exactly matching `versionName` (for example, `git tag v1.3.7 && git push origin v1.3.7`).
4. The release workflow (`release.yml`) runs unit tests, builds and signs the release APK using the keystore stored in GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`), verifies that it is not debug-signed, and publishes a GitHub Release.

## Known limitations

- An active internet connection is required to stream images on demand.
- The app depends on third-party museum APIs and Wikimedia Commons servers that may be unavailable or change.
- Metadata quality and language formatting from Wikimedia Commons vary by contributor.
- Initial image loading for a session may take a few seconds depending on network latency.

## Credits

- **Museums**:
  - [Cleveland Museum of Art](https://www.clevelandart.org/)
  - [The Metropolitan Museum of Art](https://www.metmuseum.org/)
  - [Art Institute of Chicago](https://www.artic.edu/)
  - [The Louvre, Paris](https://www.louvre.fr/)
  - [Musée d'Orsay, Paris](https://www.musee-orsay.fr/)
  - [Rijksmuseum, Amsterdam](https://www.rijksmuseum.nl/)
  - [The National Gallery, London](https://www.nationalgallery.org.uk/)
  - [National Gallery of Art, Washington, D.C.](https://www.nga.gov/)
- **Media & Infrastructure**:
  - [Wikimedia Commons](https://commons.wikimedia.org/)
- **Libraries & Frameworks**:
  - [Jetpack Compose & Material 3](https://developer.android.com/compose)
  - [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines)
  - [Coil](https://github.com/coil-kt/coil)
  - [OkHttp](https://square.github.io/okhttp/)

## License

No licence has been added yet; until one is published, all rights are reserved by the author. A licence will be added later.
