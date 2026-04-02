package com.example.eatik.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.eatik.databinding.FragmentAboutBinding

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!
    private val aboutViewModel by viewModels<AboutViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observasi LiveData dari ViewModel
        aboutViewModel.appName.observe(viewLifecycleOwner) {
            binding.tvAppName.text = it
        }

        aboutViewModel.appVersion.observe(viewLifecycleOwner) {
            binding.tvAppVersion.text = it
        }

        aboutViewModel.appDescription.observe(viewLifecycleOwner) {
            binding.tvAppDescription.text = it
        }

        aboutViewModel.developerName.observe(viewLifecycleOwner) {
            binding.tvDeveloperName.text = it
        }

        // Klik Tombol Lokasi
        binding.btnLocation.setOnClickListener {
            openGoogleMaps()
        }
    }

    private fun openGoogleMaps() {
        // Ganti koordinat ini dengan koordinat asli lokasi kamu
        // Contoh: Monas, Jakarta
        val latitude = -6.1753924
        val longitude = 106.8271528
        val label = "Restoran Eatik"
        
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($label)")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")

        if (intent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(intent)
        } else {
            // Jika aplikasi Google Maps tidak terinstall, buka di browser
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
            startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
