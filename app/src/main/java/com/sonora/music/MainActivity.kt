package com.sonora.music

import android.os.Bundle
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonora.music.player.PreviewPlayer
import com.sonora.music.player.PlayerUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Ink = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Lime = Color(0xFFB8F36B)
private val Muted = Color(0xFF9B9DA5)

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val artwork: String,
    val preview: String,
    val album: String
)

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
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("Home") }
    val favorites = remember { mutableStateListOf<Long>() }
    val playerState by player.state.collectAsState()

    LaunchedEffect(Unit) {
        loading = true
        try {
            tracks = searchCatalog("chill hits")
            error = null
        } catch (_: Exception) {
            error = "Could not load music. Check your connection."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(query, tab) {
        if (tab == "Search" && query.length >= 2) {
            delay(400)
            loading = true
            try {
                tracks = searchCatalog(query)
                error = null
            } catch (_: Exception) {
                error = "Could not load results. Check your connection."
            } finally {
                loading = false
            }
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
                        placeholder = { Text("Artists, songs, albums…", color = Muted) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Lime) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Lime,
                            unfocusedBorderColor = Panel,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Text("SEARCH RESULTS", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.padding(20.dp))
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
                    Text("Your library", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
                    Text("Your favorites on this device.", color = Muted, modifier = Modifier.padding(horizontal = 20.dp))
                }
            }

            val visibleTracks = if (tab == "Library") tracks.filter { favorites.contains(it.id) } else tracks
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Lime, trackColor = Panel)
            error?.let { Text(it, color = Color(0xFFFF8A80), modifier = Modifier.padding(18.dp)) }

            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp)
            ) {
                items(visibleTracks, key = { it.id }) { track ->
                    TrackRow(
                        track = track,
                        active = playerState.track?.id == track.id,
                        favorite = favorites.contains(track.id),
                        onClick = { player.play(track) },
                        onFavorite = {
                            if (favorites.contains(track.id)) favorites.remove(track.id)
                            else favorites.add(track.id)
                        }
                    )
                }
                if (visibleTracks.isEmpty() && !loading) {
                    item {
                        Text(
                            if (tab == "Library") "Your favorites will appear here." else "Search for a song or artist.",
                            color = Muted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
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
    onFavorite: () -> Unit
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

private suspend fun searchCatalog(term: String): List<Track> = withContext(Dispatchers.IO) {
    val encoded = java.net.URLEncoder.encode(term, "UTF-8")
    val connection = URL("https://itunes.apple.com/search?term=$encoded&entity=song&limit=30")
        .openConnection() as HttpURLConnection
    connection.connectTimeout = 10000
    connection.readTimeout = 10000
    try {
        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val results = json.getJSONArray("results")
        (0 until results.length()).mapNotNull { index ->
            val item = results.getJSONObject(index)
            val preview = item.optString("previewUrl")
            if (preview.isBlank() || preview == "null") null else Track(
                id = item.optLong("trackId"),
                title = item.optString("trackName", "Unknown track"),
                artist = item.optString("artistName", "Unknown artist"),
                artwork = item.optString("artworkUrl100").replace("100x100bb", "300x300bb"),
                preview = preview,
                album = item.optString("collectionName", "")
            )
        }
    } finally {
        connection.disconnect()
    }
}
