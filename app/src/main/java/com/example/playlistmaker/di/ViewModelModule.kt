package com.example.playlistmaker.di

import com.example.playlistmaker.library.ui.FavoriteTracksViewModel
import com.example.playlistmaker.library.ui.PlaylistsViewModel
import com.example.playlistmaker.player.ui.PlayerViewModel
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.ui.CreatePlaylistViewModel
import com.example.playlistmaker.playlist.ui.EditPlaylistViewModel
import com.example.playlistmaker.playlistdetails.ui.PlaylistDetailsViewModel
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.search.ui.SearchViewModel
import com.example.playlistmaker.settings.ui.SettingsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel<PlayerViewModel> { (track: Track) ->
        PlayerViewModel(track, get(), get(), get(), get())
    }

    viewModel<SearchViewModel> {
        SearchViewModel(get(), get(), get())
    }

    viewModel<SettingsViewModel> {
        SettingsViewModel(get(), get())
    }

    viewModel<FavoriteTracksViewModel> {
        FavoriteTracksViewModel(get())
    }

    viewModel<PlaylistsViewModel> {
        PlaylistsViewModel(get())
    }

    viewModel<CreatePlaylistViewModel> {
        CreatePlaylistViewModel(get(), get())
    }

    viewModel<PlaylistDetailsViewModel> { (playlistId: Long) ->
        PlaylistDetailsViewModel(playlistId, get(), get())
    }

    viewModel<EditPlaylistViewModel> { (playlist: Playlist) ->
        EditPlaylistViewModel(playlist, get(), get())
    }
}