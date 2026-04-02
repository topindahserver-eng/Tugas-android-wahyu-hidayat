package com.example.eatik.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.eatik.data.local.entity.MenuEntity
import com.example.eatik.databinding.ItemMenuBinding

class MenuAdapter : ListAdapter<MenuEntity, MenuAdapter.MyViewHolder>(DIFF_CALLBACK) {

    private var onDeleteClickCallback: ((MenuEntity) -> Unit)? = null

    fun setOnDeleteClickCallback(callback: (MenuEntity) -> Unit) {
        this.onDeleteClickCallback = callback
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val menu = getItem(position)
        holder.bind(menu, onDeleteClickCallback)
    }
    class MyViewHolder(val binding: ItemMenuBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(menu: MenuEntity, onDeleteClick: ((MenuEntity) -> Unit)?) {
            binding.tvNamaMenu.text = menu.nama
            binding.tvHargaMenu.text = "Rp. ${menu.harga}"
            binding.tvDeskripsi.text = menu.deskripsi
            binding.tvKategori.text = menu.kategori
            
            // Set teks status
            binding.tvStatus.text = menu.status
            
            // Logika Warna Status
            when (menu.status.uppercase()) {
                "TERSEDIA" -> {
                    binding.tvStatus.setTextColor(Color.parseColor("#4CAF50")) // Hijau
                }
                "HABIS" -> {
                    binding.tvStatus.setTextColor(Color.RED) // Merah
                }
                else -> {
                    binding.tvStatus.setTextColor(Color.GRAY) // Warna default jika tidak cocok
                }
            }
            Glide.with(itemView.context)
                .load("http://192.168.0.238:8080/uploads/${menu.foto}")
                .into(binding.ivMenu)

            binding.ivDelete.setOnClickListener {
                onDeleteClick?.invoke(menu)
            }
        }
    }
    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MenuEntity>() {
            override fun areItemsTheSame(oldItem: MenuEntity, newItem: MenuEntity): Boolean {
                return oldItem.id == newItem.id
            }
            override fun areContentsTheSame(oldItem: MenuEntity, newItem: MenuEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
