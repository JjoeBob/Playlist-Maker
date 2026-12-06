package com.example.playlistmaker.playlist.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.playlistmaker.playlist.data.db.entity.PlaylistEntity
import com.example.playlistmaker.playlist.data.db.entity.PlaylistWithTrackCount
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Query(
        """
            SELECT playlist_table.*, (
                SELECT COUNT(*)
                FROM playlist_track_cross_ref
                WHERE playlistId = playlist_table.id
            ) AS trackCount
            FROM playlist_table
            ORDER BY id DESC
        """
    )
    fun getPlaylists(): Flow<List<PlaylistWithTrackCount>>

    @Query("DELETE FROM playlist_table WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long): Int

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity): Int

    @Query(
        """
            SELECT playlist_table.*, (
                SELECT COUNT(*)
                FROM playlist_track_cross_ref
                WHERE playlistId = playlist_table.id
            ) AS trackCount
            FROM playlist_table
            WHERE id = :playlistId
        """
    )
    fun getPlaylistById(playlistId: Long): Flow<PlaylistWithTrackCount?>
}