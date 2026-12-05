package com.example.playlistmaker.playlistdetails.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentPlaylistDetailsBinding
import com.example.playlistmaker.player.ui.PlayerFragment
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.utils.dpToPx
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class PlaylistDetailsFragment : Fragment() {
    private var _binding: FragmentPlaylistDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var playlistTrackAdapter: PlaylistTrackAdapter

    private val playlist: Playlist by lazy {
        requireNotNull(
            BundleCompat.getSerializable(
                requireArguments(),
                ARGS_PLAYLIST,
                Playlist::class.java
            )
        ) { "Playlist argument is required" }
    }

    private val viewModel: PlaylistDetailsViewModel by viewModel<PlaylistDetailsViewModel> {
        parametersOf(playlist)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)

        viewModel.observePlaylistTrackState().observe(viewLifecycleOwner) { state ->
            render(state)
        }

        setupAdapter()
        setupPlaylistTracksRecycler()
        setupBottomSheet(bottomSheetBehavior)
        setupToolBar()

        viewModel.getTracksByPlaylistId()
        bindPlaylistData()
    }

    fun bindPlaylistData() {
        with(binding) {
            playlistTitle.text = playlist.name
            playlistDescriprion.text = playlist.description
            Glide.with(root)
                .load(playlist.imageUri)
                .placeholder(R.drawable.ic_placeholder_playlist_360)
                .into(playlistImage)
        }
    }

    fun render(state: PlaylistTrackState) {
        when (state) {
            is PlaylistTrackState.Content -> {
                playlistTrackAdapter.updateTracks(state.tracks)
                binding.totalDuration.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_total_duration_minutes,
                    state.totalDurationMins.toInt(),
                    state.totalDurationMins
                )
                binding.trackCount.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_track_count,
                    state.trackCount,
                    state.trackCount
                )
            }

            PlaylistTrackState.Empty -> {
                playlistTrackAdapter.updateTracks(emptyList())
                binding.totalDuration.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_total_duration_minutes,
                    0,
                    0
                )
                binding.trackCount.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_track_count,
                    0,
                    0
                )
            }
        }
    }

    private fun showDeleteDialog(track: Track) {
        val deleteDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Хотите удалить трек?")
            .setPositiveButton("Да") { _, _ ->
                viewModel.deleteTrack(track)
            }
            .setNegativeButton("Нет") { _, _ -> }
        deleteDialog.show()
    }

    private fun setupAdapter() {
        playlistTrackAdapter = PlaylistTrackAdapter(
            emptyList(),
            onClickTrack = { track ->
                findNavController().navigate(
                    R.id.action_playlistDetailsFragment_to_playerFragment,
                    PlayerFragment.createArgs(track)
                )
            },
            onHoldTrack = { track ->
                showDeleteDialog(track)
            }
        )
    }

    private fun setupPlaylistTracksRecycler() {
        binding.tracksRecycler.adapter = playlistTrackAdapter
    }

    private fun setupBottomSheet(bottomSheetBehavior: BottomSheetBehavior<LinearLayout>) {
        binding.root.doOnLayout {
            bottomSheetBehavior.peekHeight =
                it.height - binding.shareButton.bottom - BUTTONS_BOTTOM_MARGIN.dpToPx(requireContext())
        }
    }

    private fun setupToolBar() {
        binding.playlistToolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val BUTTONS_BOTTOM_MARGIN = 24f

        private const val ARGS_PLAYLIST = "playlist"
        fun createArgs(playlist: Playlist) = bundleOf(ARGS_PLAYLIST to playlist)
    }
}