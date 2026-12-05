package com.example.playlistmaker.playlist.domain

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Playlist(
    var playlistId: Long = 0L,
    var imageUri: Uri?,
    var name: String,
    var description: String?,
    var trackCount: Int = 0
) : Parcelable