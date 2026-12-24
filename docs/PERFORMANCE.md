# SONORA performance notes

## Changes applied

- Search responses are cached in a synchronized, access-ordered in-memory LRU cache (24 queries, 10-minute TTL). Repeating a recent search avoids another iTunes request; the cache is bounded to prevent unbounded memory growth.
- Favorites are loaded and serialized on `Dispatchers.IO`, keeping JSON and SharedPreferences work off the Compose main thread.
- The favorites ID set is memoized and track rows provide stable keys and a content type to help Compose reuse lazy-list items.
- Release builds enable R8 code shrinking/optimization and resource shrinking. Debug builds remain unminified for development.

## Existing protections retained

- Search uses a 350 ms debounce, bounded result count, and network connect/read timeouts.
- Album artwork is loaded through Coil `AsyncImage`, which provides image loading and caching behavior.

## Follow-up measurement

These are code-level optimizations, not a measured speed claim. Before publishing, benchmark cold start, search response time, and scrolling on a representative Android device. Use Android Studio Profiler / Perfetto and Macrobenchmark; compare release builds rather than debug builds. Add an app-specific Baseline Profile after the main navigation and playback journeys are stable.

## References

- [Jetpack Compose performance best practices](https://developer.android.com/develop/ui/compose/performance)
- [Compose image optimization](https://developer.android.com/develop/ui/compose/graphics/images/optimization)
