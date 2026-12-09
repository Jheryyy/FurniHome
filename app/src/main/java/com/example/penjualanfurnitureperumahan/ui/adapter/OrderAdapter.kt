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
import com.example.penjualanfurnitureperumahan.databinding.ItemOrderBinding
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter

class OrderAdapter(
    private val onOrderClick: ((Order) -> Unit)? = null
) : ListAdapter<Order, OrderAdapter.OrderViewHolder>(DiffCallback) {

    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Order) {
            val context = binding.root.context
            binding.tvOrderId.text = context.getString(R.string.order_id_prefix, item.id)
            binding.tvOrderDate.text = context.getString(R.string.order_date_prefix, item.date)
            binding.tvOrderStatus.text = item.status
            binding.tvOrderTotalAmount.text = CurrencyFormatter.formatRupiah(item.totalAmount)
            binding.tvOrderAddress.text = item.shippingAddress
            binding.tvOrderPaymentMethod.text = "Metode: ${item.paymentMethod}"

            if (!item.deliveryDate.isNullOrBlank()) {
                binding.tvOrderSchedule.visibility = View.VISIBLE
                val slot = item.deliverySlot?.let { " • $it" } ?: ""
                binding.tvOrderSchedule.text = "Jadwal Kirim: ${item.deliveryDate}$slot"
            } else {
                binding.tvOrderSchedule.visibility = View.GONE
            }

            binding.tvOrderProofBadge.visibility =
                if (!item.paymentProofUrl.isNullOrBlank()) View.VISIBLE else View.GONE

            val summaryText = if (item.items.isNotEmpty()) {
                item.items.joinToString("\n") {
                    val v = if (!it.variant.isNullOrBlank()) " [${it.variant}]" else ""
                    "• ${it.furniture.name}$v (x${it.quantity})"
                }
            } else {
                "• 1 Item Furnitur Perumahan"
            }
            binding.tvOrderItemsSummary.text = summaryText

            val (bgColor, textColor) = when (item.status) {
                Constants.STATUS_PENDING -> Pair(R.color.status_pending_bg, R.color.status_pending_text)
                Constants.STATUS_DIPROSES -> Pair(R.color.status_diproses_bg, R.color.status_diproses_text)
                Constants.STATUS_DIKIRIM -> Pair(R.color.status_dikirim_bg, R.color.status_dikirim_text)
                Constants.STATUS_SELESAI -> Pair(R.color.status_selesai_bg, R.color.status_selesai_text)
                Constants.STATUS_DIBATALKAN -> Pair(R.color.status_dibatalkan_bg, R.color.status_dibatalkan_text)
                else -> Pair(R.color.primary_container, R.color.primary)
            }

            binding.tvOrderStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, bgColor))
            binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, textColor))

            binding.cardOrder.setOnClickListener { onOrderClick?.invoke(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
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
