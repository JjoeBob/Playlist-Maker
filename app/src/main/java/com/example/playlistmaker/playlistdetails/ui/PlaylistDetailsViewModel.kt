package com.example.playlistmaker.playlistdetails.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistInteractor
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.sharing.domain.api.SharingInteractor
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PlaylistDetailsViewModel(
    private val playlistId: Long,
    private val playlistInteractor: PlaylistInteractor,
    private val sharingInteractor: SharingInteractor
) : ViewModel() {
    private val playlistTrackStateLiveData = MutableLiveData<PlaylistTrackState>()
    fun observePlaylistTrackState(): LiveData<PlaylistTrackState> = playlistTrackStateLiveData

    private val deletePlaylistResultLiveData = MutableLiveData<Boolean>()
    fun observeDeletePlaylistResult(): LiveData<Boolean> = deletePlaylistResultLiveData

    private val playlistLiveData = MutableLiveData<Playlist?>()
    fun observePlaylist(): LiveData<Playlist?> = playlistLiveData

    fun getPlaylist(): Playlist? = playlistLiveData.value

    private var tracksJob: Job? = null
    private var playlistJob: Job? = null

    fun getTracksByPlaylistId() {
        if (tracksJob?.isActive == true) return

        tracksJob = viewModelScope.launch {
            playlistInteractor
                .getTracksByPlaylistId(playlistId)
                .collect { tracks ->
                    processTracksResult(tracks, calculateTotalDuration(tracks))
                }
        }
    }

    fun getPlaylistById(playlistId: Long) {
        if (playlistJob?.isActive == true) return

        playlistJob = viewModelScope.launch {
            playlistInteractor
                .getPlaylistById(playlistId)
                .collect { playlist ->
                    processPlaylistResult(playlist)
                }
        }
    }

    private fun processPlaylistResult(playlist: Playlist?) {
        playlistLiveData.value = playlist
    }

    fun deleteTrack(track: Track) {
        viewModelScope.launch {
            playlistInteractor.deleteTrack(playlistLiveData.value ?: return@launch, track)
        }
    }

    private fun processTracksResult(tracks: List<Track>, totalDurationMins: Long) {
        if (tracks.isEmpty()) {
            renderState(PlaylistTrackState.Empty)
        } else {
            renderState(PlaylistTrackState.Content(tracks, totalDurationMins))
        }
    }

    private fun calculateTotalDuration(tracks: List<Track>): Long =
        tracks.sumOf { it.trackTime } / 60_000L

    private fun renderState(state: PlaylistTrackState) {
        playlistTrackStateLiveData.value = state
    }

    fun share(text: String) {
        sharingInteractor.sharePlaylist(text)
    }

    fun deletePlaylist() {
        viewModelScope.launch {
            deletePlaylistResultLiveData.value =
                playlistInteractor.deletePlaylist(playlistLiveData.value ?: return@launch)
        }
    }
}