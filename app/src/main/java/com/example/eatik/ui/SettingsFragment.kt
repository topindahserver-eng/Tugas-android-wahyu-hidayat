package com.example.eatik.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.eatik.databinding.FragmentSettingsBinding
import com.example.eatik.databinding.DialogEditProfileBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by activityViewModels()
    private var _dialogBinding: DialogEditProfileBinding? = null
    private var tempImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            tempImageUri = uri
            _dialogBinding?.imgEditProfile?.setImageURI(uri)
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        profileViewModel.name.observe(viewLifecycleOwner) { binding.tvName.text = it }
        profileViewModel.email.observe(viewLifecycleOwner) { binding.tvEmail.text = it }
        profileViewModel.phone.observe(viewLifecycleOwner) { binding.tvPhone.text = it }
        profileViewModel.address.observe(viewLifecycleOwner) { binding.tvAddress.text = it }
        profileViewModel.imageUri.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                binding.imgProfile.setImageURI(uri)
            }
        }

        binding.btnEdit.setOnClickListener {
            showEditProfileDialog()
        }

        binding.btnLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Logout berhasil", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showEditProfileDialog() {
        _dialogBinding = DialogEditProfileBinding.inflate(LayoutInflater.from(requireContext()))

        _dialogBinding?.apply {
            etEditName.setText(profileViewModel.name.value)
            etEditEmail.setText(profileViewModel.email.value)
            etEditPhone.setText(profileViewModel.phone.value)
            etEditAddress.setText(profileViewModel.address.value)
            imgEditProfile.setImageDrawable(binding.imgProfile.drawable)
        }
        val dialog = AlertDialog.Builder(requireContext())
            .setView(_dialogBinding!!.root)
            .create()

        _dialogBinding?.apply {
            btnChangePhoto.setOnClickListener {
                pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            btnSaveProfile.setOnClickListener {
                val newName = etEditName.text.toString()
                val newEmail = etEditEmail.text.toString()
                val newPhone = etEditPhone.text.toString()
                val newAddress = etEditAddress.text.toString()

                if (newName.isEmpty()) {
                    etEditName.error = "Nama tidak boleh kosong"
                    return@setOnClickListener
                }
                profileViewModel.updateProfile(newName, newEmail, newPhone, newAddress, tempImageUri)

                Toast.makeText(requireContext(), "Profil diperbarui", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                tempImageUri = null // Reset temp setelah simpan
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        _dialogBinding = null
    }
}
