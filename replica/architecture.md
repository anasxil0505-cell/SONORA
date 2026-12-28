# Architecture: SONORA (Spotify-inspired Android rebuild)

## Stack

| layer | choice | why |
| --- | --- | --- |
| mobile UI | Kotlin + Jetpack Compose + Material 3 | Already used by SONORA; native Android and no rewrite. |
| navigation | Navigation Compose | Explicit destinations for discovery, search, details, library, player and settings. |
| local database | Room (SQLite) | Durable playlists, library, history and queue across process restarts. |
| preferences | DataStore Preferences | Small playback and app settings; replaces ad-hoc preference access over time. |
| playback | AndroidX Media3 ExoPlayer + MediaSessionService | Background playback, audio focus, notification/lock-screen controls and robust streaming. |
| catalog | Provider adapter interface; iTunes Search API only as preview/catalog fallback | Full-track provider must explicitly authorize streaming in Morocco. |
| images | Coil | Existing image loader; caching and placeholders. |
| async/state | Kotlin Coroutines + StateFlow + ViewModel | Lifecycle-aware screen state and cancellation. |
| auth/sync | Deferred; optional provider-neutral account layer | Local-first app remains usable; sync only after a real backend and privacy model exist. |
| tests | JUnit, kotlinx-coroutines-test, Compose UI tests | Unit, repository, playback-state and navigation coverage. |
| CI | Existing GitHub Actions Android workflow | Keep APK build and test automation in repository. |

No web stack, payment service, or Supabase is required for this Android-first scope. No Spotify SDK/private endpoints or Spotify credentials are assumed.

## Data model

Room entities (UUID/string IDs unless noted):
- TrackEntity: provider, providerTrackId, title, artistName, albumName, artworkUrl, durationMs, previewUrl, streamReference, availability.
- ArtistEntity: providerArtistId, name, artworkUrl, biography.
- AlbumEntity: providerAlbumId, title, artistName, artworkUrl, releaseDate.
- PlaylistEntity: id, name, description, artworkUri, createdAt, updatedAt.
- PlaylistTrackEntity: playlistId, trackId, position, addedAt; unique (playlistId, position).
- LibraryEntryEntity: id, type, contentId, savedAt; unique (type, contentId).
- PlayHistoryEntity: id, trackId, playedAt, positionMs.
- QueueEntryEntity: id, trackId, position, addedAt.
- DownloadEntity: id, trackId, localUri, state, bytesWritten, licenceExpiry; create only when provider terms grant offline storage.

Room relations: Playlist 1-n PlaylistTrack; Track 1-n PlaylistTrack; Track 1-n PlayHistory; Track 1-n QueueEntry. Index all foreign keys, playlist position, savedAt and playedAt. Delete playlist cascades PlaylistTrack rows; deleting a catalog cache row must not orphan user playlists (retain metadata snapshot or use stable provider IDs).

## API / repository contracts

There is no SONORA backend API in this milestone. UI calls repository interfaces and provider adapters, not Spotify services.

| method / contract | does | who | input | output | flow |
| --- | --- | --- | --- | --- | --- |
| CatalogRepository.search(query, type) | Search authorized catalog metadata | app | query, content type | Result<List<CatalogItem>> | F03 |
| CatalogRepository.getArtist(id) | Artist details and discography | app | provider ID | Result<ArtistPage> | S04 |
| CatalogRepository.getAlbum(id) | Album and tracks | app | provider ID | Result<AlbumPage> | S05 |
| PlaybackRepository.play(item) | Start provider-authorized stream/preview | app | stable track ID | PlaybackState | F02-F07 |
| PlaybackRepository.enqueue(item) | Add item to queue | app | track ID | QueueState | F06 |
| LibraryRepository.save/remove(item) | Save or remove library item | app | typed catalog ID | Unit | F04 |
| PlaylistRepository.create/update/delete | Playlist CRUD | app | playlist fields | Playlist | F05 |
| PlaylistRepository.reorder | Persist playlist ordering | app | playlist ID + ordered IDs | Unit | F05 |
| HistoryRepository.record | Record recent playback locally | app | track ID + timestamp | Unit | F02 |
| SettingsRepository.update | Persist user preferences | app | typed setting | Unit | S13 |

External provider calls:
- iTunes Search remains a metadata/preview adapter; preview URLs are short clips, not full streaming entitlements.
- A full-track provider adapter is blocked until provider, territory coverage (Morocco), authentication, SDK terms and playback rights are confirmed.
- Never call Spotify private endpoints, scrape its catalogue, reuse its account session or bypass DRM.

## Build order

1. **Vertical slice (S01, S02, S03, S09):** Compose app shell, search results, selected-track preview playback, mini/full player states, navigation and error/empty/loading states. Keep provider stream capability explicit.
2. **Library (S08, S06, S07):** Room migration, saved tracks, playlist CRUD, ordering and playlist playback.
3. **Playback reliability (S09, S10):** Media3 player service, media session, audio focus, notification controls, queue, shuffle/repeat, headset events.
4. **Catalog depth (S04, S05):** Artist/album pages from a licensed/public metadata provider.
5. **Settings and quality (S13):** Data saver/cache controls and only those quality choices supported by the provider.
6. **Optional account/sync (S14):** Only after a backend, account deletion/export and privacy policy are defined.
7. **Tests and release:** unit/UI/integration tests, CI debug build, release signing and APK validation.

## The parts that bite

- **Licensing/provider:** Full-track playback, lyrics, offline downloads and catalog breadth depend on a provider contract and country availability. No implementation can lawfully unlock Spotify Premium content.
- **Background audio:** Use Media3 MediaSessionService; do not keep MediaPlayer owned by an Activity. Test lock screen, Bluetooth, audio focus, calls and process recreation.
- **Offline:** Cache artwork and user metadata freely where allowed; music-file downloads only when provider explicitly grants offline rights.
- **Search:** Debounce, cancel stale requests, normalize queries, cache results, handle rate limits and no-network states.
- **Data integrity:** Stable provider IDs; playlist reorder transaction; unique library entries; migrations tested.
- **Privacy:** Account sync is opt-in; keep local library private and avoid collecting unnecessary listening data.
- **Build:** JDK/JVM targets remain 17; CI must run after every meaningful Kotlin/Gradle change.

## Out of scope

Spotify branding/assets/copy, protected audio catalogue, private APIs, DRM circumvention, account/Premium bypass, unauthorized downloads, proprietary Connect/Jam network.

Next: replica-design.
