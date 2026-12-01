package com.example.playlistmaker.playlist.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.playlistmaker.library.data.db.AppDatabase
import com.example.playlistmaker.playlist.data.converters.PlaylistDbConvertor
import com.example.playlistmaker.playlist.data.converters.PlaylistTrackDbConvertor
import com.example.playlistmaker.playlist.data.db.entity.PlaylistEntity
import com.example.playlistmaker.playlist.data.db.entity.PlaylistTrackCrossRef
import com.example.playlistmaker.playlist.data.db.entity.PlaylistTrackEntity
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistRepository
import com.example.playlistmaker.search.domain.models.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

class PlaylistRepositoryImpl(
    private val playlistDbConvertor: PlaylistDbConvertor,
    private val playlistTrackDbConvertor: PlaylistTrackDbConvertor,
    private val appDatabase: AppDatabase,
    private val context: Context
) : PlaylistRepository {
    private suspend fun saveImage(uri: Uri): Uri =
        withContext(Dispatchers.IO) {
            val directory = File(context.filesDir, "playlist_covers")
            directory.mkdirs()

            val file = File(directory, UUID.randomUUID().toString())

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Failed to open input stream for URI: $uri")

            inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            Uri.fromFile(file)
        }

    override suspend fun savePlaylist(playlist: Playlist) {
        val savedImageUri = playlist.imageUri?.let {
            saveImage(it)
        }

        val savedPlaylist = playlist.copy(imageUri = savedImageUri)

        val playlistEntity = playlistDbConvertor.map(savedPlaylist)
        appDatabase.playlistDao().insertPlaylist(playlistEntity)
    }

    override fun getPlaylists(): Flow<List<Playlist>> = flow {
        val playlists = appDatabase.playlistDao().getPlaylists()
        emit(convertFromTrackEntity(playlists))
    }

    override suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean {
        return appDatabase.withTransaction {
            val playlistTrackCrossRef =
                PlaylistTrackCrossRef(playlistId = playlist.playlistId, trackId = track.trackId)

            if (appDatabase.playlistTrackCrossRefDao()
                    .insertCrossRef(playlistTrackCrossRef) == -1L
            ) return@withTransaction false

            appDatabase.playlistDao().increaseTrackCount(playlistId = playlist.playlistId)
            appDatabase.playlistTrackDao().insertNewTrack(playlistTrackDbConvertor.map(track))
            true
        }
    }

    override fun getTracksByPlaylistId(playlistId: Long): Flow<List<Track>> = flow {
        val tracks = appDatabase.playlistTrackDao().getTracksByPlaylistId(playlistId)
        emit(convertFromPlaylistTrackEntity(tracks))
    }

    private fun convertFromPlaylistTrackEntity(tracks: List<PlaylistTrackEntity>) =
        tracks.map { track -> playlistTrackDbConvertor.map(track) }

    private fun convertFromTrackEntity(playlists: List<PlaylistEntity>) =
        playlists.map { playlist -> playlistDbConvertor.map(playlist) }
}
