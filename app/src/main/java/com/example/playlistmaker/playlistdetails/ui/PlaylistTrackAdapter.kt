package com.example.playlistmaker.playlistdetails.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.ItemTrackBinding
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.utils.dpToPx
import java.text.SimpleDateFormat
import java.util.Locale

class PlaylistTrackAdapter(
    private var tracks: List<Track>,
    private val onClickTrack: (Track) -> Unit,
    private val onHoldTrack: (Track) -> Unit
) :
    RecyclerView.Adapter<PlaylistTrackAdapter.PlaylistTrackViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PlaylistTrackViewHolder {
        return PlaylistTrackViewHolder.from(parent)
    }

    override fun onBindViewHolder(
        holder: PlaylistTrackViewHolder,
        position: Int
    ) {
        holder.bind(tracks[position], onClickTrack, onHoldTrack)
    }

    override fun getItemCount(): Int {
        return tracks.size
    }

    fun updateTracks(tracks: List<Track>) {
        this.tracks = tracks
        notifyDataSetChanged()
    }

    class PlaylistTrackViewHolder(private val binding: ItemTrackBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(track: Track, onClickTrack: (Track) -> Unit, onHoldTrack: (Track) -> Unit) {
            with(binding) {
                trackTitle.text = track.trackName
                trackArtist.text = track.artistName
                trackDuration.text = timeFormatter.format(track.trackTime)
                Glide.with(root)
                    .load(track.artworkUrl)
                    .fitCenter()
                    .transform(RoundedCorners(2f.dpToPx(itemView.context)))
                    .placeholder(R.drawable.ic_placeholder_track_45)
                    .into(trackImage)

                itemView.setOnClickListener {
                    onClickTrack(track)
                }

                itemView.setOnLongClickListener {
                    onHoldTrack(track)
                    true
                }
            }
        }

        companion object {
            private val timeFormatter = SimpleDateFormat("mm:ss", Locale.getDefault())

            fun from(parent: ViewGroup): PlaylistTrackViewHolder {
                val inflater = LayoutInflater.from(parent.context)
                val binding = ItemTrackBinding.inflate(inflater, parent, false)
                return PlaylistTrackViewHolder(binding)
            }
        }
    }

}