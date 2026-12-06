package com.example.playlistmaker.playlist.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentPlaylistFormBinding
import com.example.playlistmaker.playlist.domain.Playlist
import com.example.playlistmaker.utils.dpToPx
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class EditPlaylistFragment : Fragment() {
    private var _binding: FragmentPlaylistFormBinding? = null
    private val binding get() = _binding!!

    private val playlist: Playlist by lazy {
        requireNotNull(
            BundleCompat.getParcelable(
                requireArguments(),
                ARGS_PLAYLIST,
                Playlist::class.java
            )
        ) { "Playlist argument is required" }
    }

    private val viewModel: EditPlaylistViewModel by viewModel {
        parametersOf(playlist)
    }

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                showPlaylistImage(uri)
                viewModel.updateImage(uri)
            }
        }

    private var isSaving = false

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        restoreData()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistFormBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupEditMode()
        setupSaveButton()
        setupAddPhoto()
        setupNameField()
        setupDescriptionField()
        setupHintFonts()
        setupToolBar()
    }

    private fun setupEditMode() {
        with(binding) {
            createButton.text = getString(R.string.playlist_edit_save_button)
            playlistToolbar.title = getString(R.string.playlist_edit_title)
        }
    }

    private fun restoreData() {
        val name = viewModel.getName()
        val description = viewModel.getDescription()
        val imageUri = viewModel.getImageUri()

        binding.nameEditText.setText(name)
        binding.descriptionEditText.setText(description)

        if (imageUri != null) {
            showPlaylistImage(imageUri)
        }
    }

    private fun setupSaveButton() {
        binding.createButton.setOnClickListener {
            if (isSaving) return@setOnClickListener

            isSaving = true
            binding.createButton.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    if (viewModel.editPlaylist()) {
                        findNavController().popBackStack()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            R.string.playlist_save_error,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } finally {
                    isSaving = false
                    _binding?.createButton?.isEnabled =
                        viewModel.getName().isNotBlank()
                }
            }
        }
    }

    private fun setupAddPhoto() {
        val listener = View.OnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.addPhotoFrame.setOnClickListener(listener)
        binding.playlistImage.setOnClickListener(listener)
    }

    private fun setupNameField() {
        binding.nameEditText.doOnTextChanged { text, _, _, _ ->
            val name = text?.toString().orEmpty()
            viewModel.updateName(name)
            binding.createButton.isEnabled = name.isNotBlank() && !isSaving
        }
    }

    private fun setupDescriptionField() {
        binding.descriptionEditText.doOnTextChanged { text, _, _, _ ->
            val description = text?.toString().orEmpty()
            viewModel.updateDescription(description)
        }
    }

    private fun setupHintFonts() {
        val hintTypeface = requireContext().resources.getFont(R.font.ys_display_regular)
        binding.tilName.typeface = hintTypeface
        binding.tilDescription.typeface = hintTypeface
    }

    private fun setupToolBar() {
        binding.playlistToolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun showPlaylistImage(uri: Uri) {
        binding.addPhotoFrame.visibility = View.GONE
        binding.playlistImage.visibility = View.VISIBLE

        Glide.with(this)
            .load(uri)
            .transform(
                CenterCrop(),
                RoundedCorners(8f.dpToPx(requireContext()))
            )
            .into(binding.playlistImage)
    }

    companion object {
        private const val ARGS_PLAYLIST = "playlist"
        fun createArgs(playlist: Playlist) = bundleOf(ARGS_PLAYLIST to playlist)
    }
}