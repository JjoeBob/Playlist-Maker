package com.example.playlistmaker.player.ui

sealed interface AddTrackResult {
    data class Added(
        val playlistName: String
    ) : AddTrackResult

    data class Conflict(
        val playlistName: String
    ) : AddTrackResult
}
