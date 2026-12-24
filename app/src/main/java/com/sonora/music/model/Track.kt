package com.sonora.music.model

/** Catalog track metadata plus the provider-supplied preview URL. */
data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val artwork: String,
    val preview: String,
    val album: String
)
