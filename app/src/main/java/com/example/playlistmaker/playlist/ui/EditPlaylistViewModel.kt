package com.example.playlistmaker.playlist.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistInteractor
import java.io.IOException

class EditPlaylistViewModel(
    private val playlist: Playlist,
    private val playlistInteractor: PlaylistInteractor,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    fun updateName(name: String) {
        savedStateHandle[PLAYLIST_NAME] = name
    }

    fun updateDescription(description: String) {
        savedStateHandle[PLAYLIST_DESCRIPTION] = description
    }

    fun updateImage(imageUri: Uri) {
        savedStateHandle[PLAYLIST_IMAGE_URI] = imageUri
    }

    fun getName(): String = savedStateHandle.get<String>(PLAYLIST_NAME) ?: playlist.name
    fun getDescription(): String =
        savedStateHandle.get<String>(PLAYLIST_DESCRIPTION) ?: playlist.description.orEmpty()

    fun getImageUri(): Uri? = savedStateHandle.get<Uri>(PLAYLIST_IMAGE_URI) ?: playlist.imageUri

    suspend fun editPlaylist(): Boolean {
        val name = getName()

        if (name.isBlank()) return false

        val updatedPlaylist = playlist.copy(
            name = getName(),
            description = getDescription(),
            imageUri = getImageUri()
        )

        return try {
            playlistInteractor.editPlaylist(updatedPlaylist)
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    companion object {
        private const val PLAYLIST_IMAGE_URI = "image_uri"
        private const val PLAYLIST_NAME = "name"
        private const val PLAYLIST_DESCRIPTION = "description"
    }
}