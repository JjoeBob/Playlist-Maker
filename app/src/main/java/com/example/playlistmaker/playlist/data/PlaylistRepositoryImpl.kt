package com.example.playlistmaker.playlist.data

import android.content.Context
import android.net.Uri
import android.util.Log.e
import androidx.room.withTransaction
import com.example.playlistmaker.library.data.db.AppDatabase
import com.example.playlistmaker.playlist.data.converters.PlaylistDbConvertor
import com.example.playlistmaker.playlist.data.converters.PlaylistTrackDbConvertor
import com.example.playlistmaker.playlist.data.db.entity.PlaylistTrackCrossRef
import com.example.playlistmaker.playlist.data.db.entity.PlaylistTrackEntity
import com.example.playlistmaker.playlist.data.db.entity.PlaylistWithTrackCount
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.playlist.domain.api.PlaylistRepository
import com.example.playlistmaker.search.domain.models.Track
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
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

    override fun getPlaylists(): Flow<List<Playlist>> =
        appDatabase.playlistDao().getPlaylists().map { playlists ->
            convertPlaylists(playlists)
        }

    override suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean {
        return appDatabase.withTransaction {
            val playlistTrackCrossRef =
                PlaylistTrackCrossRef(playlistId = playlist.playlistId, trackId = track.trackId)

            if (appDatabase.playlistTrackCrossRefDao()
                    .insertCrossRef(playlistTrackCrossRef) == -1L
            ) return@withTransaction false

            appDatabase.playlistTrackDao().insertNewTrack(playlistTrackDbConvertor.map(track))
            true
        }
    }

    override fun getTracksByPlaylistId(playlistId: Long): Flow<List<Track>> =
        appDatabase.playlistTrackDao().getTracksByPlaylistId(playlistId).map { tracks ->
            convertFromPlaylistTrackEntity(tracks)
        }

    override suspend fun deleteTrack(
        playlist: Playlist,
        track: Track
    ) {
        appDatabase.withTransaction {
            val playlistTrackCrossRef =
                PlaylistTrackCrossRef(playlistId = playlist.playlistId, trackId = track.trackId)

            appDatabase.playlistTrackCrossRefDao().deleteCrossRef(playlistTrackCrossRef)
            appDatabase.playlistTrackDao().deleteUnusedTracks()
        }
    }

    override suspend fun deletePlaylist(playlist: Playlist): Boolean {
        return try {
            appDatabase.withTransaction {
                appDatabase.playlistTrackCrossRefDao().deletePlaylist(playlist.playlistId)
                val deletedRows =
                    appDatabase.playlistDao().deletePlaylist(playlist.playlistId)
                appDatabase.playlistTrackDao().deleteUnusedTracks()
                check(deletedRows == 1)
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e("PlaylistDelete", "Ошибка удаления", e)
            false
        }
    }

    override suspend fun editPlaylist(playlist: Playlist): Boolean {
        val currentPlaylist = appDatabase.playlistDao()
            .getPlaylistById(playlist.playlistId)
            .first()?.playlistEntity ?: return false

        val savedImageUri =
            if (playlist.imageUri?.toString() == currentPlaylist.imageUri) {
                playlist.imageUri
            } else {
                playlist.imageUri?.let { saveImage(it) }
            }

        val savedPlaylist = playlist.copy(imageUri = savedImageUri)

        val playlistEntity = playlistDbConvertor.map(savedPlaylist)
        return appDatabase.playlistDao().updatePlaylist(playlistEntity) == 1
    }

    override fun getPlaylistById(playlistId: Long): Flow<Playlist?> =
        appDatabase.playlistDao().getPlaylistById(playlistId).map { playlist ->
            playlist?.let { playlistDbConvertor.map(it) }
        }


    private fun convertFromPlaylistTrackEntity(tracks: List<PlaylistTrackEntity>) =
        tracks.map { track -> playlistTrackDbConvertor.map(track) }

    private fun convertPlaylists(playlists: List<PlaylistWithTrackCount>) =
        playlists.map { playlistWithTrackCount -> playlistDbConvertor.map(playlistWithTrackCount) }
}
