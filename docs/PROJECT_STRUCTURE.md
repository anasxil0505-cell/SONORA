# SONORA — Project Structure

SONORA is a native Android music-preview application built with Kotlin, Jetpack Compose, and Gradle Kotlin DSL.

## Current repository layout

```text
SONORA/
├── .github/
│   └── workflows/
│       └── android.yml       # CI build workflow
├── app/
│   ├── build.gradle.kts      # Android app dependencies and build config
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/sonora/music/
│           └── MainActivity.kt # Current UI, preview player integration, catalog lookup
├── docs/
│   └── PROJECT_STRUCTURE.md
├── build.gradle.kts          # Root Gradle plugins
├── gradle.properties
├── settings.gradle.kts
├── .gitignore
└── README.md
```

## Recommended Kotlin package layout as the app grows

Keep the existing `com.sonora.music` application namespace and split responsibilities into focused packages in small, build-verified changes:

```text
com.sonora.music/
├── MainActivity.kt            # Activity entry point only
├── data/
│   ├── MusicCatalog.kt        # iTunes catalog HTTP/API implementation
│   └── MusicRepository.kt     # Catalog abstraction and data mapping
├── model/
│   └── Track.kt               # Track model
├── player/
│   └── PreviewPlayer.kt       # Preview playback lifecycle
└── ui/
    ├── SonoraApp.kt           # Compose app shell and navigation
    ├── components/            # Reusable track rows and player controls
    ├── screens/               # Home, Search, and Library screens
    └── theme/                 # Colors, typography, and shapes
```

## Organization rules

- Keep Android framework entry points in the root application package unless the manifest is updated in the same change.
- Keep network and JSON parsing out of composable UI functions.
- Keep playback lifecycle management out of screen composables.
- Put reusable Compose widgets in `ui/components` and full pages in `ui/screens`.
- Keep models free of Android UI dependencies.
- Do not commit local SDK paths, signing credentials, generated build output, or secrets.
- Make one focused refactor at a time and run `./gradlew :app:assembleDebug` after each move.

## Current scope

The catalog currently provides third-party preview clips where available. This layout does not imply access to full commercial music streams or offline rights.
