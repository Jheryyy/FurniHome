package com.example.penjualanfurnitureperumahan.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.FragmentAdminOrdersBinding
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.ui.adapter.AdminOrderAdapter
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.AdminViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AdminOrdersFragment : Fragment() {

    private var _binding: FragmentAdminOrdersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by activityViewModels { ViewModelFactory(requireContext()) }
    private lateinit var adapter: AdminOrderAdapter

    private var allOrders: List<Order> = emptyList()
    private var selectedStatus: String = "Semua"
    private var searchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AdminOrderAdapter(
            onChangeStatusClick = { order -> showChangeStatusDialog(order) },
            onViewProofClick = { order -> showProofPreview(order) }
        )

        binding.rvAdminOrders.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AdminOrdersFragment.adapter
        }

        binding.etAdminSearchOrders.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupAdminOrderFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedStatus = when (checkedIds.firstOrNull()) {
                R.id.chipAdminOrderPending -> Constants.STATUS_PENDING
                R.id.chipAdminOrderDiproses -> Constants.STATUS_DIPROSES
                R.id.chipAdminOrderDikirim -> Constants.STATUS_DIKIRIM
                R.id.chipAdminOrderSelesai -> Constants.STATUS_SELESAI
                R.id.chipAdminOrderDibatalkan -> Constants.STATUS_DIBATALKAN
                else -> "Semua"
            }
            applyFilters()
        }

        binding.swipeRefreshAdminOrders.setOnRefreshListener { viewModel.loadOrders() }

        viewModel.ordersState.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshAdminOrders.isRefreshing = false
            if (resource is Resource.Success) {
                allOrders = resource.data ?: emptyList()
                applyFilters()
            }
        }
    }

    private fun applyFilters() {
        var list = allOrders
        if (selectedStatus != "Semua") {
            list = list.filter { it.status.equals(selectedStatus, ignoreCase = true) }
        }
        if (searchQuery.isNotBlank()) {
            list = list.filter {
                it.id.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.shippingAddress.contains(searchQuery, ignoreCase = true)
            }
        }
        adapter.submitList(list)
        binding.tvAdminOrdersEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showChangeStatusDialog(order: Order) {
        val statuses = arrayOf(
            Constants.STATUS_PENDING,
            Constants.STATUS_DIPROSES,
            Constants.STATUS_DIKIRIM,
            Constants.STATUS_SELESAI,
            Constants.STATUS_DIBATALKAN
        )
        val currentIdx = statuses.indexOf(order.status).coerceAtLeast(0)
        var pickedIdx = currentIdx

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Ubah Status #${order.id}")
            .setSingleChoiceItems(statuses, currentIdx) { _, which ->
                pickedIdx = which
            }
            .setPositiveButton("Simpan") { _, _ ->
                val newStatus = statuses[pickedIdx]
                if (newStatus != order.status) {
                    viewModel.updateOrderStatus(order.id, newStatus)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showProofPreview(order: Order) {
        val url = order.paymentProofUrl ?: return
        if (!url.startsWith("http")) {
            Toast.makeText(requireContext(), "Bukti transfer tersimpan", Toast.LENGTH_SHORT).show()
            return
        }
        val iv = ImageView(requireContext()).apply {
            adjustViewBounds = true
            setPadding(24, 24, 24, 24)
        }
        Glide.with(this).load(url).into(iv)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Bukti Transfer #${order.id}")
            .setView(iv)
            .setPositiveButton("Tutup", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
