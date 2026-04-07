package com.example.eatik.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.eatik.R
import com.example.eatik.databinding.FragmentMenuBinding
import com.example.eatik.databinding.FormMakanBinding
import com.google.android.material.tabs.TabLayoutMediator

class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!
    private val menuViewModel: MenuViewModel by activityViewModels {
        ViewModelFactory.getInstance(requireActivity())
    }

    private var currentImageUri: Uri? = null
    private var _dialogBinding: FormMakanBinding? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            currentImageUri = uri
            _dialogBinding?.imgPreview?.setImageURI(uri)
        }
    }

    companion object {
        @StringRes
        private val TAB_TITLES = intArrayOf(
            R.string.tab_menu_1,
            R.string.tab_menu_2
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sectionsPagerAdapter = MenuPagerAdapter(this)
        binding.viewPager.adapter = sectionsPagerAdapter
        
        TabLayoutMediator(binding.tabs, binding.viewPager) { tab, position ->
            tab.text = resources.getString(TAB_TITLES[position])
        }.attach()
        binding.fabAdd.setOnClickListener {
            showAddMenuDialog()
        }
        menuViewModel.message.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { message ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAddMenuDialog() {
        _dialogBinding = FormMakanBinding.inflate(LayoutInflater.from(requireContext()))

        val kategoriOptions = arrayOf("MAKANAN", "MINUMAN")
        val statusOptions = arrayOf("TERSEDIA", "HABIS")
        val kategoriAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, kategoriOptions)
        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(_dialogBinding!!.root)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)

        _dialogBinding?.apply {
            // Set Adapter dan Default Text
            etKategori.setAdapter(kategoriAdapter)
            etStatus.setAdapter(statusAdapter)
            
            etKategori.setText(kategoriOptions[0], false)
            etStatus.setText(statusOptions[0], false)

            btnUpload.setOnClickListener {
                pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            btnSimpan.setOnClickListener {
                val nama = etNama.text.toString().trim()
                val hargaStr = etHarga.text.toString().trim()
                val deskripsi = etDeskripsi.text.toString().trim()
                val kategori = etKategori.text.toString().trim()
                val status = etStatus.text.toString().trim()

                if (nama.isEmpty() || hargaStr.isEmpty() || deskripsi.isEmpty() || kategori.isEmpty() || status.isEmpty() || currentImageUri == null) {
                    Toast.makeText(requireContext(), "Semua data harus diisi", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val harga = hargaStr.toIntOrNull() ?: 0
                
                menuViewModel.postMenu(requireContext(), nama, harga, deskripsi, kategori, status, currentImageUri!!)
            }
        }

        menuViewModel.message.observe(viewLifecycleOwner) { event ->
            val message = event.peekContent()
            if (message == "Menu berhasil ditambahkan") {
                if (dialog.isShowing) {
                    dialog.dismiss()
                }
            }
        }

        dialog.setOnDismissListener {
            _dialogBinding = null
            currentImageUri = null
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        _dialogBinding = null
    }
}
