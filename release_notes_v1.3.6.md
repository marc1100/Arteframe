### 🏛️ What's New in Arteframe v1.3.6

- **New Museum Source (Rijksmuseum, Amsterdam)**: Integrated MediaWiki Action API for streaming high-resolution masterpieces directly from Amsterdam (`Category:Paintings_in_the_Rijksmuseum_Amsterdam`), bringing legendary works by Rembrandt, Vermeer, and Dutch Masters to your TV.
- **Robust Wikimedia Search Pagination**: Fixed search generator pagination by correctly handling `gsroffset` instead of `gcmcontinue`, completely eliminating artwork repetition during filtered slideshows.
- **Advanced HTML Title Sanitization**: Implemented recursive HTML tag and attribute fragment stripping (`<span class=`, `<a href=`) to ensure pristine, uncorrupted artwork captions on TV screens.

---
Full Changelog: https://github.com/marc1100/Arteframe/compare/v1.3.5...v1.3.6
