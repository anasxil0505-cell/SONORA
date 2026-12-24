# Spotify integration

SONORA provides a user-initiated search handoff to Spotify.

## Behavior
- Each track row exposes a Spotify search action.
- Android first opens the Spotify app using the official `spotify:search:` URI.
- If Spotify is not installed, SONORA opens Spotify's public web search page.
- Playback takes place in Spotify, under the user's Spotify account and entitlements.

## Important limitations
- This integration does not stream Spotify audio inside SONORA.
- It does not bypass Premium requirements, DRM, or Spotify playback controls.
- SONORA does not scrape, download, cache, or extract Spotify audio.
- In-app full-track playback requires a provider agreement and supported playback SDK/API with appropriate rights.

## Related official documentation
- https://developer.spotify.com/documentation/uri
- https://developer.spotify.com/documentation/android
- https://developer.spotify.com/policy
