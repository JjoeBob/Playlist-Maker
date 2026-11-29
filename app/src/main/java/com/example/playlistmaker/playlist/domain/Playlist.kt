package com.example.playlistmaker.playlist.domain

import android.net.Uri

data class Playlist(
    var playlistId: Long = 0L,
    var imageUri: Uri?,
    var name: String,
    var description: String?,
    var trackCount: Int = 0
)
