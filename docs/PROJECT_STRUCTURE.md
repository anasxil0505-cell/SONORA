# SONORA — Project Structure

SONORA is an Android-only music discovery and preview player built with Kotlin, Jetpack Compose, and Gradle Kotlin DSL.

## Current source layout

```text
SONORA/
├── .github/workflows/
│   └── android.yml                 # Android debug build on push / pull request
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/sonora/music/
│           ├── MainActivity.kt     # Activity + Compose app shell/screens
│           ├── data/
│           │   ├── FavoritesStore.kt
│           │   └── MusicSearchRepository.kt
│           ├── model/
│           │   └── Track.kt
│           └── player/
│               └── PreviewPlayer.kt
├── docs/
│   ├── ARCHITECTURE.md
│   ├── PERFORMANCE.md
│   └── PROJECT_STRUCTURE.md
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── .editorconfig
├── .gitignore
└── README.md
```

## Package responsibilities

| Package | Responsibility |
| --- | --- |
| `com.sonora.music` | Android entry point and Compose application UI |
| `com.sonora.music.data` | iTunes catalog search and local favorites persistence |
| `com.sonora.music.model` | UI-independent track data model |
| `com.sonora.music.player` | Preview playback lifecycle and observable player state |

## Organization rules

- Keep the manifest activity name aligned with the `MainActivity` package.
- Keep HTTP, JSON parsing, and persistence out of composable functions.
- Keep playback lifecycle management in the player package.
- Keep shared data models independent of Android UI classes.
- Use descriptive, focused Kotlin files; avoid adding unrelated features to `MainActivity.kt`.
- Never commit SDK paths, signing credentials, generated build output, or secrets.
- Update this map whenever source files or package responsibilities move.
- Run `gradle assembleDebug` (or the Android Studio Gradle task) after Kotlin package moves.

## Current product scope

The catalog uses Apple's public iTunes Search API and plays provider-supplied preview clips where available. It does not provide Spotify's protected catalog, full-length streams, or unrestricted offline downloads.
