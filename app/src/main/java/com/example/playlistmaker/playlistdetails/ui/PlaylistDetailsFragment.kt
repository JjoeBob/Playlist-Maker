package com.example.playlistmaker.playlistdetails.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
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
import java.text.SimpleDateFormat
import java.util.Locale

class PlaylistDetailsFragment : Fragment() {
    private var _binding: FragmentPlaylistDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var playlistTrackAdapter: PlaylistTrackAdapter

    private val playlist: Playlist by lazy {
        requireNotNull(
            BundleCompat.getParcelable(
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

        val trackBottomSheetBehavior = BottomSheetBehavior.from(binding.trackBottomSheet)
        val menuBottomSheetBehavior = BottomSheetBehavior.from(binding.menuBottomSheet)

        setupAdapter()
        setupPlaylistTracksRecycler()
        setupBottomSheetsBehavior(trackBottomSheetBehavior, menuBottomSheetBehavior)
        setupToolBar()
        setupMenuButton(menuBottomSheetBehavior)
        setupMenuItems()

        viewModel.observePlaylistTrackState().observe(viewLifecycleOwner) { state ->
            render(state)
        }

        viewModel.getTracksByPlaylistId()

        viewModel.observeDeletePlaylistResult().observe(viewLifecycleOwner) { isDeleted ->
            navigateUpIfDeleted(isDeleted)
        }
        bindPlaylistData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupMenuItems() {
        binding.deleteMenuItem.setOnClickListener {
            showDeletePlaylistDialog()
        }
    }

    private fun setupShareButtons(tracks: List<Track>) {
        binding.shareButton.setOnClickListener {
            if (tracks.isEmpty()) {
                showToast(getString(R.string.share_button_empty_track_list))
            } else {
                sharePlaylist(tracks)
            }
        }
        binding.shareMenuItem.setOnClickListener {
            if (tracks.isEmpty()) {
                showToast(getString(R.string.share_button_empty_track_list))
            } else {
                sharePlaylist(tracks)
            }
        }
    }

    private fun setupMenuButton(menuBottomSheetBehavior: BottomSheetBehavior<LinearLayout>) {
        binding.menuButton.setOnClickListener {
            menuBottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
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
                showDeleteTrackDialog(track)
            }
        )
    }

    private fun setupPlaylistTracksRecycler() {
        binding.tracksRecycler.adapter = playlistTrackAdapter
    }

    private fun setupBottomSheetsBehavior(
        trackBottomSheetBehavior: BottomSheetBehavior<LinearLayout>,
        menuBottomSheetBehavior: BottomSheetBehavior<LinearLayout>
    ) {
        binding.scrim.setOnClickListener {
            menuBottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }
        binding.root.doOnLayout {
            trackBottomSheetBehavior.peekHeight =
                it.height - binding.shareButton.bottom - BUTTONS_BOTTOM_MARGIN.dpToPx(requireContext())
            menuBottomSheetBehavior.peekHeight = (it.height * 0.48f).toInt()
        }
        menuBottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        menuBottomSheetBehavior.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                binding.scrim.isVisible = newState != BottomSheetBehavior.STATE_HIDDEN
            }

            override fun onSlide(p0: View, p1: Float) {}
        })
    }

    private fun setupToolBar() {
        binding.playlistToolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    fun bindPlaylistData() {
        with(binding) {
            playlistTitle.text = playlist.name
            playlistDescriprion.text = playlist.description
            Glide.with(root)
                .load(playlist.imageUri)
                .placeholder(R.drawable.ic_placeholder_playlist_360)
                .into(playlistImage)

            playlistInfo.playlistName.text = playlist.name
            Glide.with(root)
                .load(playlist.imageUri)
                .fitCenter()
                .transform(RoundedCorners(2f.dpToPx(root.context)))
                .placeholder(R.drawable.ic_placeholder_album_45)
                .into(playlistInfo.playlistImage)
        }
    }

    fun render(state: PlaylistTrackState) {
        when (state) {
            is PlaylistTrackState.Content -> {
                playlistTrackAdapter.updateTracks(state.tracks)
                setupShareButtons(state.tracks)
                binding.totalDuration.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_total_duration_minutes,
                    state.totalDurationMins.toInt(),
                    state.totalDurationMins
                )
                binding.trackCount.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_track_count,
                    state.tracks.size,
                    state.tracks.size
                )
                binding.playlistInfo.trackCount.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_track_count,
                    state.tracks.size,
                    state.tracks.size
                )
            }

            PlaylistTrackState.Empty -> {
                playlistTrackAdapter.updateTracks(emptyList())
                setupShareButtons(emptyList())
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
                binding.playlistInfo.trackCount.text = binding.root.resources.getQuantityString(
                    R.plurals.playlist_track_count,
                    0,
                    0
                )
            }
        }
    }


    private fun sharePlaylist(tracks: List<Track>) {
        val tracksString = StringBuilder()
        tracks.forEachIndexed { index, track ->
            tracksString.append(
                "${index + 1}. ${track.artistName} - ${track.trackName} (${
                    timeFormatter.format(
                        track.trackTime
                    )
                })\n"
            )
        }
        val sharingString = buildString {
            appendLine(playlist.name)
            if (!playlist.description.isNullOrBlank()) {
                appendLine(playlist.description)
            }
            appendLine(
                binding.root.resources.getQuantityString(
                    R.plurals.playlist_track_count,
                    tracks.size,
                    tracks.size
                )
            )
            appendLine()
            appendLine(tracksString)
        }
        viewModel.share(sharingString)
    }

    private fun navigateUpIfDeleted(isDeleted: Boolean) {
        if (isDeleted) findNavController().navigateUp()
    }

    private fun showDeleteTrackDialog(track: Track) {
        val deleteDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_track_dialog_title))
            .setPositiveButton(getString(R.string.delete_track_dialog_positive)) { _, _ ->
                viewModel.deleteTrack(track)
            }
            .setNegativeButton(getString(R.string.delete_track_dialog_negative)) { _, _ -> }
        deleteDialog.show()
    }

    private fun showDeletePlaylistDialog() {
        val deleteDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Хотите удалить плейлист «${playlist.name}»?")
            .setPositiveButton("Да") { _, _ ->
                viewModel.deletePlaylist()
            }
            .setNegativeButton("Нет") { _, _ -> }
        deleteDialog.show()
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val BUTTONS_BOTTOM_MARGIN = 24f

        private const val ARGS_PLAYLIST = "playlist"
        fun createArgs(playlist: Playlist) = bundleOf(ARGS_PLAYLIST to playlist)
        private val timeFormatter = SimpleDateFormat("mm:ss", Locale.getDefault())
    }
}