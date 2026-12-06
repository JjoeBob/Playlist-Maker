package com.example.playlistmaker.playlist.domain.impl

import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistInteractor
import com.example.playlistmaker.playlist.domain.api.PlaylistRepository
import com.example.playlistmaker.search.domain.models.Track
import kotlinx.coroutines.flow.Flow

class PlaylistInteractorImpl(private val playlistRepository: PlaylistRepository) :
    PlaylistInteractor {
    override suspend fun savePlaylist(playlist: Playlist) {
        playlistRepository.savePlaylist(playlist)
    }

    override fun getPlaylists(): Flow<List<Playlist>> {
        return playlistRepository.getPlaylists()
    }

    override suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean {
        return playlistRepository.addTrackToPlaylist(track, playlist)
    }

    override fun getTracksByPlaylistId(playlistId: Long): Flow<List<Track>> =
        playlistRepository.getTracksByPlaylistId(playlistId)

    override suspend fun deleteTrack(
        playlist: Playlist,
        track: Track
    ) {
        playlistRepository.deleteTrack(playlist, track)
    }

    override suspend fun deletePlaylist(playlist: Playlist): Boolean {
        return playlistRepository.deletePlaylist(playlist)
    }

    override suspend fun editPlaylist(playlist: Playlist) =
        playlistRepository.editPlaylist(playlist)


    override fun getPlaylistById(playlistId: Long): Flow<Playlist?> =
        playlistRepository.getPlaylistById(playlistId)
}
