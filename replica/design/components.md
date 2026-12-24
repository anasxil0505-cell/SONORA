# SONORA component specifications

All components use the tokens in `tokens.json`; do not copy Spotify logos, icons, illustrations, images, exact copy or proprietary fonts.

## Bottom navigation
- Variants: Home, Search, Library.
- States: selected, unselected, disabled.
- Height: 64dp plus system insets; touch target at least 48dp.
- Selected icon/label use SONORA accent; unselected uses textMuted.
- Used on: S01-S08.

## Track row
- Variants: standard (56-64dp), compact (48dp), queue row.
- Contents: artwork, title, artist/album metadata, overflow action.
- States: idle, current, playing, saved, unavailable, loading.
- Long titles ellipsize; provide content descriptions for artwork and actions.
- Used on: S01-S10.

## Artwork card
- Variants: square album/playlist, circular artist, horizontal featured.
- States: loading placeholder, loaded, missing artwork.
- Use Coil cache and stable aspect ratios; never use Spotify imagery.
- Used on: S01-S08.

## Search field
- States: idle, focused, query entered, clearable, loading, error.
- Debounce requests; cancel stale jobs; expose clear action with accessible label.
- Used on: S02-S03, S08.

## Mini-player
- Height: 64-72dp.
- Contents: artwork, track/artist, play-pause, progress affordance.
- States: preparing, playing, paused, error, no active track.
- Tapping body opens S09; controls remain reachable above bottom navigation.
- Used on: S01-S08.

## Full player
- Hierarchy: artwork, track title, artist, seek bar, elapsed/remaining time, transport controls, secondary actions.
- States: preparing, buffering, playing, paused, completed, provider unavailable, network error.
- Controls: play/pause, previous/next, shuffle, repeat, save, queue, lyrics only when licensed.
- Use Media3 session state as source of truth.
- Used on: S09.

## Playlist and content header
- Contents: artwork, title, description/creator, count, primary play action, shuffle, overflow.
- States: loading, populated, empty, unavailable.
- Destructive actions require confirmation.
- Used on: S04-S07.

## Empty/error/skeleton
- Empty state includes concise explanation and one useful action.
- Error state offers retry only when retry is meaningful.
- Skeleton preserves final layout geometry and is not announced as content.
- Used on: all data-backed screens.

## Accessibility
- Minimum 48dp interactive targets.
- Every icon-only action has a localized contentDescription.
- Support font scaling, TalkBack order, contrast, reduced animation and RTL.
- Avoid communicating state through accent color alone.
