package com.example.penjualanfurnitureperumahan.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ItemAdminFurnitureBinding
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter

class AdminFurnitureAdapter(
    private val onStockChange: (Furniture, Int) -> Unit,
    private val onEditClick: (Furniture) -> Unit,
    private val onDeleteClick: (Furniture) -> Unit
) : ListAdapter<Furniture, AdminFurnitureAdapter.AdminFurnViewHolder>(DiffCallback) {

    inner class AdminFurnViewHolder(private val binding: ItemAdminFurnitureBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Furniture) {
            val ctx = binding.root.context
            binding.tvAdminFurnName.text = item.name
            val tag = if (item.isBundle) "Paket Hemat" else item.houseType
            binding.tvAdminFurnCategory.text = "${item.category} • $tag"
            binding.tvAdminFurnPrice.text = CurrencyFormatter.formatRupiah(item.price)
            binding.tvAdminFurnStock.text = "Stok: ${item.stock}"
            binding.tvAdminFurnStock.setTextColor(
                ContextCompat.getColor(
                    ctx,
                    if (item.stock <= 5) R.color.error else R.color.text_primary
                )
            )

            Glide.with(ctx)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_furniture_placeholder)
                .error(R.drawable.ic_furniture_placeholder)
                .into(binding.ivAdminFurn)

            binding.btnAdminStockMinus.setOnClickListener {
                if (item.stock > 0) onStockChange(item, item.stock - 1)
            }
            binding.btnAdminStockPlus.setOnClickListener {
                onStockChange(item, item.stock + 1)
            }
            binding.btnAdminEditFurn.setOnClickListener { onEditClick(item) }
            binding.btnAdminDeleteFurn.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminFurnViewHolder {
        val binding = ItemAdminFurnitureBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AdminFurnViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminFurnViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Furniture>() {
            override fun areItemsTheSame(oldItem: Furniture, newItem: Furniture): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Furniture, newItem: Furniture): Boolean =
                oldItem == newItem
        }
    }
}
