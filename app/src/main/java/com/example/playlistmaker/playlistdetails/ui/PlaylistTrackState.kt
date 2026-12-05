package com.example.playlistmaker.playlistdetails.ui

import com.example.playlistmaker.search.domain.models.Track

sealed interface PlaylistTrackState {
    object Empty : PlaylistTrackState
    data class Content(val tracks: List<Track>, val totalDurationMins: Long, val trackCount: Int) : PlaylistTrackState
}
