package com.example.playlistmaker.playlistdetails.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistInteractor
import com.example.playlistmaker.search.domain.models.Track
import kotlinx.coroutines.launch

class PlaylistDetailsViewModel(
    private val playlist: Playlist,
    private val playlistInteractor: PlaylistInteractor,
) : ViewModel() {
    private val playlistTrackStateLiveData = MutableLiveData<PlaylistTrackState>()
    fun observePlaylistTrackState(): LiveData<PlaylistTrackState> = playlistTrackStateLiveData

    fun getTracksByPlaylistId() {
        viewModelScope.launch {
            playlistInteractor
                .getTracksByPlaylistId(playlist.playlistId)
                .collect { tracks ->
                    processResult(tracks, calculateTotalDuration(tracks), tracks.size)
                }
        }
    }
    fun deleteTrack(track: Track) {
        viewModelScope.launch {
            playlistInteractor.deleteTrack(playlist, track)
        }
    }

    private fun processResult(tracks: List<Track>, totalDurationMins: Long, trackCount: Int) {
        if (tracks.isEmpty()) {
            renderState(PlaylistTrackState.Empty)
        } else {
            renderState(PlaylistTrackState.Content(tracks, totalDurationMins, trackCount))
        }
    }

    private fun calculateTotalDuration(tracks: List<Track>): Long =
        tracks.sumOf { it.trackTime } / 60_000L

    private fun renderState(state: PlaylistTrackState) {
        playlistTrackStateLiveData.value = state
    }
}