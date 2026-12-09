package com.example.penjualanfurnitureperumahan.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.penjualanfurnitureperumahan.databinding.ItemAdminPromoBinding
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter

class AdminPromoAdapter(
    private val onToggleActive: (Promo) -> Unit,
    private val onEditClick: (Promo) -> Unit,
    private val onDeleteClick: (Promo) -> Unit
) : ListAdapter<Promo, AdminPromoAdapter.AdminPromoViewHolder>(DiffCallback) {

    inner class AdminPromoViewHolder(private val binding: ItemAdminPromoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Promo) {
            binding.tvAdminPromoCode.text = item.code
            binding.tvAdminPromoTitle.text = item.title

            val discDesc = if (item.discountType == "percent") {
                val maxTxt = if (item.maxDiscount > 0) " (Maks ${CurrencyFormatter.formatRupiah(item.maxDiscount)})" else ""
                "Diskon ${item.discountValue}%$maxTxt"
            } else {
                "Potongan ${CurrencyFormatter.formatRupiah(item.discountValue)}"
            }
            binding.tvAdminPromoDetail.text =
                "$discDesc • Min. belanja ${CurrencyFormatter.formatRupiah(item.minPurchase)}"

            binding.swAdminPromoActive.setOnCheckedChangeListener(null)
            binding.swAdminPromoActive.isChecked = item.isActive == 1
            binding.swAdminPromoActive.setOnCheckedChangeListener { _, _ ->
                onToggleActive(item)
            }

            binding.btnAdminEditPromo.setOnClickListener { onEditClick(item) }
            binding.btnAdminDeletePromo.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminPromoViewHolder {
        val binding = ItemAdminPromoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AdminPromoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminPromoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Promo>() {
            override fun areItemsTheSame(oldItem: Promo, newItem: Promo): Boolean =
                oldItem.code == newItem.code

            override fun areContentsTheSame(oldItem: Promo, newItem: Promo): Boolean =
                oldItem == newItem
        }
    }
}
