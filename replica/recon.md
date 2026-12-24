# SONORA — Replica Recon (Spotify-inspired Android music app)

Scope: Android music-streaming experience covering discovery, search, artist/album browsing, playlists, personal library, full-screen player, queue, background playback, and settings. Rebuild interaction patterns and capabilities independently; retain SONORA branding and original implementation.
For: Personal Android app project; designed for listeners in Morocco and international markets.
Date: 2026-12-24

## Sources

| # | source | URL | notes |
| --- | --- | --- | --- |
| 1 | Spotify Support feature index | https://support.spotify.com/lr/ | Public index lists Search, Now Playing, Your Library, Play Queue, Shuffle, Lyrics, Radio, Connect and offline listening. |
| 2 | Spotify Premium benefits | https://support.spotify.com/us/article/your-premium-benefits/ | Documents ad-free listening, offline downloads, playback control, lossless options and Jam; subscription-only features must not be represented as SONORA entitlements. |
| 3 | Spotify offline listening help | https://support.spotify.com/cg-en/article/listen-offline/ | Documents playlist/album downloads, offline mode and download management; SONORA downloads require explicit provider permission. |
| 4 | Current SONORA README | https://github.com/anasxil0505-cell/SONORA/blob/chore/organize-project-structure/README.md | Current app is a Kotlin/Compose preview player using iTunes Search API. |
| 5 | Current SONORA MainActivity | https://github.com/anasxil0505-cell/SONORA/blob/chore/organize-project-structure/app/src/main/java/com/sonora/music/MainActivity.kt | Current screens and UI behavior inspected directly. |
| 6 | Current SONORA architecture | https://github.com/anasxil0505-cell/SONORA/blob/chore/organize-project-structure/docs/ARCHITECTURE.md | Current data/player boundaries and known limitations. |

## Core loop

Discover licensed music -> search or browse -> open a track/album/artist -> play through an authorized full-track provider -> manage queue and save to a playlist/library -> return to listening with persistent background controls.

## Current-state assessment

- Android-only Kotlin + Jetpack Compose app; minSdk 24, targetSdk 35.
- Three current tabs: Home, Search, Library.
- Search calls Apple's public iTunes Search API in Morocco and filters to results with short preview URLs.
- Player uses Android MediaPlayer for those preview URLs; current implementation is not a full streaming service and has no media session/foreground service.
- Favorites persist locally through SharedPreferences; no user accounts, cloud sync, playlist CRUD, queue, album/artist detail, lyrics, or settings screen are present in the inspected code.
- Current UI uses dark surfaces with lime accents and a simple list layout; it is not yet feature- or screen-parity with Spotify.
- The previous Java/Kotlin JVM target mismatch was corrected to 17 on the source branch; a successful post-fix build has not yet been confirmed.

## Screens

| ID | screen | route / how to reach | purpose | key components | states seen / required |
| --- | --- | --- | --- | --- | --- |
| S01 | Home / Discover | App launch; Home tab | Personalized discovery and entry point | top bar, greeting, mood chips, recently played, featured mixes, new releases, recommendations, mini-player, bottom nav | Current: loading/error/list. Required: first-use, populated, offline, retry, empty |
| S02 | Search landing | Search tab with empty query | Discover tracks, artists, albums, playlists and genres | search field, recent searches, browse category tiles | Current: suggestions/recent searches. Required: empty, focused, suggestions, permission/network error |
| S03 | Search results | Submit query | Find content by type and relevance | filter chips, result rows, artist/album/playlist cards | Current: track-only results. Required: loading, no results, error, mixed result types |
| S04 | Artist detail | Tap artist | Browse artist discography and related content | hero, follow button, popular tracks, albums, singles, related artists | Not implemented; loading/empty/error required |
| S05 | Album detail | Tap album | Browse and play album tracks | artwork hero, metadata, play/shuffle, track list, save | Not implemented; loading/empty/error required |
| S06 | Playlist detail | Open playlist | Manage and play a collection | cover, title, owner, play/shuffle, edit, sort, track list | Not implemented; private/public and empty states required |
| S07 | Create/edit playlist | Library action or playlist menu | Create, rename, reorder and delete user playlists | form, artwork selection, track picker, save/cancel | Not implemented; validation and destructive-confirmation states required |
| S08 | Your Library | Library tab | Access saved tracks, albums, artists and playlists | segmented filters, sort, search-in-library, collection rows | Current: favorites list. Required: empty, populated, filters, sort, offline |
| S09 | Now Playing | Tap mini-player / track | Full listening controls and metadata | artwork, title/artist, seek, play/pause, previous/next, shuffle, repeat, like, queue, lyrics entry | Current: compact player only. Required: preparing, playing, paused, buffering, error, completed |
| S10 | Play Queue | Queue action in player | Inspect/reorder upcoming tracks | now-playing item, upcoming list, drag handles, remove/clear | Not implemented; empty and populated states required |
| S11 | Lyrics | Lyrics action from player | Display timed or plain lyrics when licensed | synchronized text, scroll-to-current-line, unavailable state | Not implemented; provider availability/rights required |
| S12 | Downloads / Offline | Library filter or settings | Manage authorized offline content | downloaded list, progress, storage usage, offline toggle | Not implemented; only if provider explicitly permits offline storage |
| S13 | Settings | Profile/menu | Account, playback, quality, data and app preferences | profile, audio quality, data saver, cache, privacy, about | Not implemented |
| S14 | Sign in / Account | First launch or profile | Optional account and cross-device library sync | Google/email sign-in, consent, profile | Not implemented; do not require login for local-only MVP unless cloud features need it |

## Flows

```
F01 First launch
    S14 (optional account) -> S01 Home
    edge: skip sign-in, cancel, offline, account provider unavailable

F02 Discover and play
    S01 -> S04/S05/S06 -> S09
    happy path: 3-4 taps
    edge: unavailable track, expired provider URL, network interruption, restricted region

F03 Search and play
    S02 -> S03 -> S09
    happy path: enter query, select result, play
    edge: short query, no results, request failure, stale results, rapid query changes

F04 Save a track
    S09 or track menu -> S08
    edge: duplicate save, remove saved item, persistence failure

F05 Create a playlist
    S08 -> S07 -> S03/search -> S06
    edge: blank name, duplicate title, empty playlist, cancel, delete confirmation

F06 Queue management
    S09 -> S10 -> reorder/remove -> S09
    edge: remove current item, clear queue, queue exhausted

F07 Background listening
    S09 -> app background/lock screen -> notification/media controls -> S09
    edge: audio focus loss, headphones disconnected, process killed, call interruption

F08 Offline playback
    S06 -> download (licensed provider only) -> S12 -> offline playback
    edge: insufficient storage, download denied, interrupted download, expired licence
```

## Components

| component | variants | states | used on |
| --- | --- | --- | --- |
| Bottom navigation | Home, Search, Library | selected, unselected | S01-S08 |
| Track row | standard, compact, queue | idle, playing, saved, unavailable | S01-S10 |
| Artwork tile | square, landscape, circular | loading, loaded, missing | S01-S08 |
| Mini-player | compact | preparing, playing, paused, error | S01-S08 |
| Full player | full screen | buffering, playing, paused, completed, error | S09 |
| Search field | global, library filter | empty, focused, typed, clear, error | S02-S03, S08 |
| Filter chip | genre, content type, sort | selected, unselected | S01-S03, S08 |
| Playlist card | small, large | normal, downloading, unavailable | S01, S06, S08 |
| Playback controls | play, pause, next, previous, shuffle, repeat | enabled, disabled, active | S09-S10 |
| Dialog / bottom sheet | add to playlist, track actions, confirm delete | open, closed, validation error | S06-S10 |
| Empty/error state | contextual | loading, empty, offline, retryable error | all data screens |

## Inferred data model

```
User(id, display_name, email, auth_provider, created_at)
  evidence: account/profile and sync scope; confidence: medium

Track(id, provider, provider_track_id, title, artist_ids, album_id,
      artwork_url, duration_ms, explicit, availability, stream_ref)
  evidence: current Track model plus search/player flows; confidence: high
  note: stream_ref must be issued by an authorized provider; never infer a playable URL.

Artist(id, provider, provider_artist_id, name, image_url, bio)
  evidence: artist search/detail flow; confidence: medium

Album(id, provider, provider_album_id, title, artist_ids, artwork_url, release_date)
  evidence: album search/detail flow; confidence: medium

Playlist(id, owner_id, name, description, artwork_uri, visibility, created_at, updated_at)
PlaylistTrack(playlist_id, track_id, position, added_at)
  evidence: playlist CRUD and ordering flow; confidence: high

LibraryItem(user_id, item_type, item_id, saved_at)
  evidence: saved tracks/albums/artists/playlists; confidence: medium

PlaybackState(track_id, position_ms, is_playing, repeat_mode, shuffle_enabled)
QueueItem(queue_id, track_id, position, added_by)
  evidence: player and queue UX; confidence: medium

Download(id, user_id, track_id, local_uri, status, bytes_written, licence_expiry)
  evidence: offline flow; confidence: medium; implement only with provider permission.
```

Relationships: User 1-n Playlist; Playlist 1-n PlaylistTrack; Track n-1 Album; Track n-m Artist; User 1-n LibraryItem; Queue 1-n QueueItem.

## Feature matrix

See `features.csv`. Priorities: must = core usable music app; should = expected quality features; could = advanced/social/premium-like extras; skip = proprietary or unlicensed capabilities.

## Out of scope (cannot or should not be cloned)

- Spotify's protected catalogue, audio files, proprietary APIs, user data, recommendation models, editorial playlists, brand assets, logo, exact copy, or private infrastructure.
- Circumventing Premium, DRM, geographic controls, paywalls, or account entitlements.
- Unlicensed full-track streaming, lyric reproduction, music-video hosting, or downloads.
- Spotify Connect/Jam network compatibility unless a provider offers an authorized public integration.
- Promise of lossless audio, offline downloads, ad-free playback or complete catalog access without a licensed provider contract.
- Exact pixel-for-pixel copying of Spotify screens; implement comparable interaction patterns under SONORA's own visual identity.

## Size

Screens: 14. Core flows: 8. Entities: 9. Hard parts: licensed full-track provider and playback SDK, Android foreground/media session and audio focus, resilient catalog/search, persistent playlists and optional account sync, legal offline rights. Size: XL if aiming for broad feature parity; M for a polished MVP using previews/authorized catalog only.

## Recommended implementation sequence

1. Confirm a lawful audio provider that supports Morocco and the intended playback use; keep iTunes previews as a discovery fallback, not a full music library.
2. Split MainActivity into navigation, screen, component and view-model layers.
3. Build Home/Search/Library and artist/album/playlist detail screens using SONORA design tokens.
4. Add Room persistence for playlists/library and a queue model.
5. Replace preview-only player with provider-backed playback when credentials/entitlements are available; add MediaSessionService and notification controls.
6. Add tests and run the Android build; only then package APK.

Next skill: replica-architect.
