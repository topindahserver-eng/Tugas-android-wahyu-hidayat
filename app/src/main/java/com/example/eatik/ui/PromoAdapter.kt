package com.example.eatik.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.eatik.databinding.ItemPromoCardBinding

class PromoAdapter(private val listPromo: List<PromoItem>) : RecyclerView.Adapter<PromoAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPromoCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPromoCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val promo = listPromo[position]
        holder.binding.tvPromoName.text = promo.name
        holder.binding.ivPromo.setImageResource(promo.imageRes)
    }
    override fun getItemCount(): Int = listPromo.size
}
data class PromoItem(
    val name: String,
    val imageRes: Int
)