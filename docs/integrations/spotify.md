# Spotify integration

SONORA adds a user-initiated Spotify search action to each track row.

- Android opens Spotify through its official `spotify:search:` URI.
- If the Spotify app is unavailable, SONORA opens Spotify's public web search.
- Playback occurs in Spotify, subject to the user's account and service entitlements.

This is a handoff integration, not in-app Spotify streaming. SONORA does not extract, download, cache, or bypass protected Spotify audio. Full-track playback inside SONORA requires a provider agreement and a supported API/SDK with the appropriate rights.

Official references:
- https://developer.spotify.com/documentation/uri
- https://developer.spotify.com/documentation/android
- https://developer.spotify.com/policy
