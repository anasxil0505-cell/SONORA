# YouTube Music handoff

## What SONORA supports

- Each catalog result has an external action that opens a YouTube Music search for the track title and artist.
- Android resolves the HTTPS link to the YouTube Music app when it is installed; otherwise the link can open in a browser.
- SONORA continues to use its existing licensed iTunes preview for the in-app preview player.

## Why this is a handoff, not an embedded music service

YouTube Music does not provide a generally available public playback SDK/API for third-party Android apps. The official YouTube API policies prohibit extracting or separating audio, downloading YouTube audiovisual content, and providing background playback through an API client. Therefore this integration deliberately hands playback to the official YouTube Music experience.

## Not implemented

- No audio stream extraction, MP3 conversion, downloads, caching, or offline playback.
- No hidden/background YouTube playback inside SONORA.
- No unofficial reverse-engineered YouTube Music endpoints or collection of user cookies.
- No access to a user's YouTube Music library, liked songs, or playback state.

## Manual verification

1. Install SONORA on an Android device or emulator.
2. Install YouTube Music and sign in if desired.
3. Search for a track in SONORA.
4. Tap the external-link icon on a result.
5. Confirm Android opens the matching YouTube Music search.

If YouTube Music is not installed, Android may open the URL in the browser.
