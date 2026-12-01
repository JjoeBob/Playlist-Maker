package com.example.playlistmaker.playlist.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistInteractor
import java.io.IOException

class CreatePlaylistViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val playlistInteractor: PlaylistInteractor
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

    fun getName(): String = savedStateHandle.get<String>(PLAYLIST_NAME) ?: ""
    fun getDescription(): String = savedStateHandle.get<String>(PLAYLIST_DESCRIPTION) ?: ""
    fun getImageUri(): Uri? = savedStateHandle.get<Uri>(PLAYLIST_IMAGE_URI)


    fun hasUnsavedChanges(): Boolean {
        return getName().isNotBlank() ||
                getDescription().isNotBlank() ||
                getImageUri() != null
    }

    suspend fun savePlaylist(): Boolean {
        val name = getName()

        if (name.isBlank()) return false

        val playlist = Playlist(
            name = getName(),
            description = getDescription(),
            imageUri = getImageUri()
        )

        return try {
            playlistInteractor.savePlaylist(playlist)
            true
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