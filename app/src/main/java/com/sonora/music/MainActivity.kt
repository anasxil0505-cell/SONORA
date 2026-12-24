package com.sonora.music

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonora.music.data.FavoritesStore
import com.sonora.music.data.MusicSearchRepository
import com.sonora.music.model.Track
import com.sonora.music.player.PreviewPlayer
import com.sonora.music.player.PlayerUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Lime = Color(0xFFB8F36B)
private val Muted = Color(0xFF9B9DA5)

class MainActivity : ComponentActivity() {
    private val previewPlayer = PreviewPlayer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SonoraApp(previewPlayer) }
    }

    override fun onDestroy() {
        previewPlayer.release()
        super.onDestroy()
    }
}

@Composable
private fun SonoraApp(player: PreviewPlayer) {
    var query by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<Track>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var retrySearch by remember { mutableIntStateOf(0) }
    val recentSearches = remember { mutableStateListOf<String>() }
    val focusManager = LocalFocusManager.current
    var tab by remember { mutableStateOf("Home") }
    val context = LocalContext.current
    val favoritesStore = remember(context) { FavoritesStore(context) }
    val scope = rememberCoroutineScope()
    var favoriteTracks by remember(context) { mutableStateOf<List<Track>>(emptyList()) }
    val favoriteIds = remember(favoriteTracks) { favoriteTracks.mapTo(hashSetOf()) { it.id } }

    LaunchedEffect(favoritesStore) {
        favoriteTracks = withContext(Dispatchers.IO) { favoritesStore.load() }
    }
    val playerState by player.state.collectAsState()

    LaunchedEffect(Unit) {
        loading = true
        try {
            tracks = MusicSearchRepository.search("chill hits")
            error = null
        } catch (_: Exception) {
            error = "Could not load music. Check your connection."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(query, tab, retrySearch) {
        if (tab != "Search") return@LaunchedEffect
        val term = query.trim()
        if (term.length < 2) {
            searchResults = emptyList()
            error = null
            loading = false
            return@LaunchedEffect
        }
        delay(350)
        loading = true
        error = null
        try {
            val result = MusicSearchRepository.search(term)
            searchResults = result
            if (result.isNotEmpty()) {
                recentSearches.remove(term)
                recentSearches.add(0, term)
                while (recentSearches.size > 6) recentSearches.removeAt(recentSearches.lastIndex)
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = "Search failed. Check your connection and try again."
            searchResults = emptyList()
        } finally {
            loading = false
        }
    }

    LaunchedEffect(playerState.track?.id, playerState.isPlaying, playerState.isPreparing) {
        while (playerState.track != null && playerState.isPlaying && !playerState.isPreparing) {
            delay(500)
            player.refreshPosition()
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Lime,
            onPrimary = Ink,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Column(Modifier.fillMaxSize().background(Ink)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("SONORA", color = Lime, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("MUSIC WITHOUT LIMITS", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                }
                Text("●", color = Lime, fontSize = 18.sp)
            }

            when (tab) {
                "Search" -> {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        placeholder = { Text("Search songs or artists…", color = Muted) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Lime) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = ""; searchResults = emptyList(); error = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Muted)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Lime,
                            unfocusedBorderColor = Panel,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Lime
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Text("SEARCH SONGS & ARTISTS", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp))
                    if (query.isBlank()) {
                        Text("TRENDING SEARCHES", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 8.dp))
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("The Weeknd", "Adele", "Drake").forEach { term ->
                                Surface(color = Panel, shape = RoundedCornerShape(24.dp), modifier = Modifier.clickable { query = term }) {
                                    Text(term, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                                }
                            }
                        }
                        if (recentSearches.isNotEmpty()) {
                            Text("RECENT SEARCHES", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp))
                            recentSearches.take(5).forEach { term ->
                                Text("↻  $term", color = Color.White, modifier = Modifier.fillMaxWidth().clickable { query = term }.padding(horizontal = 22.dp, vertical = 8.dp))
                            }
                        }
                    } else if (query.trim().length < 2) {
                        Text("Type at least 2 characters to search.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
                    }
                }
                "Home" -> {
                    Text("Find your next", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 12.dp))
                    Text("favorite sound.", color = Lime, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp))
                    Text("Made for the way you listen.", color = Muted, modifier = Modifier.padding(start = 20.dp, top = 6.dp, bottom = 16.dp))
                    Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Fresh picks", "Chill", "Pop", "Hip-Hop").forEach { chip ->
                            Surface(
                                color = Panel,
                                shape = RoundedCornerShape(30.dp),
                                modifier = Modifier.clickable { query = chip; tab = "Search" }
                            ) {
                                Text(chip, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), fontSize = 12.sp)
                            }
                        }
                    }
                    Text("TRENDING PREVIEWS", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 10.dp))
                }
                else -> {
                    Text("Your library", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 4.dp))
                    Text("${favoriteTracks.size} saved songs · Stored on this device", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                }
            }

            val visibleTracks = when (tab) {
                "Library" -> favoriteTracks
                "Search" -> searchResults
                else -> tracks
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Lime, trackColor = Panel)
            error?.let {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
                    Text(it, color = Color(0xFFFF8A80), fontSize = 13.sp)
                    if (tab == "Search" && query.trim().length >= 2) {
                        TextButton(onClick = { retrySearch++ }) { Text("Try again", color = Lime) }
                    }
                }
            }

            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp)
            ) {
                items(visibleTracks, key = { it.id }, contentType = { "track" }) { track ->
                    TrackRow(
                        track = track,
                        active = playerState.track?.id == track.id,
                        favorite = favoriteIds.contains(track.id),
                        onClick = { player.play(track) },
                        onFavorite = {
                            favoriteTracks = if (favoriteIds.contains(track.id)) {
                                favoriteTracks.filterNot { it.id == track.id }
                            } else {
                                listOf(track) + favoriteTracks
                            }
                            val updatedFavorites = favoriteTracks
                            scope.launch(Dispatchers.IO) { favoritesStore.save(updatedFavorites) }
                        },
                        onOpenYouTubeMusic = { openYouTubeMusic(context, track.title, track.artist) },
                        onOpenSpotify = { openSpotifySearch(context, track.title, track.artist) }
                    )
                }
                if (visibleTracks.isEmpty() && !loading) {
                    item {
                        Text(
                            when (tab) {
                                "Library" -> "No saved songs yet. Tap the heart on any song to add it here."
                                "Search" -> if (query.trim().length >= 2 && !loading && error == null) "No songs found. Try another title or artist." else "Search for songs and artists."
                                else -> "No music available right now."
                            },
                            color = Muted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            if (tab == "Search") {
                Text("Previews provided courtesy of iTunes", color = Muted, fontSize = 9.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
            }

            playerState.track?.let { track ->
                MiniPlayer(
                    state = playerState,
                    onToggle = player::togglePlayback,
                    onSeek = player::seekTo
                )
            }

            NavigationBar(containerColor = Ink, contentColor = Muted) {
                listOf("Home", "Search", "Library").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = {
                            Icon(
                                when (item) {
                                    "Home" -> Icons.Default.Home
                                    "Search" -> Icons.Default.Search
                                    else -> Icons.Default.LibraryMusic
                                },
                                contentDescription = item
                            )
                        },
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Lime,
                            selectedTextColor = Lime,
                            indicatorColor = Panel,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPlayer(
    state: PlayerUiState,
    onToggle: () -> Unit,
    onSeek: (Int) -> Unit
) {
    val track = state.track ?: return
    Column(Modifier.fillMaxWidth().background(Panel).padding(horizontal = 12.dp, vertical = 9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = track.artwork, contentDescription = track.album, modifier = Modifier.size(46.dp))
            Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                Text(track.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        state.isPreparing -> "Loading preview…"
                        state.error != null -> state.error
                        else -> track.artist
                    },
                    color = if (state.error != null) Color(0xFFFF8A80) else Muted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggle, enabled = !state.isPreparing && state.error == null) {
                if (state.isPreparing) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = Lime, strokeWidth = 2.dp)
                } else {
                    Icon(
                        if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause preview" else "Resume preview",
                        tint = Lime
                    )
                }
            }
        }
        if (state.durationMs > 0) {
            Slider(
                value = state.positionMs.coerceIn(0, state.durationMs).toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..state.durationMs.toFloat(),
                modifier = Modifier.fillMaxWidth().height(24.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Lime,
                    activeTrackColor = Lime,
                    inactiveTrackColor = Muted.copy(alpha = 0.35f)
                )
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(state.positionMs), color = Muted, fontSize = 9.sp)
                Text(formatTime(state.durationMs), color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    active: Boolean,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onOpenYouTubeMusic: () -> Unit,
    onOpenSpotify: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = track.artwork, contentDescription = track.album, modifier = Modifier.size(58.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(track.title, color = if (active) Lime else Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("PREVIEW CLIP", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        IconButton(onClick = onFavorite) {
            Icon(Icons.Default.Favorite, contentDescription = "Favorite", tint = if (favorite) Lime else Muted)
        }
        IconButton(onClick = onOpenSpotify) {
            Icon(Icons.Default.MusicNote, contentDescription = "Search in Spotify", tint = Muted)
        }
        IconButton(onClick = onOpenYouTubeMusic) {
            Icon(Icons.Default.OpenInNew, contentDescription = "Open in YouTube Music", tint = Muted)
        }
        Icon(
            if (active) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = "Play preview",
            tint = Lime
        )
    }
    HorizontalDivider(color = Panel)
}

private fun formatTime(milliseconds: Int): String {
    val totalSeconds = (milliseconds / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}



/**
 * Opens the selected song's search page in the official YouTube Music app when installed.
 * SONORA does not extract streams, download audio, or play YouTube content in the background.
 */
private fun openYouTubeMusic(context: Context, title: String, artist: String) {
    val searchText = "$title $artist"
    val uri = Uri.parse("https://music.youtube.com/search")
        .buildUpon()
        .appendQueryParameter("q", searchText)
        .build()
    val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}


/**
 * Opens a Spotify search for the selected track using Spotify's official app link.
 * If Spotify is not installed, falls back to Spotify's public web search.
 * Playback remains in Spotify and is subject to the user's Spotify account and app.
 */
private fun openSpotifySearch(context: Context, title: String, artist: String) {
    val searchText = "$title $artist"
    val appUri = Uri.parse("spotify:search:${Uri.encode(searchText)}")
    val appIntent = Intent(Intent.ACTION_VIEW, appUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(appIntent)
    } catch (_: android.content.ActivityNotFoundException) {
        val webUri = Uri.parse("https://open.spotify.com/search/${Uri.encode(searchText)}")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
