package com.example.playlistmaker.playlist.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentPlaylistFormBinding
import com.example.playlistmaker.utils.dpToPx
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class CreatePlaylistFragment : Fragment() {
    private var _binding: FragmentPlaylistFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreatePlaylistViewModel by viewModel()

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                showPlaylistImage(uri)
                viewModel.updateImage(uri)
            }
        }

    private var isSaving = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCreateButton()
        setupBackButton()
        setupAddPhoto()
        setupNameField()
        setupDescriptionField()
        setupHintFonts()
        setupToolBar()
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        restoreData()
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

    private fun handleBackNavigation() {
        if (viewModel.hasUnsavedChanges()) {
            showExitDialog()
        } else {
            findNavController().navigateUp()
        }
    }

    private fun showExitDialog() {
        val exitDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.exit_dialog_title))
            .setMessage(getString(R.string.exit_dialog_message))
            .setPositiveButton(getString(R.string.exit_dialog_positive)) { _, _ ->
                findNavController().navigateUp()
            }
            .setNeutralButton(getString(R.string.exit_dialog_neutral)) { _, _ ->
            }
        exitDialog.show()
    }

    private fun setupBackButton() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackNavigation()
                }
            })
    }

    private fun setupCreateButton() {
        binding.createButton.setOnClickListener {
            if (isSaving) return@setOnClickListener

            isSaving = true
            binding.createButton.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    if (viewModel.savePlaylist()) {
                        Toast.makeText(
                            requireContext(),
                            getString(
                                R.string.create_playlist_toast,
                                binding.nameEditText.text
                            ),
                            Toast.LENGTH_SHORT
                        ).show()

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
            handleBackNavigation()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}