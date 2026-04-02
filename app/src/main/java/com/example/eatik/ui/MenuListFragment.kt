package com.example.eatik.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eatik.databinding.FragmentMenuListBinding

class MenuListFragment : Fragment() {

    private var _binding: FragmentMenuListBinding? = null
    private val binding get() = _binding!!
    
    // Gunakan activityViewModels agar berbagi data yang sama dengan MenuFragment/HomeFragment
    private val menuViewModel by activityViewModels<MenuViewModel>()

    companion object {
        private const val ARG_KATEGORI = "arg_kategori"

        fun newInstance(kategori: String) = MenuListFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_KATEGORI, kategori)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val kategoriTarget = arguments?.getString(ARG_KATEGORI) ?: ""

        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvMenu.layoutManager = layoutManager
        val itemDecoration = DividerItemDecoration(requireContext(), layoutManager.orientation)
        binding.rvMenu.addItemDecoration(itemDecoration)

        val adapter = MenuAdapter()
        adapter.setOnDeleteClickCallback { menu ->
            showDeleteConfirmation(menu.id, menu.nama)
        }
        binding.rvMenu.adapter = adapter

        menuViewModel.menuItems.observe(viewLifecycleOwner) { menuItems ->
            // Filter data berdasarkan kategori (case-insensitive)
            val filteredList = if (kategoriTarget.isEmpty()) {
                menuItems
            } else {
                menuItems.filter { it.kategori.equals(kategoriTarget, ignoreCase = true) }
            }
            adapter.submitList(filteredList)
        }
        menuViewModel.isLoading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
        menuViewModel.message.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { message ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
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
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
