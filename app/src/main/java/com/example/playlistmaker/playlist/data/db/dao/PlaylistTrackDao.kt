package com.example.playlistmaker.playlist.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.playlistmaker.playlist.data.db.entity.PlaylistTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistTrackDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewTrack(track: PlaylistTrackEntity)

    @Query(
        """
        SELECT playlist_track_table.* 
        FROM playlist_track_table
        INNER JOIN playlist_track_cross_ref 
        ON playlist_track_cross_ref.trackId = playlist_track_table.trackId
        WHERE playlist_track_cross_ref.playlistId = :playlistId
        ORDER BY playlist_track_cross_ref.addedAt DESC
        """
    )
    fun getTracksByPlaylistId(playlistId: Long): Flow<List<PlaylistTrackEntity>>

    @Query(
        """
        DELETE FROM playlist_track_table
        WHERE NOT EXISTS (
            SELECT 1
            FROM playlist_track_cross_ref
            WHERE playlist_track_cross_ref.trackId =
                  playlist_track_table.trackId
        )
        """
    )
    suspend fun deleteUnusedTracks()
}