# SONORA — Android music app

Android-only music discovery and preview player built with Kotlin and Jetpack Compose.

## Current MVP
- Native Android app (minSdk 24).
- Search via Apple's public iTunes Search API.
- Album artwork, artist and album metadata.
- Plays preview URLs supplied by the catalog (short previews, not full tracks).
- Local favorites and a compact now-playing bar.
- Official Spotify search handoff (playback remains in Spotify).
- Official YouTube Music search handoff (playback remains in YouTube Music).
- Dark interface with lime accents.

## Audio rights
The catalog API does not grant access to Spotify's protected audio catalogue or full-length streams. Sonora does not scrape Spotify, bypass DRM, or download copyrighted tracks. Full-track playback requires a provider/API and the appropriate licenses, account entitlements and playback terms.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35, then run the app configuration. GitHub Actions builds a debug APK on pushes and pull requests.

## Roadmap
- Persistent library and playlists (Room/DataStore).
- Android media session and background playback controls.
- Licensed full-track provider integrations; external-service handoffs do not grant SONORA access to protected audio streams.
- Offline downloads only for content whose provider explicitly permits storage.
