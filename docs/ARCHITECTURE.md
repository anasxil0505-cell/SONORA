# SONORA Architecture

## Runtime flow

1. The Compose application requests catalog results through `data/MusicSearchRepository`.
2. The repository performs the iTunes Search API request on `Dispatchers.IO`, maps valid preview results to `model/Track`, and keeps a small in-memory time-limited cache.
3. The UI observes `player/PreviewPlayer` state and sends selected tracks to the player.
4. `data/FavoritesStore` serializes saved track metadata into app-private SharedPreferences storage.

## Dependency direction

```text
Compose UI (MainActivity)
   ├── data (search + favorites) ──> model (Track)
   └── player ────────────────────> model (Track)
```

Data and player packages must not depend on Compose UI. Keep Android framework entry points in the application package unless the manifest is updated with the move.

## Boundaries and limitations

- Catalog audio URLs are short preview clips supplied by iTunes, not full-track playback.
- Favorites are currently stored locally on the device; they are not synchronized between devices.
- Search cache is process-local and expires after ten minutes.
- Do not add scraping, DRM circumvention, or unlicensed downloads.

## Safe refactoring checklist

- Move one responsibility at a time.
- Update Kotlin package declarations and imports in the same change.
- Preserve public model fields unless all call sites are updated.
- Run the Android debug build after package moves.
- Review the GitHub Actions build result before merging.
