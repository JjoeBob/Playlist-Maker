package com.example.playlistmaker.playlist.data.db.entity

import androidx.room.Embedded

data class PlaylistWithTrackCount(
    @Embedded
    val playlistEntity: PlaylistEntity,
    val trackCount: Int
)