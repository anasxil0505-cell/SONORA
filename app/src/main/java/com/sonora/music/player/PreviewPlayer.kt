package com.sonora.music.player

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.sonora.music.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlayerUiState(
    val track: Track? = null,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val error: String? = null
)

/**
 * Owns the preview MediaPlayer and exposes immutable state to the Compose UI.
 * All preview URLs are third-party short clips; this is not a full-track streaming service.
 */
class PreviewPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private val mutableState = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = mutableState.asStateFlow()

    fun play(track: Track) {
        val current = mutableState.value
        if (current.track?.id == track.id && mediaPlayer != null) {
            togglePlayback()
            return
        }
        releasePlayer()
        mutableState.value = PlayerUiState(track = track, isPreparing = true)
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setOnPreparedListener { player ->
                    val duration = runCatching { player.duration }.getOrDefault(0)
                    mutableState.value = mutableState.value.copy(
                        isPreparing = false,
                        isPlaying = true,
                        durationMs = duration,
                        positionMs = 0,
                        error = null
                    )
                    player.start()
                }
                setOnCompletionListener {
                    mutableState.value = mutableState.value.copy(
                        isPlaying = false,
                        isPreparing = false,
                        positionMs = mutableState.value.durationMs
                    )
                }
                setOnErrorListener { _, _, _ ->
                    mutableState.value = mutableState.value.copy(
                        isPreparing = false,
                        isPlaying = false,
                        error = "تعذّر تشغيل هذا المقطع. جرّب مقطعاً آخر."
                    )
                    releasePlayer()
                    true
                }
                setDataSource(track.preview)
                prepareAsync()
            }
        } catch (_: Exception) {
            releasePlayer()
            mutableState.value = mutableState.value.copy(
                isPreparing = false,
                isPlaying = false,
                error = "تعذّر تحميل المقطع. تحقق من اتصال الإنترنت."
            )
        }
    }

    fun togglePlayback() {
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                mutableState.value = mutableState.value.copy(isPlaying = false)
            } else if (!mutableState.value.isPreparing) {
                if (mutableState.value.durationMs > 0 &&
                    mutableState.value.positionMs >= mutableState.value.durationMs
                ) player.seekTo(0)
                player.start()
                mutableState.value = mutableState.value.copy(isPlaying = true, error = null)
            }
        } catch (_: IllegalStateException) {
            mutableState.value = mutableState.value.copy(isPlaying = false)
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        if (mutableState.value.isPreparing) return
        val safePosition = positionMs.coerceIn(0, mutableState.value.durationMs.coerceAtLeast(0))
        runCatching { player.seekTo(safePosition) }
        mutableState.value = mutableState.value.copy(positionMs = safePosition)
    }

    /** Called by the visible player UI while it is on screen. */
    fun refreshPosition() {
        val player = mediaPlayer ?: return
        if (mutableState.value.isPreparing) return
        runCatching {
            if (player.isPlaying) {
                mutableState.value = mutableState.value.copy(positionMs = player.currentPosition)
            }
        }
    }

    fun release() {
        releasePlayer()
        mutableState.value = PlayerUiState()
    }

    private fun releasePlayer() {
        mediaPlayer?.let { player ->
            runCatching { player.setOnPreparedListener(null) }
            runCatching { player.setOnCompletionListener(null) }
            runCatching { player.setOnErrorListener(null) }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
        mediaPlayer = null
    }
}
