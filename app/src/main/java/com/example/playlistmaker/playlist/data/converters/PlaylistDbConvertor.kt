package com.example.playlistmaker.playlist.data.converters

import androidx.core.net.toUri
import com.example.playlistmaker.playlist.data.db.entity.PlaylistEntity
import com.example.playlistmaker.playlist.data.db.entity.PlaylistWithTrackCount
import com.example.playlistmaker.playlist.domain.Playlist

class PlaylistDbConvertor {
    fun map(playlist: Playlist): PlaylistEntity = PlaylistEntity(
        id = playlist.playlistId,
        name = playlist.name,
        description = playlist.description,
        imageUri = playlist.imageUri?.toString(),
    )

    fun map(playlistWithTrackCount: PlaylistWithTrackCount): Playlist = Playlist(
        playlistId = playlistWithTrackCount.playlistEntity.id,
        name = playlistWithTrackCount.playlistEntity.name,
        description = playlistWithTrackCount.playlistEntity.description,
        imageUri = playlistWithTrackCount.playlistEntity.imageUri?.toUri(),
        trackCount = playlistWithTrackCount.trackCount
    )
}