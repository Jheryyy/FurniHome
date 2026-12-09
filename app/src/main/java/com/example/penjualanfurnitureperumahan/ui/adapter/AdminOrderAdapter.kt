package com.example.penjualanfurnitureperumahan.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ItemAdminOrderBinding
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter

class AdminOrderAdapter(
    private val onChangeStatusClick: (Order) -> Unit,
    private val onViewProofClick: (Order) -> Unit
) : ListAdapter<Order, AdminOrderAdapter.AdminOrderViewHolder>(DiffCallback) {

    inner class AdminOrderViewHolder(private val binding: ItemAdminOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Order) {
            val ctx = binding.root.context
            binding.tvAdminOrderId.text = "#${item.id}"
            binding.tvAdminOrderStatus.text = item.status
            binding.tvAdminOrderCustomer.text = "${item.customerName} • ${item.phone}"
            binding.tvAdminOrderAddress.text = item.shippingAddress
            binding.tvAdminOrderTotal.text = CurrencyFormatter.formatRupiah(item.totalAmount)

            val schedule = item.deliveryDate?.let { " • Kirim: $it" } ?: ""
            binding.tvAdminOrderMeta.text = "${item.date} • ${item.paymentMethod}$schedule"

            binding.tvAdminOrderItems.text = if (item.items.isNotEmpty()) {
                item.items.joinToString("\n") {
                    val v = if (!it.variant.isNullOrBlank()) " [${it.variant}]" else ""
                    "• ${it.furniture.name}$v (x${it.quantity})"
                }
            } else {
                "• Item Furnitur"
            }

            val (bg, fg) = when (item.status) {
                Constants.STATUS_PENDING -> Pair(R.color.status_pending_bg, R.color.status_pending_text)
                Constants.STATUS_DIPROSES -> Pair(R.color.status_diproses_bg, R.color.status_diproses_text)
                Constants.STATUS_DIKIRIM -> Pair(R.color.status_dikirim_bg, R.color.status_dikirim_text)
                Constants.STATUS_SELESAI -> Pair(R.color.status_selesai_bg, R.color.status_selesai_text)
                Constants.STATUS_DIBATALKAN -> Pair(R.color.status_dibatalkan_bg, R.color.status_dibatalkan_text)
                else -> Pair(R.color.primary_container, R.color.primary)
            }
            binding.tvAdminOrderStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(ctx, bg))
            binding.tvAdminOrderStatus.setTextColor(ContextCompat.getColor(ctx, fg))

            binding.btnAdminViewProof.visibility =
                if (!item.paymentProofUrl.isNullOrBlank()) View.VISIBLE else View.GONE

            binding.btnAdminViewProof.setOnClickListener { onViewProofClick(item) }
            binding.btnAdminChangeStatus.setOnClickListener { onChangeStatusClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminOrderViewHolder {
        val binding = ItemAdminOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AdminOrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminOrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Order>() {
            override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean =
                oldItem == newItem
        }
    }
}
