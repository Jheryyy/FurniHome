package com.example.penjualanfurnitureperumahan.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ItemFurnitureBinding
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter
import java.util.Locale

class FurnitureAdapter(
    private val onItemClick: (Furniture) -> Unit,
    private val onQuickAddClick: ((Furniture) -> Unit)? = null,
    private val onWishlistClick: ((Furniture) -> Unit)? = null,
    private val isHorizontalCarousel: Boolean = false
) : ListAdapter<Furniture, FurnitureAdapter.FurnitureViewHolder>(DiffCallback) {

    private var wishlistedIds: Set<Int> = emptySet()

    fun updateWishlistIds(ids: Set<Int>) {
        wishlistedIds = ids
        notifyDataSetChanged()
    }

    inner class FurnitureViewHolder(private val binding: ItemFurnitureBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Furniture) {
            val ctx = binding.root.context
            binding.tvFurnitureName.text = item.name
            binding.tvCategoryBadge.text = item.category
            binding.tvFurniturePrice.text = CurrencyFormatter.formatRupiah(item.price)
            binding.tvFurnitureDimensions.text = item.dimensions
            binding.tvRatingBadge.text = String.format(Locale.US, "%.1f", item.ratingAvg)

            // Bundle / House Type pill
            when {
                item.isBundle -> {
                    binding.tvHouseTypeBadge.visibility = View.VISIBLE
                    binding.tvHouseTypeBadge.text = "Paket Hemat"
                }
                item.houseType.isNotBlank() && !item.houseType.equals("Semua Tipe", ignoreCase = true) -> {
                    binding.tvHouseTypeBadge.visibility = View.VISIBLE
                    binding.tvHouseTypeBadge.text = item.houseType
                }
                else -> {
                    binding.tvHouseTypeBadge.visibility = View.GONE
                }
            }

            // Installment hint for items >= 1 juta
            if (item.price >= 1_000_000L) {
                val monthly = item.price / 12L
                binding.tvInstallmentHint.visibility = View.VISIBLE
                binding.tvInstallmentHint.text = "~${CurrencyFormatter.formatRupiah(monthly)}/bln (12x)"
            } else {
                binding.tvInstallmentHint.visibility = View.GONE
            }

            // Stock indicator
            if (item.stock <= 0) {
                binding.tvFurnitureStock.text = "Stok Habis"
                binding.tvFurnitureStock.setTextColor(ContextCompat.getColor(ctx, R.color.error))
                binding.btnQuickAdd.isEnabled = false
            } else if (item.stock <= 5) {
                binding.tvFurnitureStock.text = "Sisa ${item.stock} unit"
                binding.tvFurnitureStock.setTextColor(ContextCompat.getColor(ctx, R.color.accent))
                binding.btnQuickAdd.isEnabled = true
            } else {
                binding.tvFurnitureStock.text = "Stok: ${item.stock}"
                binding.tvFurnitureStock.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                binding.btnQuickAdd.isEnabled = true
            }

            // Wishlist heart icon state
            val isFav = wishlistedIds.contains(item.id)
            binding.btnItemWishlist.setImageResource(
                if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )
            binding.btnItemWishlist.setColorFilter(
                ContextCompat.getColor(ctx, if (isFav) R.color.error else R.color.primary_dark)
            )
            binding.btnItemWishlist.visibility = if (onWishlistClick != null) View.VISIBLE else View.GONE

            Glide.with(ctx)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_furniture_placeholder)
                .error(R.drawable.ic_furniture_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(binding.ivFurniture)

            binding.cardFurniture.setOnClickListener { onItemClick(item) }
            binding.btnQuickAdd.setOnClickListener { onQuickAddClick?.invoke(item) }
            binding.btnItemWishlist.setOnClickListener { onWishlistClick?.invoke(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FurnitureViewHolder {
        val binding = ItemFurnitureBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        if (isHorizontalCarousel) {
            val widthPx = (210 * parent.resources.displayMetrics.density).toInt()
            val params = binding.root.layoutParams ?: ViewGroup.MarginLayoutParams(
                widthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.width = widthPx
            binding.root.layoutParams = params
        }
        return FurnitureViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FurnitureViewHolder, position: Int) {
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
