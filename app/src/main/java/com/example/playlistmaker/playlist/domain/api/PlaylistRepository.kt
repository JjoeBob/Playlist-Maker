package com.example.playlistmaker.playlist.domain.api

import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.search.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    suspend fun savePlaylist(playlist: Playlist)
    fun getPlaylists(): Flow<List<Playlist>>
    suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean
    fun getTracksByPlaylistId(playlistId: Long): Flow<List<Track>>
    suspend fun deleteTrack(playlist: Playlist, track: Track)
    suspend fun deletePlaylist(playlist: Playlist): Boolean
    suspend fun editPlaylist(playlist: Playlist): Boolean
    fun getPlaylistById(playlistId: Long): Flow<Playlist?>
}