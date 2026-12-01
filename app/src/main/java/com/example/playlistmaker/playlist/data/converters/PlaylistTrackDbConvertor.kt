package com.example.playlistmaker.playlist.data.converters

import com.example.playlistmaker.playlist.data.db.entity.PlaylistTrackEntity
import com.example.playlistmaker.search.domain.models.Track

class PlaylistTrackDbConvertor {
    fun map(playlistTrackEntity: PlaylistTrackEntity) = Track(
        trackId = playlistTrackEntity.trackId,
        trackName = playlistTrackEntity.trackName,
        artistName = playlistTrackEntity.artistName,
        trackTime = playlistTrackEntity.trackTime,
        artworkUrl = playlistTrackEntity.artworkUrl,
        collectionName = playlistTrackEntity.collectionName,
        releaseDate = playlistTrackEntity.releaseDate,
        primaryGenreName = playlistTrackEntity.primaryGenreName,
        country = playlistTrackEntity.country,
        previewUrl = playlistTrackEntity.previewUrl
    )

    fun map(track: Track) = PlaylistTrackEntity(
        trackId = track.trackId,
        trackName = track.trackName,
        artistName = track.artistName,
        trackTime = track.trackTime,
        artworkUrl = track.artworkUrl,
        collectionName = track.collectionName,
        releaseDate = track.releaseDate,
        primaryGenreName = track.primaryGenreName,
        country = track.country,
        previewUrl = track.previewUrl
    )
}