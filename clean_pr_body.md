## 🏛️ Summary of Changes

This Pull Request integrates two world-class national art galleries into **Arteframe** via the Wikimedia Commons MediaWiki Action API, expanding our active museum collection to **8 world-famous institutions**:

### 🆕 New Museum Sources Added:
1. **The National Gallery, London (UK)** (`NationalGalleryLondonSource`):
   - Category: `Category:Paintings_in_the_National_Gallery,_London`
   - Brings British and European masterpieces by *J.M.W. Turner, John Constable, Jan van Eyck, Vincent van Gogh, Leonardo da Vinci, Sandro Botticelli, Rembrandt, and Velázquez*.

2. **National Gallery of Art, Washington, D.C. (USA)** (`NationalGalleryWashingtonSource`):
   - Category: `Category:Paintings_in_the_National_Gallery_of_Art_(Washington,_D.C.)`
   - Brings CC0 Open Access masterpieces by *Leonardo da Vinci (Ginevra de' Benci), Johannes Vermeer, Vincent van Gogh, Raphael, Titian, Claude Monet, and Edgar Degas*.

### ⚙️ Settings & Persistence Updates:
- Updated `SettingsManager` and `AppSettings` to persist `nationalGalleryLondonEnabled` and `nationalGalleryWashingtonEnabled`.
- Updated `SettingsScreen` with dedicated `SettingSwitchRow` controls for both new museum sources.
- Incremented build version to **`Arteframe v1.3.6 (build 056) • © mark1100`**.
