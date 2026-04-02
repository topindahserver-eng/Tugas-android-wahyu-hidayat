package com.example.eatik.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eatik.R
import com.example.eatik.data.local.entity.MenuEntity
import com.example.eatik.data.repository.Result
import com.example.eatik.databinding.FragmentHomeBinding
import com.example.eatik.databinding.FormMakanBinding
import com.airbnb.lottie.LottieAnimationView

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val menuViewModel: MenuViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }
    private var currentImageUri: Uri? = null
    private var _dialogBinding: FormMakanBinding? = null
    private lateinit var menuAdapter: MenuAdapter
    private var listMenuFull: List<MenuEntity> = listOf()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            currentImageUri = uri
            _dialogBinding?.imgPreview?.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPromoRecyclerView()
        setupMenuRecyclerView()
        setupSearchView()
        setupFilterChips()
        setupSwipeRefresh()

        menuViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.root.findViewById<LottieAnimationView>(R.id.lottieLoading)?.visibility = 
                if (isLoading) View.VISIBLE else View.GONE
            binding.swipeRefresh.isRefreshing = isLoading
        }
        menuViewModel.message.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { message ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
        binding.fabAdd.setOnClickListener {
            showAddMenuDialog()
        }
    }
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            observeMenu()
        }
        binding.swipeRefresh.setColorSchemeResources(R.color.orange)
    }
    private fun setupFilterChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, _ ->
            applyFilters()
        }
    }
    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilters()
                return true
            }
        })
    }
    private fun applyFilters() {
        val query = binding.searchView.query.toString()
        val checkedChipId = binding.chipGroup.checkedChipId
        
        var filteredList = if (query.isEmpty()) {
            listMenuFull
        } else {
            listMenuFull.filter { it.nama.contains(query, ignoreCase = true) }
        }
        filteredList = when (checkedChipId) {
            R.id.chipMakanan -> filteredList.filter { it.kategori.equals("MAKANAN", ignoreCase = true) }
            R.id.chipMinuman -> filteredList.filter { it.kategori.equals("MINUMAN", ignoreCase = true) }
            else -> filteredList
        }
        if (filteredList.isEmpty() && listMenuFull.isNotEmpty()) {
            binding.viewEmpty.visibility = View.VISIBLE
            binding.rvMenu.visibility = View.GONE
        } else {
            binding.viewEmpty.visibility = View.GONE
            binding.rvMenu.visibility = View.VISIBLE
        }

        menuAdapter.submitList(filteredList)
    }
    private fun setupPromoRecyclerView() {
        val listPromo = listOf(
            PromoItem("Diskon Ramadhan 50%", R.drawable.img_6),
            PromoItem("Gratis Ongkir Se-Indonesia", R.drawable.img_7),
            PromoItem("Menu Spesial Tahun Baru", R.drawable.img_8),
            PromoItem("Beli 1 Gratis 1", R.drawable.img_5),
            PromoItem("Promo Awal Bulan", R.drawable.img_9)
        )
        val promoAdapter = PromoAdapter(listPromo)
        binding.layoutPromo.rvAds.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = promoAdapter
            setHasFixedSize(true)
        }
    }
    private fun setupMenuRecyclerView() {
        menuAdapter = MenuAdapter()
        menuAdapter.setOnDeleteClickCallback { menu ->
            showDeleteConfirmation(menu.id, menu.nama)
        }
        binding.rvMenu.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMenu.adapter = menuAdapter

        observeMenu()
    }

    private fun observeMenu() {
        menuViewModel.getMenu().observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.swipeRefresh.isRefreshing = true
                }
                is Result.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    listMenuFull = result.data
                    applyFilters()
                }
                is Result.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), "Error: ${result.error}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showDeleteConfirmation(id: Int, nama: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Menu")
            .setMessage("Apakah Anda yakin ingin menghapus menu $nama?")
            .setPositiveButton("Hapus") { _, _ ->
                menuViewModel.deleteMenu(id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    private fun showAddMenuDialog() {
        _dialogBinding = FormMakanBinding.inflate(LayoutInflater.from(requireContext()))
        
        val kategoriOptions = arrayOf("MAKANAN", "MINUMAN")
        val statusOptions = arrayOf("TERSEDIA", "HABIS")
        val kategoriAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, kategoriOptions)
        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)

        _dialogBinding?.apply {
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

                if (nama.isEmpty() || hargaStr.isEmpty() || deskripsi.isEmpty() || 
                    kategori.isEmpty() || status.isEmpty() || currentImageUri == null) {
                    Toast.makeText(requireContext(), "Semua data harus diisi termasuk foto", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val harga = hargaStr.toIntOrNull() ?: 0
                
                menuViewModel.postMenu(requireContext(), nama, harga, deskripsi, kategori, status, currentImageUri!!)
            }
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(_dialogBinding!!.root)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.setOnDismissListener {
            _dialogBinding = null
            currentImageUri = null
        }

        menuViewModel.message.observe(viewLifecycleOwner) { event ->
            val message = event.peekContent()
            if (message == "Menu berhasil ditambahkan") {
                if (dialog.isShowing) {
                    dialog.dismiss()
                    observeMenu() // Refresh list after adding
                }
            } else if (message == "Menu berhasil dihapus") {
                observeMenu() // Refresh list after deleting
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
