package com.example.penjualanfurnitureperumahan.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ItemCartBinding
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter

class CartAdapter(
    private val onIncreaseClick: (CartItem) -> Unit,
    private val onDecreaseClick: (CartItem) -> Unit,
    private val onDeleteClick: (CartItem) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(DiffCallback) {

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            val furniture = item.furniture
            binding.tvCartItemName.text = furniture.name
            binding.tvCartItemPrice.text = CurrencyFormatter.formatRupiah(furniture.price)
            binding.tvQuantity.text = item.quantity.toString()
            binding.tvCartItemSubtotal.text = "Subtotal: " + CurrencyFormatter.formatRupiah(item.subtotal)

            if (!item.variant.isNullOrBlank()) {
                binding.tvCartItemVariant.visibility = View.VISIBLE
                binding.tvCartItemVariant.text = "Varian: ${item.variant}"
            } else {
                binding.tvCartItemVariant.visibility = View.GONE
            }

            Glide.with(binding.root.context)
                .load(furniture.imageUrl)
                .placeholder(R.drawable.ic_furniture_placeholder)
                .error(R.drawable.ic_furniture_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(binding.ivCartItem)

            binding.btnIncreaseQty.setOnClickListener { onIncreaseClick(item) }
            binding.btnDecreaseQty.setOnClickListener { onDecreaseClick(item) }
            binding.btnDeleteCartItem.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<CartItem>() {
            override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean =
                oldItem.itemKey == newItem.itemKey

            override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean =
                oldItem == newItem
        }
    }
}
